package ModelDAO;

import Model.Transacao;
import Repository.RepositoryException;
import Repository.TransferenciaRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalInt;

/** Implementa as operações JDBC necessárias para uma transferência atômica. */
public class TransacaoDAO implements TransferenciaRepository {
    /** Inicializa a implementação de transacao dao. */
    public TransacaoDAO() {
    }


    /* Cada thread mantém sua própria conexão durante o ciclo de uma transferência. */
    private final ThreadLocal<Connection> conexaoTransacao = new ThreadLocal<>();

    @Override
    public void iniciarTransacao() {
        if (conexaoTransacao.get() != null) {
            throw new IllegalStateException("Já existe uma transferência em andamento nesta thread.");
        }

        Connection conexao = ConexaoDAO.abrirConexao();
        try {
            conexao.setAutoCommit(false);
            conexaoTransacao.set(conexao);
        } catch (SQLException e) {
            try {
                conexao.close();
            } catch (SQLException erroFechamento) {
                e.addSuppressed(erroFechamento);
            }
            throw new RepositoryException("Não foi possível iniciar a transferência.", e);
        }
    }

    @Override
    public OptionalInt buscarContaCorrentePorNumero(int numeroConta) {
        return executar("Não foi possível consultar a conta de origem.", conexao -> {
            String sql = "SELECT IDCONTACORRENTE FROM CONTACORRENTE WHERE IDCONTACORRENTE = ?";
            try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
                stmt.setInt(1, numeroConta);
                try (ResultSet resultado = stmt.executeQuery()) {
                    return resultado.next()
                            ? OptionalInt.of(resultado.getInt("IDCONTACORRENTE"))
                            : OptionalInt.empty();
                }
            }
        });
    }

    @Override
    public OptionalInt buscarContaCorrentePorChave(long chaveTransacao) {
        return executar("Não foi possível localizar a conta de destino.", conexao -> {
            String sql = "SELECT IDCONTACORRENTE FROM CONTACORRENTE WHERE CHAVETRANSACAO = ?";
            try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
                stmt.setLong(1, chaveTransacao);
                try (ResultSet resultado = stmt.executeQuery()) {
                    return resultado.next()
                            ? OptionalInt.of(resultado.getInt("IDCONTACORRENTE"))
                            : OptionalInt.empty();
                }
            }
        });
    }

    @Override
    public Map<Integer, BigDecimal> bloquearSaldos(int numeroContaOrigem, int numeroContaDestino) {
        return executar("Não foi possível consultar os saldos das contas.", conexao -> {
            String sql = "SELECT NUMEROCONTA, SALDOATUAL FROM CONTA "
                    + "WHERE NUMEROCONTA IN (?, ?) ORDER BY NUMEROCONTA FOR UPDATE";
            Map<Integer, BigDecimal> saldos = new HashMap<>();

            try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
                stmt.setInt(1, numeroContaOrigem);
                stmt.setInt(2, numeroContaDestino);
                try (ResultSet resultado = stmt.executeQuery()) {
                    while (resultado.next()) {
                        saldos.put(
                                resultado.getInt("NUMEROCONTA"),
                                resultado.getBigDecimal("SALDOATUAL")
                        );
                    }
                }
            }
            return saldos;
        });
    }

    @Override
    public boolean debitarSaldo(int numeroConta, BigDecimal valor) {
        return executar("Não foi possível debitar o saldo da conta de origem.", conexao -> {
            String sql = "UPDATE CONTA SET SALDOATUAL = SALDOATUAL - ? "
                    + "WHERE NUMEROCONTA = ? AND SALDOATUAL >= ?";
            try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
                stmt.setBigDecimal(1, valor);
                stmt.setInt(2, numeroConta);
                stmt.setBigDecimal(3, valor);
                return stmt.executeUpdate() == 1;
            }
        });
    }

    @Override
    public boolean creditarSaldo(int numeroConta, BigDecimal valor) {
        return executar("Não foi possível creditar o saldo na conta de destino.", conexao -> {
            String sql = "UPDATE CONTA SET SALDOATUAL = SALDOATUAL + ? WHERE NUMEROCONTA = ?";
            try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
                stmt.setBigDecimal(1, valor);
                stmt.setInt(2, numeroConta);
                return stmt.executeUpdate() == 1;
            }
        });
    }

    @Override
    public int salvarTransacao(Transacao transacao, BigDecimal valor, int numeroContaDestino) {
        return executar("Não foi possível registrar a transferência.", conexao -> {
            String sql = "INSERT INTO TRANSACAO (VALOR, CONTAORIGEM, CONTADestino, DATATRANSACAO) "
                    + "VALUES (?, ?, ?, ?)";

            try (PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setBigDecimal(1, valor);
                stmt.setInt(2, transacao.getContaOrigem());
                stmt.setInt(3, numeroContaDestino);
                stmt.setTimestamp(4, Timestamp.valueOf(transacao.getDataTransacao()));

                if (stmt.executeUpdate() != 1) {
                    throw new SQLException("O INSERT não registrou exatamente uma transferência.");
                }

                try (ResultSet chavesGeradas = stmt.getGeneratedKeys()) {
                    if (!chavesGeradas.next()) {
                        throw new SQLException("O banco não retornou o código da transferência.");
                    }
                    int idTransacao = chavesGeradas.getInt(1);
                    if (idTransacao <= 0) {
                        throw new SQLException("O banco retornou um identificador de transferência inválido.");
                    }
                    return idTransacao;
                }
            }
        });
    }

    @Override
    public void confirmarTransacao() {
        Connection conexao = obterConexaoDaTransacao();
        try {
            conexao.commit();
        } catch (SQLException e) {
            throw new RepositoryException(
                    "Não foi possível confirmar o resultado da transferência. Consulte o saldo e o extrato antes de tentar novamente.",
                    e,
                    true
            );
        }
    }

    @Override
    public void cancelarTransacao() {
        Connection conexao = obterConexaoDaTransacao();
        try {
            conexao.rollback();
        } catch (SQLException e) {
            throw new RepositoryException(
                    "Não foi possível confirmar o cancelamento da transferência. Consulte o saldo e o extrato antes de tentar novamente.",
                    e,
                    true
            );
        }
    }

    @Override
    public void encerrarTransacao() {
        Connection conexao = conexaoTransacao.get();
        conexaoTransacao.remove();

        if (conexao == null) {
            return;
        }

        try {
            // A conexão será descartada; não se deve reativar autoCommit, pois isso poderia confirmar uma transação pendente.
            conexao.close();
        } catch (SQLException e) {
            throw new RepositoryException(
                    "Não foi possível confirmar a liberação da conexão. Consulte o saldo e o extrato antes de tentar novamente.",
                    e,
                    true
            );
        }
    }

    private <T> T executar(String mensagemErro, OperacaoSQL<T> operacao) {
        Connection conexao = obterConexaoDaTransacao();
        try {
            return operacao.executar(conexao);
        } catch (SQLException e) {
            throw new RepositoryException(mensagemErro, e);
        }
    }

    private Connection obterConexaoDaTransacao() {
        Connection conexao = conexaoTransacao.get();
        if (conexao == null) {
            throw new IllegalStateException("A operação exige uma transferência previamente iniciada.");
        }
        return conexao;
    }

    @FunctionalInterface
    private interface OperacaoSQL<T> {
        T executar(Connection conexao) throws SQLException;
    }
}
