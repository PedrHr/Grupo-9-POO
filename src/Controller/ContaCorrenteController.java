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

    public ContaCorrenteController(
            ContaCorrenteRepository contaRepository,
            MovimentacaoContaService movimentacaoContaService
    ) {
        this.contaRepository = Objects.requireNonNull(
                contaRepository, "O repositório de contas correntes é obrigatório.");
        this.movimentacaoContaService = Objects.requireNonNull(
                movimentacaoContaService, "O serviço de movimentação é obrigatório.");
    }

    public void inserirConta(ContaCorrente contaCorrente) {
        contaRepository.inserirConta(contaCorrente);
    }

    public String depositar(ContaCorrente contaCorrente, double valor) {
        return movimentacaoContaService.depositar(contaCorrente, valor);
    }

    public String sacar(ContaCorrente contaCorrente, double valor) {
        return movimentacaoContaService.sacar(contaCorrente, valor);
    }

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

    public Conta buscarContaCliente(Cliente cliente) {
        return contaRepository.buscarConta(cliente);
    }
}
