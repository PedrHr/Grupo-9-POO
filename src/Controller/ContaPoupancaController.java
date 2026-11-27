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

    /**
     * Inicializa o controller de poupança com o repositório e o caso de uso de movimentações.
     * @param contaRepository repositório para persistência e consulta das contas
     * @param movimentacaoContaService caso de uso de depósito e saque
     * @throws NullPointerException se um argumento obrigatório for nulo
     */
    public ContaPoupancaController(
            ContaRepository contaRepository,
            MovimentacaoContaService movimentacaoContaService
    ) {
        this.contaRepository = Objects.requireNonNull(
                contaRepository, "O repositório de contas é obrigatório.");
        this.movimentacaoContaService = Objects.requireNonNull(
                movimentacaoContaService, "O serviço de movimentação é obrigatório.");
    }

    /**
     * Encaminha a persistência da nova conta e de seus detalhes ao repositório.
     * @param contaPoupanca conta poupança que será movimentada
     * @throws Repository.RepositoryException se ocorrer falha de persistência
     */
    public void inserirConta(ContaPoupanca contaPoupanca) {
        contaRepository.inserirConta(contaPoupanca);
    }

    /**
     * Encaminha o depósito ao serviço, que coordena a regra de domínio e a persistência.
     * @param contaPoupanca conta poupança que será movimentada
     * @param valor valor monetário da operação
     * @return mensagem de sucesso ou validação da movimentação
     * @throws Repository.RepositoryException se ocorrer falha de persistência
     */
    public String depositar(ContaPoupanca contaPoupanca, double valor) {
        return movimentacaoContaService.depositar(contaPoupanca, valor);
    }

    /**
     * Encaminha o saque ao serviço, que coordena a regra de domínio e a persistência.
     * @param contaPoupanca conta poupança que será movimentada
     * @param valor valor monetário da operação
     * @return mensagem de sucesso ou validação da movimentação
     * @throws Repository.RepositoryException se ocorrer falha de persistência
     */
    public String sacar(ContaPoupanca contaPoupanca, double valor) {
        return movimentacaoContaService.sacar(contaPoupanca, valor);
    }

    /**
     * Consulta a conta vinculada ao cliente pelo repositório.
     * @param cliente cliente titular da conta
     * @return conta encontrada ou {@code null} quando inexistente
     * @throws Repository.RepositoryException se ocorrer falha de persistência
     */
    public Conta buscarContaCliente(Cliente cliente) {
        return contaRepository.buscarConta(cliente);
    }
}
