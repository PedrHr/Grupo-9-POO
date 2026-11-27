package Controller;

import Model.Cliente;
import Model.Conta;
import Model.ContaCorrente;
import Repository.ContaCorrenteRepository;
import Repository.RepositoryException;
import Service.MovimentacaoContaService;

import java.util.Objects;

/** Encaminha as solicitações de conta corrente aos casos de uso e repositórios. */
public class ContaCorrenteController {

    private static final String MENSAGEM_CHAVE_ATUALIZADA =
            "Você definiu sua nova chave de transação com sucesso!";

    private final ContaCorrenteRepository contaRepository;
    private final MovimentacaoContaService movimentacaoContaService;

    /**
     * Inicializa o controller de conta corrente com o repositório e o caso de uso de movimentações.
     * @param contaRepository repositório para persistência e consulta das contas
     * @param movimentacaoContaService caso de uso de depósito e saque
     * @throws NullPointerException se um argumento obrigatório for nulo
     */
    public ContaCorrenteController(
            ContaCorrenteRepository contaRepository,
            MovimentacaoContaService movimentacaoContaService
    ) {
        this.contaRepository = Objects.requireNonNull(
                contaRepository, "O repositório de contas correntes é obrigatório.");
        this.movimentacaoContaService = Objects.requireNonNull(
                movimentacaoContaService, "O serviço de movimentação é obrigatório.");
    }

    /**
     * Encaminha a persistência da nova conta e de seus detalhes ao repositório.
     * @param contaCorrente conta corrente que será movimentada
     * @throws Repository.RepositoryException se ocorrer falha de persistência
     */
    public void inserirConta(ContaCorrente contaCorrente) {
        contaRepository.inserirConta(contaCorrente);
    }

    /**
     * Encaminha o depósito ao serviço, que coordena a regra de domínio e a persistência.
     * @param contaCorrente conta corrente que será movimentada
     * @param valor valor monetário da operação
     * @return mensagem de sucesso ou validação da movimentação
     * @throws Repository.RepositoryException se ocorrer falha de persistência
     */
    public String depositar(ContaCorrente contaCorrente, double valor) {
        return movimentacaoContaService.depositar(contaCorrente, valor);
    }

    /**
     * Encaminha o saque ao serviço, que coordena a regra de domínio e a persistência.
     * @param contaCorrente conta corrente que será movimentada
     * @param valor valor monetário da operação
     * @return mensagem de sucesso ou validação da movimentação
     * @throws Repository.RepositoryException se ocorrer falha de persistência
     */
    public String sacar(ContaCorrente contaCorrente, double valor) {
        return movimentacaoContaService.sacar(contaCorrente, valor);
    }

    /**
     * Gera e persiste uma nova chave, restaurando a anterior se a falha for conhecida.
     * @param contaCorrente conta corrente que será movimentada
     * @return mensagem de confirmação da alteração
     * @throws Repository.RepositoryException se ocorrer falha de persistência
     */
    public String adicionarChaveTransacao(ContaCorrente contaCorrente) {
        Objects.requireNonNull(contaCorrente, "A conta corrente é obrigatória.");

        long chaveAnterior = contaCorrente.getChaveTransacao();
        contaCorrente.gerarChaveTransacao();

        try {
            contaRepository.adicionarChaveTransacao(contaCorrente);
            return MENSAGEM_CHAVE_ATUALIZADA;
        } catch (RuntimeException erroAtualizacao) {
            if (!(erroAtualizacao instanceof RepositoryException erroRepositorio)
                    || !erroRepositorio.isResultadoIndeterminado()) {
                contaCorrente.setChaveTransacao(chaveAnterior);
            }
            throw erroAtualizacao;
        }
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
