package Model;

/** Conta que utiliza o saldo e, quando necessário, o limite de crédito para saques; depósitos aumentam o limite. */
public class ContaCorrente extends Conta {
    private double limiteCredito;
    private long chaveTransacao;

    /**
     * Inicializa uma conta corrente com saldo e limite zero, sem chave definida.
     * @param cliente cliente titular da conta
     * @throws NullPointerException se um argumento obrigatório for nulo
     */
    public ContaCorrente(Cliente cliente) {
        super(TipoConta.CORRENTE, cliente);
    }

    /**
     * Inicializa a conta corrente com saldo informado e chave baseada no horário atual.
     * @param saldoAtual saldo inicial, finito e não negativo
     * @param cliente cliente titular da conta
     * @throws NullPointerException se um argumento obrigatório for nulo
     * @throws IllegalArgumentException se o saldo inicial for negativo ou não finito
     */
    public ContaCorrente(double saldoAtual, Cliente cliente) {
        super(saldoAtual, TipoConta.CORRENTE, cliente);
        chaveTransacao = System.currentTimeMillis();
    }

    // Getters e setters

    /**
     * Gera e armazena uma chave baseada no horário atual em milissegundos.
     * @return nova chave armazenada
     */
    public long gerarChaveTransacao() {
        return this.chaveTransacao = System.currentTimeMillis();
    }

    /**
     * Retorna limite de crédito disponível.
     * @return limite de crédito disponível
     */
    public double getLimiteCredito() {
        return limiteCredito;
    }

    /**
     * Define limite de crédito disponível.
     * @param limiteCredito limite de crédito disponível
     * @throws IllegalArgumentException se o limite for negativo ou não finito
     */
    public void setLimiteCredito(double limiteCredito) {
        if (!Double.isFinite(limiteCredito) || limiteCredito < 0) {
            throw new IllegalArgumentException("O limite de crédito deve ser finito e não negativo.");
        }
        this.limiteCredito = limiteCredito;
    }

    /**
     * Retorna chave de transação atual, ou zero se não definida.
     * @return chave de transação atual, ou zero se não definida
     */
    public long getChaveTransacao() {
        return chaveTransacao;
    }

    /**
     * Define chave de transação; zero indica ausência quando aplicável.
     * @param chaveTransacao chave de transação; zero indica ausência quando aplicável
     * @throws IllegalArgumentException se a chave for negativa
     */
    public void setChaveTransacao(long chaveTransacao) {
        if (chaveTransacao < 0) {
            throw new IllegalArgumentException("A chave de transação não pode ser negativa.");
        }
        this.chaveTransacao = chaveTransacao;
    }

    // Métodos de domínio

    @Override
    protected Object capturarEstadoEspecifico() {
        return limiteCredito;
    }

    @Override
    protected void restaurarEstadoEspecifico(Object detalhesEspecificos) {
        limiteCredito = (double) detalhesEspecificos;
    }

    /**
     * {@inheritDoc} Utiliza primeiro o saldo e, se necessário, o limite de crédito.
     */
    @Override
    public String sacarValor(double valorSacar) {
        if (!Double.isFinite(valorSacar) || valorSacar <= 0) {
            return MENSAGEM_SAQUE_INVALIDO;
        }

        if (getSaldoAtual() >= valorSacar) {
            diminuirSaldo(valorSacar);
        } else if (getSaldoAtual() + limiteCredito >= valorSacar) {
            double creditoUtilizado = valorSacar - getSaldoAtual();
            limiteCredito -= creditoUtilizado;
            diminuirSaldo(getSaldoAtual());
        } else {
            return MENSAGEM_SALDO_INSUFICIENTE;
        }

        return MENSAGEM_SAQUE_SUCESSO;
    }

    /**
     * {@inheritDoc} Aumenta também o limite de crédito em 50% do depósito.
     */
    @Override
    public String depositarValor(double valorDeposito) {
        if (!Double.isFinite(valorDeposito) || valorDeposito <= 0
                || !Double.isFinite(getSaldoAtual() + valorDeposito)
                || !Double.isFinite(limiteCredito + valorDeposito / 2)) {
            return MENSAGEM_DEPOSITO_INVALIDO;
        }

        limiteCredito += valorDeposito / 2;
        aumentarSaldo(valorDeposito);
        return MENSAGEM_DEPOSITO_SUCESSO;
    }
}
