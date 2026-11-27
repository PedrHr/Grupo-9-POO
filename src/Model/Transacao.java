package Model;

import java.time.LocalDateTime;

/** Representa os dados de uma transferência, incluindo origem, destino, valor e data. */
public class Transacao {
    private int idTransacao;
    private double valor;
    private int contaOrigem;
    private long contaDestino;
    private LocalDateTime dataTransacao;


    /**
     * Cria os dados de uma transferência; a validação da operação ocorre no caso de uso.
     * @param valorTransacao valor monetário da transferência
     * @param contaOrigem número da conta de origem
     * @param contaDestino identificador de destino (chave ou número, conforme a etapa da transferência)
     * @param dataTransacao data e hora da transferência
     */
    public Transacao(double valorTransacao, int contaOrigem, long contaDestino, LocalDateTime dataTransacao) {
        this.valor = valorTransacao;
        this.contaOrigem = contaOrigem;
        this.contaDestino = contaDestino;
        this.dataTransacao = dataTransacao;
    }

    /**
     * Define valor monetário da operação.
     * @param valor valor monetário da operação
     */
    public void setValor(double valor) {
        this.valor = valor;
    }

    /**
     * Retorna valor monetário armazenado.
     * @return valor monetário armazenado
     */
    public double getValor() {
        return valor;
    }

    /**
     * Define número da conta de origem.
     * @param contaOrigem número da conta de origem
     */
    public void setContaOrigem(int contaOrigem) {
        this.contaOrigem = contaOrigem;
    }

    /**
     * Retorna número da conta de origem.
     * @return número da conta de origem
     */
    public int getContaOrigem() {
        return contaOrigem;
    }

    /**
     * Define identificador de destino (chave ou número, conforme a etapa da transferência).
     * @param contaDestino identificador de destino (chave ou número, conforme a etapa da transferência)
     */
    public void setContaDestino(long contaDestino) {
        this.contaDestino = contaDestino;
    }

    /**
     * Retorna identificador de destino armazenado.
     * @return identificador de destino armazenado
     */
    public long getContaDestino() {
        return contaDestino;
    }

    /**
     * Define data e hora da transferência.
     * @param dataTransacao data e hora da transferência
     */
    public void setDataTransacao(LocalDateTime dataTransacao) {
        this.dataTransacao = dataTransacao;
    }

    /**
     * Retorna data e hora da transferência.
     * @return data e hora da transferência
     */
    public LocalDateTime getDataTransacao() {
        return dataTransacao;
    }

    /**
     * Retorna identificador da transferência, ou zero antes da persistência.
     * @return identificador da transferência, ou zero antes da persistência
     */
    public int getIdTransacao() {
        return idTransacao;
    }

    /**
     * Define identificador positivo da transferência.
     * @param idTransacao identificador positivo da transferência
     * @throws IllegalArgumentException se o identificador não for positivo
     */
    public void setIdTransacao(int idTransacao) {
        if (idTransacao <= 0) {
            throw new IllegalArgumentException("O identificador da transação deve ser positivo.");
        }
        this.idTransacao = idTransacao;
    }

    /**
     * Formata código, valor, origem, destino e data da transação em texto de várias linhas.
     * @return relatório textual da transferência
     */
    public String gerarRelatorio() {
        return "Código: " + getIdTransacao() + System.lineSeparator()
                + "Valor: " + String.format("R$ %.2f", getValor()) + System.lineSeparator()
                + "Conta de origem: " + getContaOrigem() + System.lineSeparator()
                + "Conta de destino: " + getContaDestino() + System.lineSeparator()
                + "Data: " + getDataTransacao();

    }

}
