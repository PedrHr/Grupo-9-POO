
package Model;

/**
 * Representa os possíveis resultados da tentativa
 * de exclusão administrativa de um cliente.
 */
public enum ResultadoExclusaoCliente {

    /** Cliente e vínculos permitidos excluídos com sucesso. */
    EXCLUIDO,

    /** Cliente não localizado. */
    NAO_ENCONTRADO,

    /** Exclusão impedida por saldo diferente de zero. */
    POSSUI_SALDO,

    /** Exclusão impedida pela existência de transferências registradas. */
    POSSUI_TRANSACOES
}
