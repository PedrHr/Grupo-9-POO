package Controller;

import Model.Conta;
import Model.contaPoupanca;
import ModelDAO.ContaDAOFactory;
import Repository.ContaRepository;

/** Encaminha as operações da conta poupança para o repositório recebido. */
public class contaPoupancaController {

    private final ContaRepository contaRepository;

    public contaPoupancaController() {
        this(ContaDAOFactory.criar());
    }

    public contaPoupancaController(ContaRepository contaRepository) {
        this.contaRepository = contaRepository;
    }

    public void inserirConta(contaPoupanca contaPoupanca) {
        contaRepository.inserirConta(contaPoupanca);
    }

    public String inserirDeposito(contaPoupanca contaPoupanca) {
        return contaRepository.inserirDeposito(contaPoupanca);
    }

    public String sacarValor(contaPoupanca contaPoupanca) {
        return contaRepository.sacarValor(contaPoupanca);
    }

    public String avisoSaldoInsuficiente() {
        return "Seu saldo é insuficiente para prosseguir com a operação";
    }

    public double getSaldoInicial() {
        return 0;
    }
}
