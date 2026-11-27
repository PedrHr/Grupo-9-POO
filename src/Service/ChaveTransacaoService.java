package Service;

import Model.ContaCorrente;
import Repository.ContaCorrenteRepository;
import Repository.RepositoryException;
import java.util.Objects;

/** Coordena a geração e a persistência de chaves de transação de contas correntes. */
public final class ChaveTransacaoService {
    private static final String MENSAGEM_CHAVE_ATUALIZADA =
            "Você definiu sua nova chave de transação com sucesso!";
    private final ContaCorrenteRepository contaRepository;

    /**
     * Recebe o contrato de persistência especializado.
     * @param contaRepository repositório de contas correntes
     */
    public ChaveTransacaoService(ContaCorrenteRepository contaRepository) {
        this.contaRepository = Objects.requireNonNull(contaRepository);
    }

    /**
     * Gera e persiste a chave; restaura a anterior se a falha for conhecida.
     * @param contaCorrente conta a alterar
     * @return mensagem de confirmação
     * @throws RepositoryException se a persistência falhar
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
}
