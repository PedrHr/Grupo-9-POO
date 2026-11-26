package Model;

import java.util.Objects;

public abstract class Conta {
    public static final String MENSAGEM_DEPOSITO_SUCESSO = "Valor depositado com sucesso";
    public static final String MENSAGEM_DEPOSITO_INVALIDO = "O valor do depósito deve ser maior que zero.";
    public static final String MENSAGEM_SAQUE_SUCESSO = "Saque realizado com sucesso.";
    public static final String MENSAGEM_SAQUE_INVALIDO = "O valor do saque deve ser maior que zero.";
    public static final String MENSAGEM_SALDO_INSUFICIENTE = "Saldo insuficiente para realizar o saque.";

    private int numeroConta;
    private double saldoAtual = 0;
    private final TipoConta tipoConta;
    private final Cliente cliente;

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
        if (numeroConta <= 0) {
            throw new IllegalArgumentException("O número da conta deve ser positivo.");
        }
        this.numeroConta = numeroConta;
    }

    public double getSaldoAtual() {
        return saldoAtual;
    }

    public int getIdCliente() {
        return cliente.getIdCliente();
    }

    /** Captura o estado mutável antes de uma operação que ainda será persistida. */
    public final Estado capturarEstado() {
        return new Estado(getClass(), saldoAtual, capturarEstadoEspecifico());
    }

    /** Restaura o estado anterior quando a persistência de uma movimentação falha. */
    public final void restaurarEstado(Estado estado) {
        Objects.requireNonNull(estado, "O estado da conta é obrigatório.");
        if (estado.tipoConta != getClass()) {
            throw new IllegalArgumentException("O estado pertence a outra modalidade de conta.");
        }
        saldoAtual = estado.saldoAtual;
        restaurarEstadoEspecifico(estado.detalhesEspecificos);
    }

    /** Permite que subclasses capturem atributos alterados por suas regras de movimentação. */
    protected Object capturarEstadoEspecifico() {
        return null;
    }

    /** Restaura atributos específicos capturados pela subclasse. */
    protected void restaurarEstadoEspecifico(Object detalhesEspecificos) {
        // A classe base não possui atributos mutáveis específicos além do saldo.
    }

    public static final class Estado {
        private final Class<?> tipoConta;
        private final double saldoAtual;
        private final Object detalhesEspecificos;

        private Estado(Class<?> tipoConta, double saldoAtual, Object detalhesEspecificos) {
            this.tipoConta = tipoConta;
            this.saldoAtual = saldoAtual;
            this.detalhesEspecificos = detalhesEspecificos;
        }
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
