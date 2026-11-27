package Repository;

import Model.Transacao;

import java.math.BigDecimal;
import java.util.Map;
import java.util.OptionalInt;

/** Define as operações necessárias para persistir uma transferência bancária. */
public interface TransferenciaRepository {

    /**
     * Inicia a unidade de trabalho da transferência, antes das consultas e alterações.
     * @throws RepositoryException se ocorrer falha de persistência ou de controle transacional
     * @throws IllegalStateException se já houver uma transação ativa
     */
    void iniciarTransacao();

    /**
     * Localiza a conta corrente por seu número durante a transação ativa.
     * @param numeroConta número da conta
     * @return número encontrado ou {@link java.util.OptionalInt#empty()}
     * @throws RepositoryException se ocorrer falha de persistência ou de controle transacional
     * @throws IllegalStateException se não houver uma transação ativa
     */
    OptionalInt buscarContaCorrentePorNumero(int numeroConta);

    /**
     * Localiza a conta corrente de destino pela chave de transação durante a transação ativa.
     * @param chaveTransacao chave de transação; zero indica ausência quando aplicável
     * @return número encontrado ou {@link java.util.OptionalInt#empty()}
     * @throws RepositoryException se ocorrer falha de persistência ou de controle transacional
     * @throws IllegalStateException se não houver uma transação ativa
     */
    OptionalInt buscarContaCorrentePorChave(long chaveTransacao);

    /**
     * Obtém e bloqueia os saldos de origem e destino até o encerramento da transação.
     * @param numeroContaOrigem número da conta de origem
     * @param numeroContaDestino número da conta de destino
     * @return mapa de números das contas localizadas e respectivos saldos
     * @throws RepositoryException se ocorrer falha de persistência ou de controle transacional
     * @throws IllegalStateException se não houver uma transação ativa
     */
    Map<Integer, BigDecimal> bloquearSaldos(int numeroContaOrigem, int numeroContaDestino);

    /**
     * Subtrai o valor do saldo da origem, desde que a conta exista e possua saldo suficiente.
     * @param numeroConta número da conta
     * @param valor valor monetário da operação
     * @return {@code true} se exatamente uma conta foi debitada
     * @throws RepositoryException se ocorrer falha de persistência ou de controle transacional
     * @throws IllegalStateException se não houver uma transação ativa
     */
    boolean debitarSaldo(int numeroConta, BigDecimal valor);

    /**
     * Acrescenta o valor ao saldo da conta de destino na transação em andamento.
     * @param numeroConta número da conta
     * @param valor valor monetário da operação
     * @return {@code true} se exatamente uma conta foi creditada
     * @throws RepositoryException se ocorrer falha de persistência ou de controle transacional
     * @throws IllegalStateException se não houver uma transação ativa
     */
    boolean creditarSaldo(int numeroConta, BigDecimal valor);

    /**
     * Registra a transferência usando o valor monetário e a conta de destino resolvida.
     * @param transacao dados da transferência
     * @param valor valor monetário da operação
     * @param numeroContaDestino número da conta de destino
     * @return identificador gerado para a transferência
     * @throws RepositoryException se ocorrer falha de persistência ou de controle transacional
     * @throws IllegalStateException se não houver uma transação ativa
     */
    int salvarTransacao(Transacao transacao, BigDecimal valor, int numeroContaDestino);

    /**
     * Confirma as alterações da transferência na unidade de trabalho ativa.
     * @throws RepositoryException se ocorrer falha de persistência ou de controle transacional
     * @throws IllegalStateException se não houver uma transação ativa
     */
    void confirmarTransacao();

    /**
     * Desfaz as alterações da unidade de trabalho ativa, se possível.
     * @throws RepositoryException se ocorrer falha de persistência ou de controle transacional
     * @throws IllegalStateException se não houver uma transação ativa
     */
    void cancelarTransacao();

    /**
     * Libera a conexão associada à transferência; não confirma alterações pendentes.
     * @throws RepositoryException se ocorrer falha de persistência ou de controle transacional
     */
    void encerrarTransacao();
}
