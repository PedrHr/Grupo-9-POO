package Model;

import java.math.BigDecimal;
import java.util.Objects;

/** Reúne as regras de negócio que impedem a exclusão de contas bancárias. */
public final class PoliticaExclusaoConta {
    private PoliticaExclusaoConta() {}

    /**
     * Avalia os dados bloqueados da conta antes da exclusão.
     * @param saldo saldo atual da conta
     * @param possuiTransacoes indica existência de transferências
     * @return impedimento ou EXCLUIDO quando a exclusão for permitida (ainda não executada)
     * @throws NullPointerException se o saldo for nulo
     */
    public static ResultadoExclusaoCliente avaliar(BigDecimal saldo, boolean possuiTransacoes) {
        if (Objects.requireNonNull(saldo).signum() != 0) return ResultadoExclusaoCliente.POSSUI_SALDO;
        if (possuiTransacoes) return ResultadoExclusaoCliente.POSSUI_TRANSACOES;
        return ResultadoExclusaoCliente.EXCLUIDO;
    }
}
