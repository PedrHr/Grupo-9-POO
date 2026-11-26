package Controller;

import Model.Cliente;
import Model.Conta;
import Model.contaCorrente;
import Repository.ContaCorrenteRepository;
import Service.MovimentacaoContaService;

import java.util.Objects;

/** Encaminha as solicitações de conta corrente para o contrato recebido. */
public class contaCorrenteController {

    private final ContaCorrenteRepository contaRepository;
    private final MovimentacaoContaService movimentacaoContaService;

    public contaCorrenteController(ContaCorrenteRepository contaRepository, MovimentacaoContaService movimentacaoContaService) {
        this.contaRepository = Objects.requireNonNull(contaRepository, "O repositório de contas correntes é obrigatório.");
        this.movimentacaoContaService = Objects.requireNonNull(movimentacaoContaService, "O serviço de movimentação é obrigatório.");
    }

    public void inserirConta(contaCorrente contaCorrente) {
        contaRepository.inserirConta(contaCorrente);
    }

    public String depositar(contaCorrente contaCorrente, double valor) {
        return movimentacaoContaService.depositar(contaCorrente, valor);
    }

    public String sacar(contaCorrente contaCorrente, double valor) {
        return movimentacaoContaService.sacar(contaCorrente, valor);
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
}
