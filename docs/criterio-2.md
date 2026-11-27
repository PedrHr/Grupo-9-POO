# Critério 2 — SRP e OCP: extensão de modalidades de conta

## Objetivo e limite da implementação

O código parte de `SystemBank_criterios_1_e_10.zip`. As duas modalidades em produção continuam sendo corrente e poupança, com as mesmas regras de depósito, saque, crédito, rendimento e restrições de transferência. A modalidade digital de demonstração existe somente em `tests/TesteExtensibilidade.java`, sem ser oferecida aos clientes no sistema real. Seu bônus de 10% é uma regra fictícia para provar a extensão do comportamento, não uma mudança no produto.

A rubrica pede classes com responsabilidades coesas e uma extensão pertinente por abstração ou polimorfismo, preservando o código existente. A implementação cria pontos de extensão no domínio, no cadastro, na persistência e na apresentação, em vez de adicionar condicionais por tipo a cada camada.

## SRP: responsabilidades

| Classe | Responsabilidade após a refatoração |
|---|---|
| `Conta` | Estado comum, invariantes, validação comum, contrato de movimentação e recuperação do estado. |
| `ContaCorrente` / `ContaPoupanca` | Comportamento especializado da modalidade. |
| `CadastroClienteService` | Valida e coordena a abertura de uma conta, por fábrica registrada; compartilhado entre cadastro público e administrativo desde a versão anterior. |
| `ClienteAdminService` | Autoriza e coordena o gerenciamento de clientes; não instancia contas concretas. |
| `PoliticaExclusaoConta` | Decide se saldo ou histórico impedem a exclusão; não depende de JDBC. |
| `ClienteAdminDAO` | Executa consultas, bloqueios, transações e exclusão de registros; delega a política e a exclusão dos detalhes. |
| `ContaDAO` | Persiste os campos comuns e encaminha os detalhes à estratégia registrada. A operação preexistente de atualização da chave corrente continua especializada. |
| `ContaDetalheDAO` e implementações | Persistem, recuperam e excluem detalhes específicos. |
| `ChaveTransacaoService` | Coordena geração, persistência e restauração da chave em falha conhecida; `ContaCorrenteController` apenas encaminha. |
| `SeletorModalidadeConta` | Apresenta as opções registradas, reutilizado nos dois cadastros. |
| `RoteadorConta` | Abre a tela registrada para a modalidade; `PanelLogin` não decide mais qual tela concreta abrir. |
| `ModuloConta` / `ContextoConta` / `BancoApplication` | Agrupam e montam dependências na fronteira externa da aplicação. |

## OCP: pontos de extensão

- Template Method em `Conta`: `depositarValor` e `sacarValor` são métodos finais e aplicam validação e mensagens comuns. `efetuarDeposito` e `efetuarSaque` são pontos protegidos de especialização com implementação padrão. Os hooks recebem valores positivos e finitos; devem retornar verdadeiro somente se efetuarem toda a operação. Em caso de rejeição ou exceção, o template restaura o estado anterior. Se a operação for persistida por `MovimentacaoContaService` e a gravação falhar de forma conhecida, ele restaura a conta novamente ao estado anterior à operação. Se a confirmação do banco for indeterminada, a política anterior de não reverter apenas a cópia em memória é preservada.
- Memento: novas subclasses que alteram atributos próprios durante movimentações devem implementar `capturarEstadoEspecifico` e `restaurarEstadoEspecifico`, utilizando uma cópia independente dos dados mutáveis. O estado comum é tratado por `Conta`.
- Identificador aberto: `Conta.TipoConta` é um record comparado por valor, não um enum fechado. Os códigos antigos permanecem `CORRENTE` e `POUPANCA`. O enum `ResultadoExclusaoCliente` continua demonstrando enum onde o conjunto de resultados é fechado. Use `.equals()` para comparar tipos e `.name()` para persistir o código.
- Strategy: `ContaDetalheDAO` identifica código e classe, e possui inserção, alteração, consulta e exclusão. `ContaDAO` usa mapa imutável e recusa códigos duplicados, modalidades desconhecidas ou objetos incompatíveis.
- Registro de módulos: cada entrada em `BancoApplication` une a estratégia, a fábrica e a rota visual em `ModuloConta`. Os mapas de cadastro e apresentação e a lista do DAO derivam desse registro. Não há `switch` de modalidades no login, cadastro ou exclusão.
- Os formulários e indicadores administrativos são construídos a partir das modalidades registradas. A tabela e o diálogo de edição formatam códigos novos sem adicionar casos.

## Como adicionar uma terceira modalidade real

Exemplo ilustrativo: conta salário com o comportamento comum de depósito e saque. Crie um arquivo `src/Model/ContaSalario.java`:

```java
package Model;

public final class ContaSalario extends Conta {
    public static final TipoConta TIPO = new TipoConta("SALARIO");

    public ContaSalario(Cliente cliente) {
        super(TIPO, cliente);
    }

    public ContaSalario(double saldo, Cliente cliente) {
        super(saldo, TIPO, cliente);
    }
}
```

Para comportamento diferenciado, sobrescreva os hooks protegidos. Não é necessário modificar `Conta`, `ContaCorrente`, `ContaPoupanca` ou `MovimentacaoContaService`. Preserve o contrato: valores rejeitados não devem produzir efeitos; qualquer atributo mutável alterado deve ser capturado/restaurado.

1. Implemente `ContaSalarioDetalheDAO implements ContaDetalheDAO`. Informe `ContaSalario.TIPO` e `ContaSalario.class`, implemente `inserir`, `atualizar`, `buscar` e `excluir`. `buscar` deve retornar uma conta com o cliente recebido, mesmo identificador e tipo persistido. Se não houver detalhes específicos, uma estratégia sem tabela adicional pode simplesmente não gravar/excluir detalhes, e reconstruir a conta com saldo e número comuns. Para atributos próprios, crie uma tabela com chave primária e estrangeira para `Conta(numeroConta)`, consultas parametrizadas e exclusão dos detalhes na mesma conexão, sem `commit` independente.
2. Crie a tela específica `PanelSalario` (se houver novos componentes) e use o serviço genérico `MovimentacaoContaService` para depósito e saque. Receba dependências externamente. O contexto expõe o serviço de movimentações e o repositório genérico, além dos controllers já existentes.
3. Acrescente uma única entrada à lista `modulos` em `BancoApplication`. Exemplo de composição, supondo as classes da nova modalidade implementadas:

```java
new ModuloConta(new ContaSalarioDetalheDAO(), ContaSalario::new,
        contexto -> (cliente, conta) -> PanelSalario.exibir(
                cliente, (ContaSalario) conta, contexto.movimentacoes()))
```

4. Se houver tabela adicional, aplique sua migração ao banco. Cadastre um usuário de teste, reinicie o sistema, consulte, movimente, autentique e exclua uma conta vazia. Verifique a preservação das duas modalidades preexistentes.

Os serviços, o DAO comum, o DAO administrativo, o login, os formulários e os indicadores não precisam de novos casos condicionais. Alterar a configuração na raiz de composição é intencional e permitido pelo OCP. Uma nova capacidade de negócio, como transferências para modalidades diferentes da corrente, exige um contrato e uma migração próprios: o registro de modalidades não habilita automaticamente essa capacidade. O esquema atual de `Transacao` e `TransacaoDAO` continuam restritos à conta corrente.

## Atualização do banco existente

O esquema original usava `ENUM('CORRENTE','POUPANCA')`. Isso impediria persistir códigos novos. `src/Model/banco` agora declara `VARCHAR(40) CHARACTER SET ascii COLLATE ascii_bin NOT NULL`. A aplicação valida o formato do identificador e verifica se está registrado. O código não adiciona automaticamente modalidades ao banco.

Faça backup antes de qualquer alteração. Execute a consulta inicial em `sql/migracao_criterio2.sql` no MySQL Workbench. Se houver linhas com tipo nulo ou vazio, corrija os dados antes de executar o `ALTER TABLE`. Com dados válidos, a alteração preserva os códigos existentes, sem recriar tabelas. Não execute todo o script de criação novamente sobre o banco em uso. A migração não foi executada neste ambiente.

## Verificações

Com JDK 21, compilação para Java 17 e execução sem bibliotecas externas:

```powershell
$fontes = @(Get-ChildItem -Path src,tests -Recurse -Filter *.java | ForEach-Object { $_.FullName })
javac --release 17 -encoding UTF-8 -d out/teste $fontes
java -Dfile.encoding=UTF-8 -cp out/teste TesteChecklistPOO
java -Dfile.encoding=UTF-8 -Djava.awt.headless=true -cp out/teste TesteExtensibilidade
```

Resultado: 39 verificações anteriores e 26 novas verificações aprovadas. O teste novo cria uma subclasse e uma estratégia de demonstração, valida o registro de três tipos, o seletor Swing em modo headless, a criação de conta, a consulta, o roteamento, a movimentação polimórfica, a restauração de estado, a exclusão bloqueada por saldo/histórico, o encaminhamento da exclusão para a estratégia, e o tratamento de códigos duplicados/não registrados e fábricas incompatíveis. O driver JDBC simulado valida chamadas e parâmetros e registra commit/rollback, mas não implementa transações reais; ele não comprova a integridade nem a migração do MySQL. As janelas completas não foram executadas visualmente.

O JavaDoc foi regenerado com `-Werror`, sem avisos nem erros. A verificação oficial de todos os critérios depende da execução com MySQL, da inspeção visual e da avaliação do professor. Senhas dos clientes comuns e outras melhorias dos critérios restantes não foram alteradas nesta etapa.
