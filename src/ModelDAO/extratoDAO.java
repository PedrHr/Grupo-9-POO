package ModelDAO;

import Model.Transacao;
import Repository.ExtratoRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** Executa consultas do histórico de transações de uma conta. */
public class extratoDAO implements ExtratoRepository {

    @Override
    public List<Transacao> buscarExtrato(int numeroConta) {
        List<Transacao> transacoes = new ArrayList<>();
        String sql = "SELECT VALOR, CONTAORIGEM, CONTADestino, DATATRANSACAO " +
                "FROM TRANSACAO WHERE CONTAORIGEM = ? OR CONTADestino = ? " +
                "ORDER BY DATATRANSACAO DESC";

        Connection conexao = conexaoDAO.getConexao();
        if (conexao == null) {
            return transacoes;
        }

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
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
}
