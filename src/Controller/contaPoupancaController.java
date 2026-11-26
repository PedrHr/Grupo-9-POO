package Controller;

import Model.Conta;
import Model.contaPoupanca;
import Repository.ContaRepository;
import Service.MovimentacaoContaService;
import Model.Cliente;

import java.util.Objects;

/** Encaminha as solicitações de conta poupança para o contrato recebido. */
public class contaPoupancaController {

    private final ContaRepository contaRepository;
    private final MovimentacaoContaService movimentacaoContaService;

    public contaPoupancaController(
            ContaRepository contaRepository,
            MovimentacaoContaService movimentacaoContaService
    ) {
        this.contaRepository = Objects.requireNonNull(contaRepository,
                "O repositório de contas é obrigatório.");
        this.movimentacaoContaService = Objects.requireNonNull(movimentacaoContaService,
                "O serviço de movimentação é obrigatório.");
    }

    public void inserirConta(contaPoupanca contaPoupanca) {
        contaRepository.inserirConta(contaPoupanca);
    }

    public String depositar(contaPoupanca contaPoupanca, double valor) {
        return movimentacaoContaService.depositar(contaPoupanca, valor);
    }

    public String sacar(contaPoupanca contaPoupanca, double valor) {
        return movimentacaoContaService.sacar(contaPoupanca, valor);
    }

    public Conta buscarContaCliente(Cliente cliente) {
        return contaRepository.buscarConta(cliente);
    }

    public String avisoSaldoInsuficiente() {
        return "Seu saldo é insuficiente para prosseguir com a operação";
    }
}
