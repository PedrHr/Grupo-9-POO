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

- Java
- MySQL
- IDE Java, como IntelliJ IDEA

### Banco de Dados

O projeto utiliza um banco MySQL chamado `systemBank`.

Antes de executar o sistema:

1. Inicie o servidor MySQL.
2. Crie/configure o banco de dados utilizado pelo projeto.
3. Verifique as configurações de conexão presentes em `conexaoDAO`.
4. Confirme usuário, senha, porta e URL do banco.
5. Execute a classe principal do projeto.

---

## 3. Classes Principais

### Cliente
Representa um cliente do sistema bancário e armazena informações como nome,
CPF, endereço, e-mail e senha.

### Conta
Classe abstrata que representa as características e comportamentos comuns
das contas bancárias, como saldo, número da conta, depósito e saque.

### contaCorrente
Especialização de `Conta`. Representa uma conta corrente e adiciona
características específicas, como limite de crédito e chave de transação.

### contaPoupanca
Especialização de `Conta`. Representa uma conta poupança e possui uma
taxa de rendimento.

### Transacao
Representa uma transação realizada no sistema, armazenando informações
sobre valor, conta de origem, conta de destino e data/hora.

### Classes DAO
As classes DAO são responsáveis pela comunicação entre o sistema e o
banco de dados, realizando operações de consulta, inserção e atualização.
`transacaoDAO` persiste as transferências e `extratoDAO` consulta o histórico,
separando os dois contratos de acesso a dados.

### Repository
O pacote `Repository` contém as abstrações utilizadas pelos componentes de
maior nível: `ClienteRepository`, `ContaRepository`,
`ContaCorrenteRepository`, `TransferenciaRepository` e `ExtratoRepository`.
As classes DAO implementam esses contratos. Assim, serviços e controllers
podem receber abstrações por construtor, sem depender diretamente das classes
JDBC nas operações que executam.

### Services
A classe `TransferenciaService` coordena o caso de uso de transferência e
valida suas regras de negócio. Ela depende de `TransferenciaRepository`, e não
da implementação concreta `transacaoDAO`. As operações de extrato são
encaminhadas separadamente por `ExtratoRepository`.

### Persistência dos tipos de conta
A interface `ContaDetalheDAO` define as operações específicas de persistência
de cada modalidade. `ContaCorrenteDetalheDAO` e `ContaPoupancaDetalheDAO`
implementam esse contrato. `contaDAO` trabalha com a abstração, enquanto
`ContaDAOFactory` registra as implementações disponíveis.
Para adicionar outra modalidade, deve-se criar uma implementação de
`ContaDetalheDAO` e registrá-la na fábrica, sem adicionar novos `if` ou
`instanceof` em `contaDAO`.

### Controllers
Realizam a intermediação das operações entre a interface do sistema,
os serviços e a camada de persistência.

### Views
Contêm as interfaces gráficas desenvolvidas com Java Swing. A tela
`panelTransacao` coleta os dados, solicita a transferência ao controller e
apresenta o resultado, sem decidir se existe saldo suficiente.

---

## 4. Regras de Negócio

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

## 5. Checklist de Programação Orientada a Objetos

| Conceito | Onde foi utilizado                                                                             |
|---|------------------------------------------------------------------------------------------------|
| Classes e Objetos | Classes `Cliente`, `Conta`, `Transacao`, `contaCorrente` e `contaPoupanca`, com instanciação de objetos durante a execução |
| Atributos | Atributos das entidades, como `saldoAtual`, `numeroConta`, `nome`, `cpf` e `dataTransacao`     |
| Métodos | Métodos como `depositarValor()`, `sacarValor()` e `aplicarRendimento()`                        |
| Construtores | Construtores das classes `Cliente`, `Conta`, `contaCorrente`, `contaPoupanca` e `Transacao`    |
| `this` | Utilizado nos construtores e métodos para referenciar atributos do objeto atual                |
| Modificadores | Uso de `private` para atributos e `public` para operações disponibilizadas pelas classes       |
| Encapsulamento | Atributos privados, como `saldoAtual`, com alterações realizadas através de métodos controlados |
| Pacotes | Organização do projeto nos pacotes `Model`, `ModelDAO`, `Controller` e `View`                  |
| Herança | `contaCorrente` e `contaPoupanca` herdam de `Conta` utilizando `extends`                       |
| Polimorfismo | Uso de `Conta` como tipo geral para manipular objetos de `contaCorrente` e `contaPoupanca`     |
| `super` | Utilizado nos construtores das subclasses para chamar o construtor de `Conta`                  |
| Abstração | `Conta` foi definida como classe abstrata através de `abstract`                                |
| Interfaces | Interfaces de repositório (`ClienteRepository`, `ContaRepository`, `TransferenciaRepository` e outras) definem contratos para persistência; `ContaDetalheDAO` define estratégias específicas por modalidade. |
| Enum | Uso de `enum` na `conta` para definir o conjunto fechado de valores possíveis                  |
| Tratamento de Exceções | Uso de `try/catch` nas classes DAO para tratar `SQLException` durante operações com o banco de dados |
| Swing | Interfaces gráficas desenvolvidas com componentes como `JFrame`, `JDialog`, `JButton`, `JTextField` e `JOptionPane` |
| Data e Hora | Uso de `LocalDateTime` para registrar a data e hora das transações                             |

## 6. Exemplos de SRP e OCP

- **SRP:** `TransferenciaService` coordena as regras do caso de uso de transferência;
  `transacaoDAO` executa as consultas e gravações. `panelTransacao` fica responsável
  pela coleta dos campos e pela apresentação do resultado.
- **OCP:** `contaDAO` delega os detalhes de cada modalidade à interface
  `ContaDetalheDAO`. As implementações `ContaCorrenteDetalheDAO` e
  `ContaPoupancaDetalheDAO` podem ser estendidas com uma nova estratégia registrada
  em `ContaDAOFactory`, sem alterar a lógica central de `contaDAO`.

## 7. Exemplos de LSP, ISP e DIP

- **LSP:** `contaCorrente` e `contaPoupanca` preservam o contrato de depósito de `Conta`:
  valores inválidos não são informados como sucesso e valores válidos retornam a mensagem de sucesso.
  O tipo da conta é definido pela própria subclasse, evitando criar uma `contaCorrente`
  declarada como poupança (ou o contrário).
- **ISP:** `TransferenciaRepository` e `ExtratoRepository` separam as operações de
  transferência das consultas de extrato. Os clientes dependem somente do contrato
  correspondente à sua necessidade.
- **DIP:** `TransferenciaService` recebe `TransferenciaRepository` por construtor;
  controllers recebem interfaces de repositório. As implementações JDBC são montadas
  nos construtores padrão da aplicação, que funcionam como ponto de composição.
