package Service;

import Model.Transacao;
import ModelDAO.transacaoDAO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.Map;
import java.util.OptionalInt;

/** Executa as regras de negócio e coordena o caso de uso de transferência. */
public class TransferenciaService {

    private final transacaoDAO transacaoDAO;

    public TransferenciaService(transacaoDAO transacaoDAO) {
        this.transacaoDAO = transacaoDAO;
    }

    public String realizarTransferencia(Transacao transacao) {
        String erroValidacao = validarDados(transacao);
        if (erroValidacao != null) {
            return erroValidacao;
        }

        final BigDecimal valor;
        try {
            valor = BigDecimal.valueOf(transacao.getValor())
                    .setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            return "Informe um valor com, no máximo, duas casas decimais.";
        }

        boolean transacaoIniciada = false;
        boolean transacaoFinalizada = false;

        try {
            transacaoDAO.iniciarTransacao();
            transacaoIniciada = true;

            int numeroContaOrigem = transacao.getContaOrigem();
            OptionalInt origem = transacaoDAO.buscarContaCorrentePorNumero(numeroContaOrigem);
            if (origem.isEmpty()) {
                transacaoDAO.cancelarTransacao();
                transacaoFinalizada = true;
                return "A conta de origem não foi encontrada ou não é uma conta corrente.";
            }

            OptionalInt destino = transacaoDAO.buscarContaCorrentePorChave(transacao.getContaDestino());
            if (destino.isEmpty()) {
                transacaoDAO.cancelarTransacao();
                transacaoFinalizada = true;
                return "A chave informada não corresponde a uma conta de destino.";
            }

            int numeroContaDestino = destino.getAsInt();
            if (numeroContaOrigem == numeroContaDestino) {
                transacaoDAO.cancelarTransacao();
                transacaoFinalizada = true;
                return "A conta de origem e a conta de destino não podem ser iguais.";
            }

            Map<Integer, BigDecimal> saldos = transacaoDAO.bloquearSaldos(
                    numeroContaOrigem,
                    numeroContaDestino
            );
            BigDecimal saldoOrigem = saldos.get(numeroContaOrigem);
            BigDecimal saldoDestino = saldos.get(numeroContaDestino);

            if (saldoOrigem == null || saldoDestino == null) {
                transacaoDAO.cancelarTransacao();
                transacaoFinalizada = true;
                return "Não foi possível localizar as duas contas da transferência.";
            }

            if (saldoOrigem.compareTo(valor) < 0) {
                transacaoDAO.cancelarTransacao();
                transacaoFinalizada = true;
                return "Saldo insuficiente para realizar a transferência.";
            }

            if (!transacaoDAO.debitarSaldo(numeroContaOrigem, valor)) {
                transacaoDAO.cancelarTransacao();
                transacaoFinalizada = true;
                return "O saldo mudou ou é insuficiente. A transferência não foi realizada.";
            }

            if (!transacaoDAO.creditarSaldo(numeroContaDestino, valor)) {
                transacaoDAO.cancelarTransacao();
                transacaoFinalizada = true;
                return "Não foi possível creditar o valor na conta de destino.";
            }

            transacaoDAO.salvarTransacao(transacao, valor, numeroContaDestino);
            transacaoDAO.confirmarTransacao();
            transacaoFinalizada = true;

            transacao.setContaDestino(numeroContaDestino);
            return "Transação realizada com sucesso.";
        } catch (SQLException e) {
            if (transacaoIniciada && !transacaoFinalizada) {
                try {
                    transacaoDAO.cancelarTransacao();
                } catch (SQLException erroRollback) {
                    e.addSuppressed(erroRollback);
                }
            }
            e.printStackTrace();
            return "Erro ao realizar a transferência. Nenhuma alteração foi confirmada no banco de dados.";
        } finally {
            if (transacaoIniciada) {
                try {
                    transacaoDAO.restaurarAutoCommit();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private String validarDados(Transacao transacao) {
        if (transacao == null) {
            return "Não foi possível realizar a transação: dados ausentes.";
        }
        if (!Double.isFinite(transacao.getValor()) || transacao.getValor() <= 0) {
            return "O valor da transferência deve ser maior que zero.";
        }
        if (transacao.getContaOrigem() <= 0) {
            return "A conta de origem é inválida.";
        }
        if (transacao.getContaDestino() <= 0) {
            return "Informe uma chave de transferência válida para o destino.";
        }
        if (transacao.getDataTransacao() == null) {
            return "A data da transferência é obrigatória.";
        }
        return null;
    }
}
