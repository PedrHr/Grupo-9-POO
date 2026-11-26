package Service;

import Model.Transacao;
import Repository.RepositoryException;
import Repository.TransferenciaRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.OptionalInt;

/** Executa as regras de negócio e coordena o caso de uso de transferência. */
public class TransferenciaService {

    private final TransferenciaRepository transferenciaRepository;

    public TransferenciaService(TransferenciaRepository transferenciaRepository) {
        this.transferenciaRepository = java.util.Objects.requireNonNull(
                transferenciaRepository, "O repositório de transferência é obrigatório.");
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
            transferenciaRepository.iniciarTransacao();
            transacaoIniciada = true;

            int numeroContaOrigem = transacao.getContaOrigem();
            OptionalInt origem = transferenciaRepository.buscarContaCorrentePorNumero(numeroContaOrigem);
            if (origem.isEmpty()) {
                transferenciaRepository.cancelarTransacao();
                transacaoFinalizada = true;
                return "A conta de origem não foi encontrada ou não é uma conta corrente.";
            }

            OptionalInt destino = transferenciaRepository.buscarContaCorrentePorChave(transacao.getContaDestino());
            if (destino.isEmpty()) {
                transferenciaRepository.cancelarTransacao();
                transacaoFinalizada = true;
                return "A chave informada não corresponde a uma conta de destino.";
            }

            int numeroContaDestino = destino.getAsInt();
            if (numeroContaOrigem == numeroContaDestino) {
                transferenciaRepository.cancelarTransacao();
                transacaoFinalizada = true;
                return "A conta de origem e a conta de destino não podem ser iguais.";
            }

            Map<Integer, BigDecimal> saldos = transferenciaRepository.bloquearSaldos(
                    numeroContaOrigem,
                    numeroContaDestino
            );
            BigDecimal saldoOrigem = saldos.get(numeroContaOrigem);
            BigDecimal saldoDestino = saldos.get(numeroContaDestino);

            if (saldoOrigem == null || saldoDestino == null) {
                transferenciaRepository.cancelarTransacao();
                transacaoFinalizada = true;
                return "Não foi possível localizar as duas contas da transferência.";
            }

            if (saldoOrigem.compareTo(valor) < 0) {
                transferenciaRepository.cancelarTransacao();
                transacaoFinalizada = true;
                return "Saldo insuficiente para realizar a transferência.";
            }

            if (!transferenciaRepository.debitarSaldo(numeroContaOrigem, valor)) {
                transferenciaRepository.cancelarTransacao();
                transacaoFinalizada = true;
                return "O saldo mudou ou é insuficiente. A transferência não foi realizada.";
            }

            if (!transferenciaRepository.creditarSaldo(numeroContaDestino, valor)) {
                transferenciaRepository.cancelarTransacao();
                transacaoFinalizada = true;
                return "Não foi possível creditar o valor na conta de destino.";
            }

            transferenciaRepository.salvarTransacao(transacao, valor, numeroContaDestino);
            transferenciaRepository.confirmarTransacao();
            transacaoFinalizada = true;

            transacao.setContaDestino(numeroContaDestino);
            return "Transação realizada com sucesso.";
        } catch (RepositoryException e) {
            if (transacaoIniciada && !transacaoFinalizada) {
                try {
                    transferenciaRepository.cancelarTransacao();
                } catch (RepositoryException erroRollback) {
                    e.addSuppressed(erroRollback);
                }
            }
            e.printStackTrace();
            return "Erro ao realizar a transferência. Nenhuma alteração foi confirmada no banco de dados.";
        } finally {
            if (transacaoIniciada) {
                try {
                    transferenciaRepository.restaurarAutoCommit();
                } catch (RepositoryException e) {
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
