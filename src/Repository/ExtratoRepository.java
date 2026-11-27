package Repository;

import Model.Transacao;

import java.util.List;

/** Define a consulta de histórico de transações de uma conta. */
public interface ExtratoRepository {

    /**
     * Consulta as transferências associadas ao número de conta informado.
     * @param numeroConta número da conta
     * @return lista de transferências, vazia quando não houver registros
     * @throws Repository.RepositoryException se ocorrer falha de persistência
     */
    List<Transacao> buscarExtrato(int numeroConta);
}
