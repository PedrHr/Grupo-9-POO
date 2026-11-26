package Model;

import java.util.Objects;

public abstract class Conta {
    protected static final String MENSAGEM_DEPOSITO_SUCESSO = "Valor depositado com sucesso";
    protected static final String MENSAGEM_DEPOSITO_INVALIDO = "O valor do depósito deve ser maior que zero.";
    protected static final String MENSAGEM_SAQUE_SUCESSO = "Saque realizado com sucesso.";
    protected static final String MENSAGEM_SAQUE_INVALIDO = "O valor do saque deve ser maior que zero.";
    protected static final String MENSAGEM_SALDO_INSUFICIENTE = "Saldo insuficiente para realizar o saque.";

    private int numeroConta;
    private double saldoAtual = 0;
    private final TipoConta tipoConta;
    private final Cliente cliente;
    private double saldoAtualInicial = 0;

    protected Conta(TipoConta tipoConta, Cliente cliente) {
        this(0, tipoConta, cliente);
    }

    protected Conta(double saldoAtual, TipoConta tipoConta, Cliente cliente) {
        if (!Double.isFinite(saldoAtual) || saldoAtual < 0) {
            throw new IllegalArgumentException("O saldo inicial deve ser um valor finito e não negativo.");
        }
        this.saldoAtual = saldoAtual;
        this.tipoConta = Objects.requireNonNull(tipoConta, "O tipo da conta é obrigatório.");
        this.cliente = Objects.requireNonNull(cliente, "O cliente da conta é obrigatório.");
    }

    public enum TipoConta {
        CORRENTE, POUPANCA
    }

    public TipoConta getTipoConta() {
        return tipoConta;
    }

    public int getNumeroConta() {
        return numeroConta;
    }

    public void setNumeroConta(int numeroConta) {
        this.numeroConta = numeroConta;
    }

    public double getSaldoAtual() {
        return saldoAtual;
    }

    public double getSaldoAtualInicial() {
        return saldoAtualInicial;
    }

    public int getIdCliente() {
        return cliente.getIdCliente();
    }

    // Métodos de domínio

    public String depositarValor(double valorDeposito) {
        if (!Double.isFinite(valorDeposito) || valorDeposito <= 0) {
            return MENSAGEM_DEPOSITO_INVALIDO;
        }

        aumentarSaldo(valorDeposito);
        return MENSAGEM_DEPOSITO_SUCESSO;
    }

    public void aplicarTaxa(double taxaRendimento, double valorDeposito) {
        this.saldoAtual = (getSaldoAtual() + valorDeposito) + (getSaldoAtual() * taxaRendimento);
    }

    public String sacarValor(double valorSacar) {
        if (!Double.isFinite(valorSacar) || valorSacar <= 0) {
            return MENSAGEM_SAQUE_INVALIDO;
        }
        if (saldoAtual < valorSacar) {
            return MENSAGEM_SALDO_INSUFICIENTE;
        }

        diminuirSaldo(valorSacar);
        return MENSAGEM_SAQUE_SUCESSO;
    }

    public void diminuirSaldo(double valorSacar) {
        if (saldoAtual >= valorSacar && valorSacar > 0) {
            this.saldoAtual -= valorSacar;
        }
    }

    public void aumentarSaldo(double valorDeposito) {
        if (Double.isFinite(valorDeposito) && valorDeposito > 0) {
            this.saldoAtual += valorDeposito;
        }
    }
}
