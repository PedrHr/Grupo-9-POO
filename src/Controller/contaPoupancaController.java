package Controller;

import Model.Cliente;
import Model.Conta;
import Model.ContaPoupanca;
import Repository.ContaRepository;
import Service.MovimentacaoContaService;

import java.util.Objects;

/** Encaminha as solicitações de conta poupança aos casos de uso e repositórios. */
public class ContaPoupancaController {

    private final ContaRepository contaRepository;
    private final MovimentacaoContaService movimentacaoContaService;

    public ContaPoupancaController(
            ContaRepository contaRepository,
            MovimentacaoContaService movimentacaoContaService
    ) {
        this.contaRepository = Objects.requireNonNull(
                contaRepository, "O repositório de contas é obrigatório.");
        this.movimentacaoContaService = Objects.requireNonNull(
                movimentacaoContaService, "O serviço de movimentação é obrigatório.");
    }

    public void inserirConta(ContaPoupanca contaPoupanca) {
        contaRepository.inserirConta(contaPoupanca);
    }

    public String depositar(ContaPoupanca contaPoupanca, double valor) {
        return movimentacaoContaService.depositar(contaPoupanca, valor);
    }

    public String sacar(ContaPoupanca contaPoupanca, double valor) {
        return movimentacaoContaService.sacar(contaPoupanca, valor);
    }

    public Conta buscarContaCliente(Cliente cliente) {
        return contaRepository.buscarConta(cliente);
    }
}
