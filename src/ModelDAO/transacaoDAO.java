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

/** Implementação JDBC do contrato de persistência de transferências. */
public class transacaoDAO implements TransferenciaRepository {

    @Override
    public void iniciarTransacao() {
        executar("Não foi possível iniciar a transferência.", conexao -> {
            conexao.setAutoCommit(false);
            return null;
        });
    }

    @Override
    public OptionalInt buscarContaCorrentePorNumero(int numeroConta) {
        return executar("Não foi possível consultar a conta de origem.", conexao -> {
            String sql = "SELECT IDCONTACORRENTE FROM CONTACORRENTE WHERE IDCONTACORRENTE = ?";
            try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
                stmt.setInt(1, numeroConta);
                try (ResultSet rs = stmt.executeQuery()) {
                    return rs.next() ? OptionalInt.of(rs.getInt("IDCONTACORRENTE")) : OptionalInt.empty();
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
                try (ResultSet rs = stmt.executeQuery()) {
                    return rs.next() ? OptionalInt.of(rs.getInt("IDCONTACORRENTE")) : OptionalInt.empty();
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
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        saldos.put(rs.getInt("NUMEROCONTA"), rs.getBigDecimal("SALDOATUAL"));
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
        return executar("Não foi possível creditar o saldo da conta de destino.", conexao -> {
            String sql = "UPDATE CONTA SET SALDOATUAL = SALDOATUAL + ? WHERE NUMEROCONTA = ?";
            try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
                stmt.setBigDecimal(1, valor);
                stmt.setInt(2, numeroConta);
                return stmt.executeUpdate() == 1;
            }
        });
    }

    @Override
    public void salvarTransacao(Transacao transacao, BigDecimal valor, int numeroContaDestino) {
        executar("Não foi possível registrar a transferência.", conexao -> {
            String sql = "INSERT INTO TRANSACAO (VALOR, CONTAORIGEM, CONTADestino, DATATRANSACAO) "
                    + "VALUES (?, ?, ?, ?)";

            try (PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setBigDecimal(1, valor);
                stmt.setInt(2, transacao.getContaOrigem());
                stmt.setInt(3, numeroContaDestino);
                stmt.setTimestamp(4, Timestamp.valueOf(transacao.getDataTransacao()));

                if (stmt.executeUpdate() != 1) {
                    throw new SQLException("O registro da transferência não foi criado.");
                }

                try (ResultSet chaves = stmt.getGeneratedKeys()) {
                    if (!chaves.next()) {
                        throw new SQLException("O banco não retornou o código da transferência.");
                    }
                    transacao.setIdTransacao(chaves.getInt(1));
                }
            }
            return null;
        });
    }

    @Override
    public void confirmarTransacao() {
        executar("Não foi possível confirmar a transferência.", conexao -> {
            conexao.commit();
            return null;
        });
    }

    @Override
    public void cancelarTransacao() {
        executar("Não foi possível cancelar a transferência.", conexao -> {
            conexao.rollback();
            return null;
        });
    }

    @Override
    public void restaurarAutoCommit() {
        executar("Não foi possível restaurar a configuração da conexão.", conexao -> {
            conexao.setAutoCommit(true);
            return null;
        });
    }

    private Connection obterConexao() throws SQLException {
        Connection conexao = conexaoDAO.getConexao();
        if (conexao == null) {
            throw new SQLException("Não foi possível estabelecer conexão com o banco de dados.");
        }
        return conexao;
    }

    private <T> T executar(String mensagemErro, OperacaoSQL<T> operacao) {
        try {
            return operacao.executar(obterConexao());
        } catch (SQLException e) {
            throw new RepositoryException(mensagemErro, e);
        }
    }

    @FunctionalInterface
    private interface OperacaoSQL<T> {
        T executar(Connection conexao) throws SQLException;
    }
}
