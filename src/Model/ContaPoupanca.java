package Model;

/** Conta que aplica rendimento sobre o saldo anterior quando recebe um depósito. */
public class ContaPoupanca extends Conta {

    private double taxaRendimento = 0.010;

    /**
     * Inicializa uma poupança com saldo zero e taxa padrão de 1%.
     * @param cliente cliente titular da conta
     * @throws NullPointerException se um argumento obrigatório for nulo
     */
    public ContaPoupanca(Cliente cliente) {
        super(TipoConta.POUPANCA, cliente);
    }

    /**
     * Inicializa uma poupança com taxa padrão de 1% e saldo informado.
     * @param saldoAtual saldo inicial, finito e não negativo
     * @param cliente cliente titular da conta
     * @throws NullPointerException se um argumento obrigatório for nulo
     * @throws IllegalArgumentException se o saldo inicial for negativo ou não finito
     */
    public ContaPoupanca(double saldoAtual, Cliente cliente) {
        super(saldoAtual, TipoConta.POUPANCA, cliente);
    }

    /**
     * Retorna taxa de rendimento em forma decimal.
     * @return taxa de rendimento em forma decimal
     */
    public double getTaxaRendimento() {
        return taxaRendimento;
    }

    /**
     * Define taxa de rendimento em forma decimal.
     * @param taxaRendimento taxa de rendimento em forma decimal
     * @throws IllegalArgumentException se a taxa for negativa ou não finita
     */
    public void setTaxaRendimento(double taxaRendimento) {
        if (!Double.isFinite(taxaRendimento) || taxaRendimento < 0) {
            throw new IllegalArgumentException("A taxa deve ser finita e não negativa.");
        }
        this.taxaRendimento = taxaRendimento;
    }

    /**
     * {@inheritDoc} Acrescenta o rendimento da taxa sobre o saldo anterior ao valor depositado.
     */
    @Override
    public String depositarValor(double valorDeposito) {
        if (!Double.isFinite(valorDeposito) || valorDeposito <= 0
                || !Double.isFinite(getSaldoAtual() + valorDeposito + getSaldoAtual() * taxaRendimento)) {
            return MENSAGEM_DEPOSITO_INVALIDO;
        }

        aplicarTaxa(taxaRendimento, valorDeposito);
        return MENSAGEM_DEPOSITO_SUCESSO;
    }
}
