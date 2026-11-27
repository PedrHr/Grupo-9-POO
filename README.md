# Sistema Bancário — Grupo 9

## 1. Descrição do Sistema

O projeto consiste em um sistema bancário desenvolvido em Java, utilizando
Programação Orientada a Objetos, interface gráfica com Java Swing e persistência
de dados em banco de dados MySQL.

O sistema permite o cadastro de clientes, criação e gerenciamento de contas
bancárias e realização de operações como depósitos, saques e transações.

Existem diferentes tipos de conta, como Conta Corrente e Conta Poupança,
cada uma com características e comportamentos específicos.

---
## 2. Instruções para Executar o Projeto

### Requisitos

- Java 17 ou superior
- MySQL
- IDE Java, como IntelliJ IDEA

### Banco de Dados

O projeto utiliza um banco MySQL chamado `systemBank`.

Antes de executar o sistema:

1. Inicie o servidor MySQL.
2. Execute o script `src/Model/banco` para criar o banco e as tabelas.
3. Adicione o MySQL Connector/J ao classpath do projeto.
4. Configure a conexão por variáveis de ambiente (`DB_URL`, `DB_USER` e `DB_PASSWORD`) ou propriedades da JVM (`db.url`, `db.user` e `db.password`).
5. Na ausência de configuração, o sistema utiliza `jdbc:mysql://localhost:3306/systemBank`, usuário `root` e senha vazia.
6. Para criar o primeiro administrador, execute `Main.CadastroAdministrador` localmente e preencha suas credenciais. Não distribua essa ferramenta aos clientes.
7. Execute `Main.BancoApplication`, que monta as dependências e inicia a tela de login.

---


## 3. Arquitetura e direção das dependências

O projeto está organizado em camadas com responsabilidades distintas:

| Camada | Pacote | Responsabilidade |
|---|---|---|
| Entidades (núcleo) | `Model` | Representa cliente, contas e transações; contém regras próprias do domínio. Não depende de Swing, JDBC, controllers ou DAOs. |
| Portas de saída | `Repository` | Define os contratos que os casos de uso e controllers precisam para consultar ou persistir dados. |
| Casos de uso | `Service` | Coordena as operações da aplicação: transferência (`TransferenciaService`) e depósito/saque (`MovimentacaoContaService`). |
| Adaptadores de entrada | `Controller` | Recebe solicitações da interface e as encaminha aos casos de uso e contratos. |
| Adaptadores de saída | `ModelDAO` | Implementa os contratos de repositório usando JDBC e MySQL. |
| Apresentação | `View` | Contém as telas Swing. Recebe controllers por construtor/parâmetro e não instancia DAOs nem controllers. |
| Composição | `Main` | Monta as implementações concretas, injeta as dependências e inicia a interface. |

A direção das dependências segue o núcleo: `Model` não conhece as camadas externas; `Service` conhece os contratos de `Repository`, não as classes DAO; `ModelDAO` implementa esses contratos; e `View` conversa com os controllers sem conhecer detalhes de JDBC.

```text
                     Main.BancoApplication
                     (monta as dependências)
                               |
             +-----------------+-----------------+
             |                 |                 |
             v                 v                 v
          View (Swing)    Controller         ModelDAO (JDBC)
             |                 |                 |
             +---------------> Controller        |
                               |                 |
                               v                 |
                            Service              |
                          (casos de uso)         |
                               |                 |
                               v                 v
                          Repository <---- implementa
                         (portas/contratos)
                               |
                               v
                             Model
                           (entidades)
```

As dependências seguem para dentro: a apresentação conversa com os controllers; controllers e casos de uso dependem dos contratos; os DAOs implementam esses contratos; e as entidades não conhecem as camadas externas. `Main.BancoApplication` é a única classe que conhece simultaneamente as implementações JDBC e os controllers para montar a aplicação.

`TransferenciaRepository` não expõe `SQLException`: falhas técnicas são encapsuladas em `RepositoryException` pela implementação JDBC. Assim, o caso de uso não precisa importar nem conhecer classes da API JDBC.

A classe `ConexaoDAO` também não exibe `JOptionPane`. A infraestrutura de banco de dados não deve depender da interface gráfica; a apresentação é responsável por comunicar mensagens ao usuário.

A camada `View` não decide como depósitos, saques ou transferências alteram o saldo. Ela coleta os valores e chama os controllers; os controllers encaminham a solicitação aos casos de uso, que executam as regras das entidades e solicitam a persistência.

## 4. Classes Principais

### Cliente
Representa um cliente do sistema bancário e armazena informações como nome,
CPF, endereço, e-mail e senha.

### Conta
Classe abstrata que representa as características e comportamentos comuns
das contas bancárias, como saldo, número da conta, depósito e saque.

### ContaCorrente
Especialização de `Conta`. Representa uma conta corrente e adiciona
características específicas, como limite de crédito e chave de transação.

### ContaPoupanca
Especialização de `Conta`. Representa uma conta poupança e possui uma
taxa de rendimento.

### Transacao
Representa uma transação realizada no sistema, armazenando informações
sobre valor, conta de origem, conta de destino e data/hora.

### Classes DAO
As classes DAO são adaptadores de saída responsáveis pela comunicação entre o sistema e o
banco de dados, realizando operações de consulta, inserção e atualização.
`TransacaoDAO` persiste as transferências e `ExtratoDAO` consulta o histórico,
separando os dois contratos de acesso a dados.

### Repository
O pacote `Repository` contém as abstrações utilizadas pelos componentes de
maior nível: `ClienteRepository`, `ContaRepository`,
`ContaCorrenteRepository`, `TransferenciaRepository` e `ExtratoRepository`.
As classes DAO implementam esses contratos. Assim, serviços e controllers
podem receber abstrações por construtor, sem depender diretamente das classes
JDBC nas operações que executam.

### Services
`TransferenciaService` coordena o caso de uso de transferência; `MovimentacaoContaService`
coordena depósitos e saques. Ambos recebem os repositórios por construtor e podem ser
executados sem criar ou abrir uma tela Swing. Os controllers recebem esses casos de uso
já montados pelo ponto de composição. A consulta de extrato utiliza separadamente
`ExtratoRepository`.

### Persistência dos tipos de conta
A interface `ContaDetalheDAO` define as operações específicas de persistência
de cada modalidade. `ContaCorrenteDetalheDAO` e `ContaPoupancaDetalheDAO`
implementam esse contrato. `ContaDAO` trabalha com a abstração, enquanto
`ContaDAOFactory` registra as implementações disponíveis.
Para adicionar outra modalidade, deve-se criar uma implementação de
`ContaDetalheDAO` e registrá-la na fábrica, sem adicionar novos `if` ou
`instanceof` em `ContaDAO`.

### Controllers
Realizam a intermediação entre as telas e os contratos/casos de uso. Recebem as dependências por construtor e não importam nem instanciam classes DAO.

### Views
Contêm as interfaces gráficas desenvolvidas com Java Swing. Recebem os controllers necessários por parâmetro, sem instanciá-los internamente. A tela
`PanelTransacao` coleta os dados, solicita a transferência ao controller e
apresenta o resultado, sem decidir se existe saldo suficiente.

---

## 5. Regras de Negócio

- Cada conta bancária está associada a um cliente.
- O sistema possui diferentes tipos de conta.
- Depósitos devem possuir valores válidos.
- Saques seguem as regras definidas pelo tipo de conta.
- A Conta Corrente possui limite de crédito.
- A Conta Poupança possui taxa de rendimento.
- As transações registram a conta de origem, conta de destino, valor e
  data/hora da operação.
- As alterações de saldo são realizadas por operações controladas pelo sistema.

---

## 6. Checklist de Programação Orientada a Objetos — critério 1

Este quadro foi revisado com base no checklist já existente neste README (17 conceitos). O enunciado oficial do Trabalho 1 não acompanha o projeto: sua comparação integral e a confirmação das pendências do professor ainda são necessárias. Os testes abaixo verificam as regras do domínio e os contratos do cadastro, sem conexão com o MySQL ou interface gráfica.

| Conceito | Onde foi utilizado                                                                             |
|---|------------------------------------------------------------------------------------------------|
| Classes e Objetos | Classes `Cliente`, `Conta`, `Transacao`, `ContaCorrente` e `ContaPoupanca`, com instanciação de objetos durante a execução |
| Atributos | Atributos das entidades, como `saldoAtual`, `numeroConta`, `nome`, `cpf` e `dataTransacao`     |
| Métodos | Métodos como `depositarValor()`, `sacarValor()` e `aplicarTaxa()`                        |
| Construtores | Construtores das classes `Cliente`, `Conta`, `ContaCorrente`, `ContaPoupanca` e `Transacao`    |
| `this` | Utilizado nos construtores e métodos para referenciar atributos do objeto atual                |
| Modificadores | Uso de `private` para atributos e `public` para operações disponibilizadas pelas classes       |
| Encapsulamento | `Conta` protege o saldo e o identificador; `ContaCorrente` e `ContaPoupanca` rejeitam limite/taxa inválidos; a restauração de estado só aceita instantâneos da mesma conta. |
| Pacotes | Organização do projeto em `Model`, `Repository`, `Service`, `Controller`, `ModelDAO`, `View` e `Main` |
| Herança | `ContaCorrente` e `ContaPoupanca` herdam de `Conta` utilizando `extends`                       |
| Polimorfismo | Uso de `Conta` como tipo geral para manipular objetos de `ContaCorrente` e `ContaPoupanca`     |
| `super` | Utilizado nos construtores das subclasses para chamar o construtor de `Conta`                  |
| Abstração | `Conta` foi definida como classe abstrata através de `abstract`                                |
| Interfaces | Interfaces de repositório (`ClienteRepository`, `ContaRepository`, `TransferenciaRepository` e outras) definem contratos para persistência; `ContaDetalheDAO` define estratégias específicas por modalidade. |
| Enum | Uso de `ResultadoExclusaoCliente` para representar resultados discretos da exclusão; `Conta.TipoConta` agora é um identificador aberto.             |
| Tratamento de Exceções | Uso de `try-with-resources`, `RepositoryException`, rollback e registro técnico de falhas na camada de apresentação |
| Swing | Interfaces gráficas desenvolvidas com componentes como `JFrame`, `JDialog`, `JButton`, `JTextField` e `JOptionPane` |
| Data e Hora | Uso de `LocalDateTime` para registrar a data e hora das transações                             |

## 7. Exemplos de SRP e OCP

- **SRP:** `TransferenciaService` coordena as regras do caso de uso de transferência;
  `TransacaoDAO` executa as consultas e gravações. `PanelTransacao` fica responsável
  pela coleta dos campos e pela apresentação do resultado.
- **OCP:** `ContaDAO` delega os detalhes de cada modalidade à interface
  `ContaDetalheDAO`. As implementações `ContaCorrenteDetalheDAO` e
  `ContaPoupancaDetalheDAO` podem ser estendidas com uma nova estratégia registrada
  em `BancoApplication`, sem alterar a lógica central de `ContaDAO`.

## 8. Exemplos de LSP, ISP e DIP

- **LSP:** `ContaCorrente` e `ContaPoupanca` preservam o contrato de depósito de `Conta`:
  valores inválidos não são informados como sucesso e valores válidos retornam a mensagem de sucesso.
  O tipo da conta é definido pela própria subclasse, evitando criar uma `ContaCorrente`
  declarada como poupança (ou o contrário).
- **ISP:** `TransferenciaRepository` e `ExtratoRepository` separam as operações de
  transferência das consultas de extrato. Os clientes dependem somente do contrato
  correspondente à sua necessidade.
- **DIP:** `TransferenciaService` recebe `TransferenciaRepository` e
  `MovimentacaoContaService` recebe `ContaRepository` por construtor. Controllers
  recebem casos de uso e contratos por construtor. As implementações JDBC são montadas
  exclusivamente em `Main.BancoApplication`, que funciona como ponto de composição.


## 9. Tratamento de erros e recursos

- Os adaptadores JDBC utilizam `try-with-resources` para fechar conexões, comandos e resultados mesmo quando ocorre uma exceção.
- `ConexaoDAO.abrirConexao()` cria uma conexão independente para cada operação comum. `TransacaoDAO` mantém uma conexão por thread apenas durante o ciclo de uma transferência e a libera em `encerrarTransacao()`.
- Falhas técnicas de acesso aos dados são encapsuladas em `RepositoryException`. A exceção preserva a causa original, incluindo eventuais falhas secundárias adicionadas como exceções suprimidas.
- `RepositoryException.isResultadoIndeterminado()` sinaliza quando uma operação pode ter sido aplicada, mas não foi possível confirmar o resultado (por exemplo, falha ao fechar a conexão depois de um comando ou falha ao desfazer a transação). Nesses casos, a interface orienta o usuário a consultar os dados antes de repetir a operação, evitando duplicidade.
- Ausência de dados é diferente de falha: `buscarCliente` e `buscarConta` retornam `null` quando não encontram registro; `buscarExtrato` retorna uma lista vazia quando não há transações. Falhas de conexão ou consulta geram `RepositoryException`.
- `DialogoErro` registra a exceção completa com `java.util.logging`, incluindo sua causa, e apresenta ao usuário somente uma mensagem segura. Detalhes internos de JDBC não são exibidos na interface.
- `ContaDAO` agrupa a gravação dos dados comuns e específicos de uma conta em uma transação SQL. Se uma etapa falhar, tenta executar rollback. Falhas durante rollback ou encerramento são preservadas para diagnóstico.
- `MovimentacaoContaService` restaura o estado em memória da conta quando a persistência falha e o rollback foi confirmado. Se o resultado for indeterminado, mantém o estado atualizado em memória até que seja possível consultar novamente o banco.
- `ContaCorrenteController` aplica a mesma proteção ao atualizar a chave de transação: restaura a chave anterior quando a falha é conhecida e mantém a nova quando o resultado pode ser indeterminado.
- `ClienteDAO.inserirCliente` recupera a chave primária gerada pelo MySQL e atualiza o objeto `Cliente`, para que a conta seja vinculada ao identificador correto.
- O cadastro comum e o administrativo compartilham `CadastroClienteService` e `CadastroClienteRepository`. A implementação `ClienteAdminDAO.cadastrarCliente` insere cliente e conta na mesma transação. Se houver falha conhecida, o rollback desfaz ambas as alterações; se o resultado for indeterminado, a interface orienta consultar os dados antes de repetir.




## 10. Documentação JavaDoc — critério 10

A documentação navegável está em [`docs/javadoc/index.html`](docs/javadoc/index.html).
Abra esse arquivo no navegador para consultar os pacotes, classes, interfaces, construtores, métodos e contratos. Os comentários descrevem responsabilidades, parâmetros (`@param`), retornos (`@return`) e exceções aplicáveis (`@throws`). Sobrescritas utilizam documentação herdada; os métodos protegidos `efetuarDeposito` e `efetuarSaque` descrevem as diferenças de comportamento.

Exemplos: `Model.Conta`, `Model.ContaCorrente`, `Model.ContaPoupanca`, `Repository.TransferenciaRepository`, `Service.CadastroClienteService`, `Service.MovimentacaoContaService` e `Controller.ClienteController`.

Para regenerar no PowerShell, a partir da raiz do projeto, com JDK 21:

```powershell
$fontes = @(Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
javadoc -Werror -quiet -encoding UTF-8 -charset UTF-8 -docencoding UTF-8 -d docs/javadoc -windowtitle "SystemBank - API Java" -doctitle "SystemBank - Documentação Java" $fontes
```

A geração desta versão foi concluída com zero avisos e zero erros, usando `-Werror`.

## 11. Testes do checklist e do cadastro

O arquivo `tests/TesteChecklistPOO.java` é um conjunto de testes executável sem bibliotecas externas. Ele cobre polimorfismo, herança, identificação de modalidades, encapsulamento, validações, rendimento, crédito, exceções, restauração de estado, data/hora e o caso de uso compartilhado de cadastro. O repositório de teste simula as operações: não comprova o comportamento do MySQL real.

```powershell
$fontes = @(Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
javac --release 17 -encoding UTF-8 -d out/teste $fontes tests/TesteChecklistPOO.java
java -Dfile.encoding=UTF-8 -cp out/teste TesteChecklistPOO
```

Resultado da execução: 39 verificações aprovadas. A compilação também foi validada com `--release 17` e o JDK 21. Para concluir a validação integrada, crie o banco em ambiente de teste, cadastre ambas as modalidades pelo login e pela área administrativa, reinicie o sistema, confirme os dados e provoque uma falha controlada na criação da conta para verificar que o cliente não fica cadastrado isoladamente. Teste também as telas e a navegação pelo teclado.

**Escopo:** as senhas dos clientes comuns permanecem com o mecanismo original (texto simples); a proteção PBKDF2 dos administradores foi preservada. A migração de credenciais e a revisão integral dos demais critérios não fazem parte desta alteração. Não use o sistema acadêmico com dados reais.

## 12. Critério 2 — SRP e OCP: extensão de modalidades

A classe abstrata `Conta` implementa o padrão Template Method: validação comum e contrato de movimentação em métodos finais, com pontos de extensão protegidos (`efetuarDeposito` e `efetuarSaque`). `Conta.TipoConta` agora é um identificador aberto. A seleção de estratégias de persistência (incluindo exclusão), a fábrica de cadastro e o roteamento de telas derivam de um único registro de `ModuloConta` em `BancoApplication`. Os cadastros e os indicadores administrativos são dinâmicos. `PoliticaExclusaoConta` concentra as restrições de exclusão; `ChaveTransacaoService` concentra o caso de uso antes executado pelo controller.

**Banco existente:** antes de iniciar esta versão, faça backup e execute a migração `sql/migracao_criterio2.sql` conforme as instruções do arquivo. A alteração troca o `ENUM` fechado por um código textual; não recria tabelas. A migração deve ser validada em um banco de teste.

O guia [Critério 2 — como estender o sistema](docs/criterio-2.md) explica as responsabilidades, os pontos de extensão, o processo de inclusão de uma modalidade real e os limites da implementação. O teste `tests/TesteExtensibilidade.java` inclui uma terceira modalidade exclusivamente de demonstração e exercita os fluxos com JDBC simulado e Swing em modo headless: 26 verificações novas aprovadas, além das 39 verificações anteriores. As contas reais continuam sendo corrente e poupança. Não houve teste integrado com o MySQL real nem validação visual das janelas completas.
