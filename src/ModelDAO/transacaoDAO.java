package ModelDAO;

import Model.Transacao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

/** Realiza consultas e gravações relacionadas às transferências bancárias. */
public class transacaoDAO {

    public void iniciarTransacao() throws SQLException {
        obterConexao().setAutoCommit(false);
    }

    public OptionalInt buscarContaCorrentePorNumero(int numeroConta) throws SQLException {
        String sql = "SELECT IDCONTACORRENTE FROM CONTACORRENTE WHERE IDCONTACORRENTE = ?";

        try (PreparedStatement stmt = obterConexao().prepareStatement(sql)) {

            stmt.setInt(1, numeroConta);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return OptionalInt.of(rs.getInt("IDCONTACORRENTE"));
                }
            }
        }
        return OptionalInt.empty();
    }

    public OptionalInt buscarContaCorrentePorChave(long chaveTransacao) throws SQLException {
        String sql = "SELECT IDCONTACORRENTE FROM CONTACORRENTE WHERE CHAVETRANSACAO = ?";
        try (PreparedStatement stmt = obterConexao().prepareStatement(sql)) {
            stmt.setLong(1, chaveTransacao);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return OptionalInt.of(rs.getInt("IDCONTACORRENTE"));
                }
            }
        }
        return OptionalInt.empty();
    }

    public Map<Integer, BigDecimal> bloquearSaldos(int numeroContaOrigem, int numeroContaDestino)
            throws SQLException {
        String sql = "SELECT NUMEROCONTA, SALDOATUAL FROM CONTA " +
                "WHERE NUMEROCONTA IN (?, ?) ORDER BY NUMEROCONTA FOR UPDATE";
        Map<Integer, BigDecimal> saldos = new HashMap<>();

        try (PreparedStatement stmt = obterConexao().prepareStatement(sql)) {
            stmt.setInt(1, numeroContaOrigem);
            stmt.setInt(2, numeroContaDestino);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    saldos.put(rs.getInt("NUMEROCONTA"), rs.getBigDecimal("SALDOATUAL"));
                }
            }
        }
        return saldos;
    }

    public boolean debitarSaldo(int numeroConta, BigDecimal valor) throws SQLException {
        String sql = "UPDATE CONTA SET SALDOATUAL = SALDOATUAL - ? " +
                "WHERE NUMEROCONTA = ? AND SALDOATUAL >= ?";

        try (PreparedStatement stmt = obterConexao().prepareStatement(sql)) {
            stmt.setBigDecimal(1, valor);
            stmt.setInt(2, numeroConta);
            stmt.setBigDecimal(3, valor);
            return stmt.executeUpdate() == 1;
        }
    }

    public boolean creditarSaldo(int numeroConta, BigDecimal valor) throws SQLException {
        String sql = "UPDATE CONTA SET SALDOATUAL = SALDOATUAL + ? WHERE NUMEROCONTA = ?";

        try (PreparedStatement stmt = obterConexao().prepareStatement(sql)) {
            stmt.setBigDecimal(1, valor);
            stmt.setInt(2, numeroConta);
            return stmt.executeUpdate() == 1;
        }
    }

    public void salvarTransacao(Transacao transacao, BigDecimal valor, int numeroContaDestino)
            throws SQLException {
        String sql = "INSERT INTO TRANSACAO (VALOR, CONTAORIGEM, CONTADestino, DATATRANSACAO) " +
                "VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = obterConexao().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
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
    }

    public void confirmarTransacao() throws SQLException {
        obterConexao().commit();
    }

    public void cancelarTransacao() throws SQLException {
        obterConexao().rollback();
    }

    public void restaurarAutoCommit() throws SQLException {
        obterConexao().setAutoCommit(true);
    }

    public List<Transacao> buscarExtrato(int numeroConta) {
        List<Transacao> transacoes = new ArrayList<>();
        String sql = "SELECT VALOR, CONTAORIGEM, CONTADestino, DATATRANSACAO " +
                "FROM TRANSACAO WHERE CONTAORIGEM = ? OR CONTADestino = ? " +
                "ORDER BY DATATRANSACAO DESC";

        try (PreparedStatement stmt = obterConexao().prepareStatement(sql)) {
            stmt.setInt(1, numeroConta);
            stmt.setInt(2, numeroConta);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Timestamp timestamp = rs.getTimestamp("DATATRANSACAO");
                    if (timestamp == null) {
                        continue;
                    }

                    Transacao transacao = new Transacao(
                            rs.getDouble("VALOR"),
                            rs.getInt("CONTAORIGEM"),
                            rs.getInt("CONTADestino"),
                            timestamp.toLocalDateTime()
                    );
                    transacoes.add(transacao);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transacoes;
    }

    private Connection obterConexao() throws SQLException {
        Connection conexao = conexaoDAO.getConexao();
        if (conexao == null) {
            throw new SQLException("Não foi possível estabelecer conexão com o banco de dados.");
        }
        return conexao;
    }
}
