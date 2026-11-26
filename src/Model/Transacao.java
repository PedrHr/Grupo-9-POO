package Model;

import java.time.LocalDateTime;

public class Transacao {
    private int idTransacao;
    private double valor;
    private int contaOrigem;
    private long contaDestino;
    private LocalDateTime dataTransacao;


    public Transacao(double valorTransacao, int contaOrigem, long contaDestino, LocalDateTime dataTransacao) {
        this.valor = valorTransacao;
        this.contaOrigem = contaOrigem;
        this.contaDestino = contaDestino;
        this.dataTransacao = dataTransacao;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public double getValor() {
        return valor;
    }

    public void setContaOrigem(int contaOrigem) {
        this.contaOrigem = contaOrigem;
    }

    public int getContaOrigem() {
        return contaOrigem;
    }

    public void setContaDestino(long contaDestino) {
        this.contaDestino = contaDestino;
    }

    public long getContaDestino() {
        return contaDestino;
    }

    public void setDataTransacao(LocalDateTime dataTransacao) {
        this.dataTransacao = dataTransacao;
    }

    public LocalDateTime getDataTransacao() {
        return dataTransacao;
    }

    public int getIdTransacao() {
        return idTransacao;
    }

    public void setIdTransacao(int idTransacao) {
        if (idTransacao <= 0) {
            throw new IllegalArgumentException("O identificador da transação deve ser positivo.");
        }
        this.idTransacao = idTransacao;
    }

    public String gerarRelatorio() {
        return "Código: " + getIdTransacao() + System.lineSeparator()
                + "Valor: " + String.format("R$ %.2f", getValor()) + System.lineSeparator()
                + "Conta de origem: " + getContaOrigem() + System.lineSeparator()
                + "Conta de destino: " + getContaDestino() + System.lineSeparator()
                + "Data: " + getDataTransacao();

    }

}
