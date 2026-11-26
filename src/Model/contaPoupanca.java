package Model;

public class ContaPoupanca extends Conta {

    private double taxaRendimento = 0.010;

    public ContaPoupanca(Cliente cliente) {
        super(TipoConta.POUPANCA, cliente);
    }

    public ContaPoupanca(double saldoAtual, Cliente cliente) {
        super(saldoAtual, TipoConta.POUPANCA, cliente);
    }

    public double getTaxaRendimento() {
        return taxaRendimento;
    }

    public void setTaxaRendimento(double taxaRendimento) {
        this.taxaRendimento = taxaRendimento;
    }

    @Override
    public String depositarValor(double valorDeposito) {
        if (!Double.isFinite(valorDeposito) || valorDeposito <= 0) {
            return MENSAGEM_DEPOSITO_INVALIDO;
        }

        aplicarTaxa(taxaRendimento, valorDeposito);
        return MENSAGEM_DEPOSITO_SUCESSO;
    }
}
