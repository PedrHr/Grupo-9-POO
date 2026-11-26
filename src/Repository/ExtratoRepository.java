package Repository;

import Model.Transacao;

import java.util.List;

/** Define a consulta de histórico de transações de uma conta. */
public interface ExtratoRepository {

    List<Transacao> buscarExtrato(int numeroConta);
}
