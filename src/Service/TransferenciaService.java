package Service;

import Model.Transacao;
import Repository.RepositoryException;
import Repository.TransferenciaRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;

/** Coordena as regras do caso de uso de transferência entre contas correntes. */
public class TransferenciaService {

    private static final String MENSAGEM_SUCESSO = "Transação realizada com sucesso.";

    private final TransferenciaRepository transferenciaRepository;

    /**
     * Inicializa o serviço com a porta de saída que controla a transação de transferência.
     * @param transferenciaRepository porta de persistência transacional de transferências
     * @throws NullPointerException se um argumento obrigatório for nulo
     */
    public TransferenciaService(TransferenciaRepository transferenciaRepository) {
        this.transferenciaRepository = Objects.requireNonNull(
                transferenciaRepository, "O repositório de transferência é obrigatório.");
    }

    /**
     * Executa uma transferência como uma única operação transacional.
     *
     * @param transacao dados da transferência solicitada
     * @return mensagem de sucesso ou explicação de uma regra de negócio não atendida
     * @throws RepositoryException quando uma operação no banco falhar; falhas de rollback
     *                              ou liberação de conexão são preservadas como exceções suprimidas
     */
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
        boolean transferenciaConfirmada = false;
        RuntimeException falhaPrincipal = null;
        try {
            transferenciaRepository.iniciarTransacao();
            transacaoIniciada = true;
            String resultado = executarTransferencia(transacao, valor);
            transferenciaConfirmada = MENSAGEM_SUCESSO.equals(resultado);
            return resultado;
        } catch (RuntimeException erroOperacao) {
            RuntimeException erroParaPropagar = erroOperacao;
            if (transacaoIniciada) {
                try {
                    transferenciaRepository.cancelarTransacao();
                } catch (RuntimeException erroRollback) {
                    erroOperacao.addSuppressed(erroRollback);
                    if (!(erroOperacao instanceof RepositoryException erroRepositorio)
                            || !erroRepositorio.isResultadoIndeterminado()) {
                        erroParaPropagar = new RepositoryException(
                                "A transferência falhou e não foi possível confirmar seu cancelamento. Consulte o saldo e o extrato antes de tentar novamente.",
                                erroOperacao,
                                true
                        );
                    }
                }
            }
            falhaPrincipal = erroParaPropagar;
            throw erroParaPropagar;
        } finally {
            if (transacaoIniciada) {
                try {
                    transferenciaRepository.encerrarTransacao();
                } catch (RuntimeException erroEncerramento) {
                    if (falhaPrincipal != null) {
                        falhaPrincipal.addSuppressed(erroEncerramento);
                    } else if (transferenciaConfirmada) {
                        throw new RepositoryException(
                                "A transferência pode ter sido concluída, mas não foi possível liberar a conexão. Consulte o saldo e o extrato antes de tentar novamente.",
                                erroEncerramento,
                                true
                        );
                    } else {
                        throw new RepositoryException(
                                "A transferência não foi confirmada, mas houve uma falha ao liberar a conexão com o banco.",
                                erroEncerramento
                        );
                    }
                }
            }
        }
    }

    private String executarTransferencia(Transacao transacao, BigDecimal valor) {
        int numeroContaOrigem = transacao.getContaOrigem();
        OptionalInt origem = transferenciaRepository.buscarContaCorrentePorNumero(numeroContaOrigem);
        if (origem.isEmpty()) {
            return cancelarEInformar("A conta de origem não foi encontrada ou não é uma conta corrente.");
        }

        OptionalInt destino = transferenciaRepository.buscarContaCorrentePorChave(transacao.getContaDestino());
        if (destino.isEmpty()) {
            return cancelarEInformar("A chave informada não corresponde a uma conta de destino.");
        }

        int numeroContaDestino = destino.getAsInt();
        if (numeroContaOrigem == numeroContaDestino) {
            return cancelarEInformar("A conta de origem e a conta de destino não podem ser iguais.");
        }

        Map<Integer, BigDecimal> saldos = transferenciaRepository.bloquearSaldos(
                numeroContaOrigem,
                numeroContaDestino
        );
        BigDecimal saldoOrigem = saldos.get(numeroContaOrigem);
        BigDecimal saldoDestino = saldos.get(numeroContaDestino);

        if (saldoOrigem == null || saldoDestino == null) {
            return cancelarEInformar("Não foi possível localizar as duas contas da transferência.");
        }
        if (saldoOrigem.compareTo(valor) < 0) {
            return cancelarEInformar("Saldo insuficiente para realizar a transferência.");
        }
        if (!transferenciaRepository.debitarSaldo(numeroContaOrigem, valor)) {
            return cancelarEInformar("O saldo mudou ou é insuficiente. A transferência não foi realizada.");
        }
        if (!transferenciaRepository.creditarSaldo(numeroContaDestino, valor)) {
            return cancelarEInformar("Não foi possível creditar o valor na conta de destino.");
        }

        int idTransacao = transferenciaRepository.salvarTransacao(transacao, valor, numeroContaDestino);
        transferenciaRepository.confirmarTransacao();
        transacao.setIdTransacao(idTransacao);
        transacao.setContaDestino(numeroContaDestino);
        return MENSAGEM_SUCESSO;
    }

    private String cancelarEInformar(String mensagem) {
        transferenciaRepository.cancelarTransacao();
        return mensagem;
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
