package ModelDAO;

import Model.Transacao;
import Repository.ExtratoRepository;
import Repository.RepositoryException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** Executa consultas JDBC do histórico de transações de uma conta. */
public class ExtratoDAO implements ExtratoRepository {
    /** Inicializa a implementação de extrato dao. */
    public ExtratoDAO() {
    }


    private static final String SQL_BUSCAR_EXTRATO =
            "SELECT VALOR, CONTAORIGEM, CONTADestino, DATATRANSACAO "
                    + "FROM TRANSACAO WHERE CONTAORIGEM = ? OR CONTADestino = ? "
                    + "ORDER BY DATATRANSACAO DESC";

    @Override
    public List<Transacao> buscarExtrato(int numeroConta) {
        if (numeroConta <= 0) {
            throw new IllegalArgumentException("O número da conta deve ser positivo.");
        }

        List<Transacao> transacoes = new ArrayList<>();
        try (Connection conexao = ConexaoDAO.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_BUSCAR_EXTRATO)) {
            stmt.setInt(1, numeroConta);
            stmt.setInt(2, numeroConta);

            try (ResultSet resultado = stmt.executeQuery()) {
                while (resultado.next()) {
                    Timestamp dataTransacao = resultado.getTimestamp("DATATRANSACAO");
                    if (dataTransacao == null) {
                        throw new SQLException("Foi encontrada uma transação sem data.");
                    }

                    transacoes.add(new Transacao(
                            resultado.getDouble("VALOR"),
                            resultado.getInt("CONTAORIGEM"),
                            resultado.getInt("CONTADestino"),
                            dataTransacao.toLocalDateTime()
                    ));
                }
            }
            return transacoes;
        } catch (SQLException e) {
            throw new RepositoryException("Não foi possível carregar o extrato desta conta.", e);
        }
    }
}
