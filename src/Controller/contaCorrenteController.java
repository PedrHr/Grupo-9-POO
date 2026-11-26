package Controller;

import Model.Cliente;
import Model.Conta;
import Model.contaCorrente;
import ModelDAO.ContaDAOFactory;
import Repository.ContaCorrenteRepository;

/** Encaminha as operações da conta corrente para o repositório recebido. */
public class contaCorrenteController {

    private final ContaCorrenteRepository contaRepository;

    public contaCorrenteController() {
        this(ContaDAOFactory.criar());
    }

    public contaCorrenteController(ContaCorrenteRepository contaRepository) {
        this.contaRepository = contaRepository;
    }

    public void inserirConta(contaCorrente contaCorrente) {
        contaRepository.inserirConta(contaCorrente);
    }

    public String inserirDeposito(contaCorrente contaCorrente) {
        return contaRepository.inserirDeposito(contaCorrente);
    }

    public String sacarValor(contaCorrente contaCorrente) {
        return contaRepository.sacarValor(contaCorrente);
    }

    public String adicionarChaveTransacao(contaCorrente contaCorrente) {
        return contaRepository.adicionarChaveTransacao(contaCorrente);
    }

    public String avisoSaldoInsuficiente() {
        return "Seu saldo é insuficiente para prosseguir com a operação";
    }

    public Conta buscarContaCliente(Cliente cliente) {
        return contaRepository.buscarConta(cliente);
    }

    public double getSaldoInicial() {
        return 0;
    }
}
