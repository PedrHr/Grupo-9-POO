import Model.*;
import Repository.*;
import Service.*;
import java.time.LocalDateTime;
import java.util.Map;

/** Testes independentes de Swing e MySQL para as regras e os contratos de POO. */
public class TesteChecklistPOO {
    private static int verificacoes;
    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) throw new AssertionError(descricao);
        verificacoes++;
    }
    private static void igual(double esperado, double atual, String descricao) {
        verificar(Math.abs(esperado - atual) < 0.000001, descricao);
    }
    private static void falha(Class<? extends Throwable> tipo, Runnable acao) {
        try { acao.run(); } catch (Throwable e) {
            verificar(tipo.isInstance(e), "Exceção inesperada: " + e); return;
        }
        throw new AssertionError("Exceção esperada: " + tipo);
    }
    public static void main(String[] args) {
        Cliente titular = new Cliente("Ana Silva", "12345678901", "Rua A", "ana@example.com", "teste");
        titular.setIdCliente(1);
        ContaCorrente corrente = new ContaCorrente(titular);
        ContaPoupanca poupanca = new ContaPoupanca(100, titular);
        Conta[] contas = {corrente, poupanca};
        for (Conta conta : contas) {
            verificar(conta.getIdCliente() == 1, "Titular encapsulado");
            double anterior = conta.getSaldoAtual();
            verificar(conta.depositarValor(-1).equals(Conta.MENSAGEM_DEPOSITO_INVALIDO), "Depósito inválido");
            verificar(conta.depositarValor(Double.NaN).equals(Conta.MENSAGEM_DEPOSITO_INVALIDO), "NaN rejeitado");
            igual(anterior, conta.getSaldoAtual(), "Saldo preservado");
            verificar(conta.depositarValor(100).equals(Conta.MENSAGEM_DEPOSITO_SUCESSO), "Depósito polimórfico");
        }
        verificar(corrente.getTipoConta().equals(Conta.TipoConta.CORRENTE), "Tipo corrente");
        verificar(poupanca.getTipoConta().equals(Conta.TipoConta.POUPANCA), "Tipo poupança");
        igual(100, corrente.getSaldoAtual(), "Saldo corrente");
        igual(50, corrente.getLimiteCredito(), "Limite acrescido");
        igual(201, poupanca.getSaldoAtual(), "Rendimento sobre saldo anterior");
        verificar(corrente.sacarValor(120).equals(Conta.MENSAGEM_SAQUE_SUCESSO), "Saque com crédito");
        igual(30, corrente.getLimiteCredito(), "Crédito restante");
        verificar(poupanca.sacarValor(300).equals(Conta.MENSAGEM_SALDO_INSUFICIENTE), "Saque insuficiente");
        falha(IllegalArgumentException.class, () -> corrente.setLimiteCredito(-1));
        falha(IllegalArgumentException.class, () -> poupanca.setTaxaRendimento(Double.NaN));
        falha(IllegalArgumentException.class, () -> poupanca.aplicarTaxa(-1, 10));
        falha(IllegalArgumentException.class, () -> corrente.setNumeroConta(0));
        falha(IllegalArgumentException.class, () -> new ContaPoupanca(-1, titular));
        falha(IllegalArgumentException.class, () -> corrente.restaurarEstado(new ContaCorrente(titular).capturarEstado()));
        ContaRepository repo = new ContaRepository() {
            public void inserirConta(Conta c) { throw new UnsupportedOperationException(); }
            public void atualizarConta(Conta c) { throw new RepositoryException("Falha simulada", null); }
            public Conta buscarConta(Cliente c) { return null; }
        };
        MovimentacaoContaService service = new MovimentacaoContaService(repo);
        falha(RepositoryException.class, () -> service.depositar(corrente, 20));
        igual(0, corrente.getSaldoAtual(), "Rollback em memória do saldo");
        igual(30, corrente.getLimiteCredito(), "Rollback em memória do limite");
        LocalDateTime data = LocalDateTime.of(2026, 11, 26, 12, 30);
        Transacao t = new Transacao(20, 1, 2, data);
        verificar(t.getDataTransacao().equals(data), "Data e hora");
        verificar(t.gerarRelatorio().contains(data.toString()), "Relatório");
        int[] chamadas = {0};
        CadastroClienteRepository cadastro = (cliente, conta) -> {
            chamadas[0]++;
            verificar(cliente.getCpf().equals("12345678901"), "CPF normalizado");
            verificar(cliente.getEmail().equals("ana@example.com"), "E-mail normalizado");
            cliente.setIdCliente(2); conta.setNumeroConta(3);
            verificar(conta.getIdCliente() == cliente.getIdCliente(), "Conta vinculada ao mesmo objeto");
            return new ClienteResumo(2, cliente.getNome(), cliente.getCpf(), cliente.getEndereco(), cliente.getEmail(), 3, conta.getTipoConta().name());
        };
        CadastroClienteService abertura = new CadastroClienteService(cadastro, Map.of(
                Conta.TipoConta.CORRENTE, ContaCorrente::new, Conta.TipoConta.POUPANCA, ContaPoupanca::new));
        for (Conta.TipoConta tipo : abertura.modalidadesDisponiveis()) {
            ClienteResumo resumo = abertura.cadastrarCliente("Ana Silva", "123.456.789-01", "Rua A", "ANA@example.com", "teste", tipo);
            verificar(resumo.getTipoConta().equals(tipo.name()), "Modalidade criada");
        }
        falha(IllegalArgumentException.class, () -> abertura.cadastrarCliente("Ana Silva", "12345678901", "Rua A", "inválido", "teste", Conta.TipoConta.CORRENTE));
        verificar(chamadas[0] == 2, "Dados inválidos não chegam ao repositório");
        System.out.println("OK: " + verificacoes + " verificações de domínio e cadastro.");
    }
}
