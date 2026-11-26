package Model;

public class ContaCorrente extends Conta {
    private double limiteCredito;
    private long chaveTransacao;

    public ContaCorrente(Cliente cliente) {
        super(TipoConta.CORRENTE, cliente);
    }

    public ContaCorrente(double saldoAtual, Cliente cliente) {
        super(saldoAtual, TipoConta.CORRENTE, cliente);
        chaveTransacao = System.currentTimeMillis();
    }

    // Getters e setters

    public long gerarChaveTransacao() {
        return this.chaveTransacao = System.currentTimeMillis();
    }

    public double getLimiteCredito() {
        return limiteCredito;
    }

    public void setLimiteCredito(double limiteCredito) {
        this.limiteCredito = limiteCredito;
    }

    public long getChaveTransacao() {
        return chaveTransacao;
    }

    public void setChaveTransacao(long chaveTransacao) {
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

    @Override
    public String depositarValor(double valorDeposito) {
        if (!Double.isFinite(valorDeposito) || valorDeposito <= 0) {
            return MENSAGEM_DEPOSITO_INVALIDO;
        }

        limiteCredito += valorDeposito / 2;
        aumentarSaldo(valorDeposito);
        return MENSAGEM_DEPOSITO_SUCESSO;
    }
}
