package Repository;

import Model.Transacao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Map;
import java.util.OptionalInt;

/** Define somente as operações de persistência necessárias ao caso de uso de transferência. */
public interface TransferenciaRepository {

    void iniciarTransacao() throws SQLException;

    OptionalInt buscarContaCorrentePorNumero(int numeroConta) throws SQLException;

    OptionalInt buscarContaCorrentePorChave(long chaveTransacao) throws SQLException;

    Map<Integer, BigDecimal> bloquearSaldos(int numeroContaOrigem, int numeroContaDestino)
            throws SQLException;

    boolean debitarSaldo(int numeroConta, BigDecimal valor) throws SQLException;

    boolean creditarSaldo(int numeroConta, BigDecimal valor) throws SQLException;

    void salvarTransacao(Transacao transacao, BigDecimal valor, int numeroContaDestino)
            throws SQLException;

    void confirmarTransacao() throws SQLException;

    void cancelarTransacao() throws SQLException;

    void restaurarAutoCommit() throws SQLException;
}
