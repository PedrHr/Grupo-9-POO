package Controller;

import Model.Conta;
import Model.contaPoupanca;
import ModelDAO.ContaDAOFactory;
import ModelDAO.contaDAO;

/** Encaminha as operações da conta poupança para a camada de persistência. */
public class contaPoupancaController {

    private final contaDAO contaDAO = ContaDAOFactory.criar();

    public void inserirConta(contaPoupanca contaPoupanca) {
        contaDAO.inserirConta(contaPoupanca);
    }

    public String inserirDeposito(contaPoupanca contaPoupanca) {
        return contaDAO.inserirDeposito(contaPoupanca);
    }

    public String sacarValor(contaPoupanca contaPoupanca) {
        return contaDAO.sacarValor(contaPoupanca);
    }

    public String avisoSaldoInsuficiente() {
        return "Seu saldo é insuficiente para prosseguir com a operação";
    }

    public double getSaldoInicial() {
        return 0;
    }
}
