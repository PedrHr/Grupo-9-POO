package Repository;

import Model.Transacao;

import java.math.BigDecimal;
import java.util.Map;
import java.util.OptionalInt;

/** Define as operações necessárias para persistir uma transferência bancária. */
public interface TransferenciaRepository {

    void iniciarTransacao();

    OptionalInt buscarContaCorrentePorNumero(int numeroConta);

    OptionalInt buscarContaCorrentePorChave(long chaveTransacao);

    Map<Integer, BigDecimal> bloquearSaldos(int numeroContaOrigem, int numeroContaDestino);

    boolean debitarSaldo(int numeroConta, BigDecimal valor);

    boolean creditarSaldo(int numeroConta, BigDecimal valor);

    void salvarTransacao(Transacao transacao, BigDecimal valor, int numeroContaDestino);

    void confirmarTransacao();

    void cancelarTransacao();

    void restaurarAutoCommit();
}
