package Repository;

import Model.ContaCorrente;

/** Estende o contrato comum de contas com a operação exclusiva da conta corrente. */
public interface ContaCorrenteRepository extends ContaRepository {

    /**
     * Atualiza a chave de transação da conta corrente.
     *
     * @param conta conta corrente cuja chave será atualizada
     * @throws NullPointerException se a conta for nula
     * @throws IllegalArgumentException se a conta não tiver número válido
     * @throws RepositoryException se a atualização falhar
     */
    void adicionarChaveTransacao(ContaCorrente conta);
}
