
package Model;

/**
 * Representa os possíveis resultados da tentativa
 * de exclusão administrativa de um cliente.
 */
public enum ResultadoExclusaoCliente {

    EXCLUIDO,

    NAO_ENCONTRADO,

    POSSUI_SALDO,

    POSSUI_TRANSACOES
}
