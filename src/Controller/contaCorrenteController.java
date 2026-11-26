package Controller;

import Model.Cliente;
import Model.Conta;
import Model.contaCorrente;
import ModelDAO.ContaDAOFactory;
import ModelDAO.contaDAO;

/** Encaminha as operações da conta corrente para a camada de persistência. */
public class contaCorrenteController {

    private final contaDAO contaDAO = ContaDAOFactory.criar();

    public void inserirConta(contaCorrente contaCorrente) {
        contaDAO.inserirConta(contaCorrente);
    }

    public String inserirDeposito(contaCorrente contaCorrente) {
        return contaDAO.inserirDeposito(contaCorrente);
    }

    public String sacarValor(contaCorrente contaCorrente) {
        return contaDAO.sacarValor(contaCorrente);
    }

    public String adicionarChaveTransacao(contaCorrente contaCorrente) {
        return contaDAO.adicionarChaveTransacao(contaCorrente);
    }

    public String avisoSaldoInsuficiente() {
        return "Seu saldo é insuficiente para prosseguir com a operação";
    }

    public Conta buscarContaCliente(Cliente cliente) {
        return contaDAO.buscarConta(cliente);
    }

    public double getSaldoInicial() {
        return 0;
    }
}
