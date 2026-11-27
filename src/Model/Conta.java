package Model;

import java.util.Objects;

/** Representa o estado e as operações comuns das contas bancárias, especializadas por modalidade. */
public abstract class Conta {
    /** Resultado textual de depósito concluído. */
    public static final String MENSAGEM_DEPOSITO_SUCESSO = "Valor depositado com sucesso";
    /** Resultado textual de depósito com valor inválido. */
    public static final String MENSAGEM_DEPOSITO_INVALIDO = "O valor do depósito deve ser maior que zero.";
    /** Resultado textual de saque concluído. */
    public static final String MENSAGEM_SAQUE_SUCESSO = "Saque realizado com sucesso.";
    /** Resultado textual de saque com valor inválido. */
    public static final String MENSAGEM_SAQUE_INVALIDO = "O valor do saque deve ser maior que zero.";
    /** Resultado textual de saque sem recursos suficientes. */
    public static final String MENSAGEM_SALDO_INSUFICIENTE = "Saldo insuficiente para realizar o saque.";

    private int numeroConta;
    private double saldoAtual = 0;
    private final TipoConta tipoConta;
    private final Cliente cliente;

    /**
     * Inicializa a conta com saldo zero e titular definido.
     * @param tipoConta modalidade da conta
     * @param cliente cliente titular da conta
     * @throws NullPointerException se um argumento obrigatório for nulo
     */
    protected Conta(TipoConta tipoConta, Cliente cliente) {
        this(0, tipoConta, cliente);
    }

    /**
     * Inicializa a conta com o saldo informado e o titular.
     * @param saldoAtual saldo inicial, finito e não negativo
     * @param tipoConta modalidade da conta
     * @param cliente cliente titular da conta
     * @throws NullPointerException se um argumento obrigatório for nulo
     * @throws IllegalArgumentException se o saldo inicial for negativo ou não finito
     */
    protected Conta(double saldoAtual, TipoConta tipoConta, Cliente cliente) {
        if (!Double.isFinite(saldoAtual) || saldoAtual < 0) {
            throw new IllegalArgumentException("O saldo inicial deve ser um valor finito e não negativo.");
        }
        this.saldoAtual = saldoAtual;
        this.tipoConta = Objects.requireNonNull(tipoConta, "O tipo da conta é obrigatório.");
        this.cliente = Objects.requireNonNull(cliente, "O cliente da conta é obrigatório.");
    }

    /**
     * Identificador aberto de modalidade, independente de um conjunto fechado de constantes.
     * @param name código persistido da modalidade
     */
    public record TipoConta(String name) {
        /** Identificador persistido da conta corrente. */
        public static final TipoConta CORRENTE = new TipoConta("CORRENTE");
        /** Identificador persistido da conta poupança. */
        public static final TipoConta POUPANCA = new TipoConta("POUPANCA");

        /**
         * Cria um identificador estável para persistência e registro de extensões.
         * @param name código em maiúsculas, com até 40 caracteres ASCII
         * @throws IllegalArgumentException se o código for inválido
         */
        public TipoConta {
            if (name == null || !name.matches("[A-Z][A-Z0-9_]{0,39}")) {
                throw new IllegalArgumentException("Código de modalidade inválido.");
            }
        }

        /**
         * Reconstrói um identificador a partir de seu código persistido.
         * @param codigo código da modalidade
         * @return identificador de modalidade, comparável por valor
         * @throws IllegalArgumentException se o código for inválido
         */
        public static TipoConta valueOf(String codigo) {
            return new TipoConta(codigo);
        }

        /**
         * Apresenta o nome legível da modalidade; códigos novos não exigem alteração desta classe.
         * @return nome legível
         */
        public String rotulo() {
            if (equals(POUPANCA)) return "Poupança";
            String texto = name.toLowerCase(java.util.Locale.ROOT).replace('_', ' ');
            return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
        }
    }

    /**
     * Retorna modalidade da conta.
     * @return modalidade da conta
     */
    public final TipoConta getTipoConta() {
        return tipoConta;
    }

    /**
     * Retorna número da conta, ou zero antes da persistência.
     * @return número da conta, ou zero antes da persistência
     */
    public final int getNumeroConta() {
        return numeroConta;
    }

    /**
     * Define número da conta.
     * @param numeroConta número da conta
     * @throws IllegalArgumentException se o identificador não for positivo
     */
    public final void setNumeroConta(int numeroConta) {
        if (numeroConta <= 0) {
            throw new IllegalArgumentException("O número da conta deve ser positivo.");
        }
        this.numeroConta = numeroConta;
    }

    /**
     * Retorna saldo atual da conta.
     * @return saldo atual da conta
     */
    public final double getSaldoAtual() {
        return saldoAtual;
    }

    /**
     * Retorna identificador do cliente, ou zero antes da persistência.
     * @return identificador do cliente, ou zero antes da persistência
     */
    public final int getIdCliente() {
        return cliente.getIdCliente();
    }

    /**
     * Verifica se esta conta pertence à mesma instância de cliente do cadastro.
     * @param titular cliente esperado
     * @return true se o titular for o objeto recebido
     */
    public final boolean pertenceA(Cliente titular) { return cliente == titular; }

    /**
     * Captura o estado mutável antes de uma operação que ainda será persistida.
     * @return instantâneo do saldo e dos detalhes específicos
     */
    public final Estado capturarEstado() {
        return new Estado(this, saldoAtual, capturarEstadoEspecifico());
    }

    /**
     * Restaura o estado anterior quando a persistência de uma movimentação falha.
     * @param estado instantâneo a restaurar
     * @throws NullPointerException se o estado for nulo
     * @throws IllegalArgumentException se o estado pertencer a outra conta
     */
    public final void restaurarEstado(Estado estado) {
        Objects.requireNonNull(estado, "O estado da conta é obrigatório.");
        if (estado.conta != this) {
            throw new IllegalArgumentException("O estado pertence a outra conta.");
        }
        saldoAtual = estado.saldoAtual;
        restaurarEstadoEspecifico(estado.detalhesEspecificos);
    }

    /**
     * Permite que subclasses capturem atributos alterados por suas regras de movimentação.
     * @return detalhes específicos ou {@code null} quando inexistentes
     */
    protected Object capturarEstadoEspecifico() {
        return null;
    }

    /**
     * Restaura atributos específicos capturados pela subclasse.
     * @param detalhesEspecificos estado específico capturado anteriormente
     */
    protected void restaurarEstadoEspecifico(Object detalhesEspecificos) {
        // A classe base não possui atributos mutáveis específicos além do saldo.
    }

    /** Instantâneo do saldo e dos detalhes específicos de uma modalidade, utilizado na recuperação de falhas. */
    public static final class Estado {
        private final Conta conta;
        private final double saldoAtual;
        private final Object detalhesEspecificos;

        private Estado(Conta conta, double saldoAtual, Object detalhesEspecificos) {
            this.conta = conta;
            this.saldoAtual = saldoAtual;
            this.detalhesEspecificos = detalhesEspecificos;
        }
    }

    // Métodos de domínio

    /**
     * Realiza um depósito positivo e finito, aplicando as regras da modalidade.
     * @param valorDeposito valor monetário do depósito
     * @return mensagem padronizada de sucesso ou de valor inválido
     */
    public final String depositarValor(double valorDeposito) {
        if (!Double.isFinite(valorDeposito) || valorDeposito <= 0) {
            return MENSAGEM_DEPOSITO_INVALIDO;
        }
        Estado anterior = capturarEstado();
        try {
            if (efetuarDeposito(valorDeposito)) return MENSAGEM_DEPOSITO_SUCESSO;
        } catch (RuntimeException erro) {
            restaurarAposFalha(anterior, erro);
            throw erro;
        }
        restaurarEstado(anterior);
        return MENSAGEM_DEPOSITO_INVALIDO;
    }

    /**
     * Ponto de extensão do depósito. Recebe apenas valores positivos e finitos.
     * Subclasses devem usar as operações protegidas pelo domínio e capturar todos os detalhes mutáveis em um instantâneo independente.
     * @param valor valor validado
     * @return true se a modalidade aceitar e efetuar o depósito; false se rejeitar
     */
    protected boolean efetuarDeposito(double valor) {
        if (!Double.isFinite(saldoAtual + valor)) return false;
        aumentarSaldo(valor);
        return true;
    }

    private void restaurarAposFalha(Estado anterior, RuntimeException erro) {
        try { restaurarEstado(anterior); }
        catch (RuntimeException restauracao) { erro.addSuppressed(restauracao); }
    }

    /**
     * Acrescenta o depósito e o rendimento calculado sobre o saldo anterior ao saldo da conta.
     * @param taxaRendimento taxa de rendimento em forma decimal
     * @param valorDeposito valor monetário do depósito
     * @throws IllegalArgumentException se a taxa, o depósito ou o saldo resultante forem inválidos
     */
    public final void aplicarTaxa(double taxaRendimento, double valorDeposito) {
        double novoSaldo = saldoAtual + valorDeposito + saldoAtual * taxaRendimento;
        if (!Double.isFinite(taxaRendimento) || taxaRendimento < 0
                || !Double.isFinite(valorDeposito) || valorDeposito <= 0
                || !Double.isFinite(novoSaldo)) {
            throw new IllegalArgumentException("Taxa, depósito ou saldo resultante inválido.");
        }
        this.saldoAtual = novoSaldo;
    }

    /**
     * Realiza um saque positivo e finito se houver recursos disponíveis conforme a modalidade.
     * @param valorSacar valor monetário do saque
     * @return mensagem de sucesso, valor inválido ou recursos insuficientes
     */
    public final String sacarValor(double valorSacar) {
        if (!Double.isFinite(valorSacar) || valorSacar <= 0) {
            return MENSAGEM_SAQUE_INVALIDO;
        }
        Estado anterior = capturarEstado();
        try {
            if (efetuarSaque(valorSacar)) return MENSAGEM_SAQUE_SUCESSO;
        } catch (RuntimeException erro) {
            restaurarAposFalha(anterior, erro);
            throw erro;
        }
        restaurarEstado(anterior);
        return MENSAGEM_SALDO_INSUFICIENTE;
    }

    /**
     * Ponto de extensão do saque. Recebe apenas valores positivos e finitos.
     * @param valor valor validado
     * @return true se a modalidade efetuar o saque; false se não houver recursos suficientes
     */
    protected boolean efetuarSaque(double valor) {
        if (saldoAtual < valor) return false;
        diminuirSaldo(valor);
        return true;
    }

    /**
     * Subtrai o valor positivo somente se houver saldo suficiente; caso contrário, mantém o saldo.
     * @param valorSacar valor monetário do saque
     */
    public final void diminuirSaldo(double valorSacar) {
        if (saldoAtual >= valorSacar && valorSacar > 0) {
            this.saldoAtual -= valorSacar;
        }
    }

    /**
     * Acrescenta um valor positivo e finito ao saldo; ignora valores inválidos.
     * @param valorDeposito valor monetário do depósito
     */
    public final void aumentarSaldo(double valorDeposito) {
        if (Double.isFinite(valorDeposito) && valorDeposito > 0
                && Double.isFinite(saldoAtual + valorDeposito)) {
            this.saldoAtual += valorDeposito;
        }
    }
}
