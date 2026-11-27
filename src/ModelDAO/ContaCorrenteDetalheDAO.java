package ModelDAO;

import Model.Cliente;
import Model.Conta;
import Model.ContaCorrente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

/** Persistência dos atributos exclusivos de uma conta corrente. */
public class ContaCorrenteDetalheDAO implements ContaDetalheDAO {
    /** Inicializa a implementação de conta corrente detalhe dao. */
    public ContaCorrenteDetalheDAO() {
    }


    @Override
    public Conta.TipoConta tipoConta() { return Conta.TipoConta.CORRENTE; }

    @Override
    public Class<? extends Conta> classeConta() { return ContaCorrente.class; }

    @Override
    public void excluir(Connection conexao, int numeroConta) throws SQLException {
        try (PreparedStatement stmt = conexao.prepareStatement(
                "DELETE FROM CONTACORRENTE WHERE IDCONTACORRENTE = ?")) {
            stmt.setInt(1, numeroConta);
            if (stmt.executeUpdate() != 1) {
                throw new SQLException("Os detalhes da conta não foram excluídos.");
            }
        }
    }

    @Override
    public void inserir(Connection conexao, Conta conta) throws SQLException {
        ContaCorrente corrente = (ContaCorrente) conta;
        String sql = "INSERT INTO CONTACORRENTE (IDCONTACORRENTE, LIMITECREDITO, CHAVETRANSACAO) " +
                "VALUES (?, ?, ?)";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, corrente.getNumeroConta());
            stmt.setDouble(2, corrente.getLimiteCredito());
            definirChave(stmt, 3, corrente.getChaveTransacao());
            stmt.executeUpdate();
        }
    }

    @Override
    public void atualizar(Connection conexao, Conta conta) throws SQLException {
        ContaCorrente corrente = (ContaCorrente) conta;
        String sql = "UPDATE CONTACORRENTE SET LIMITECREDITO = ?, CHAVETRANSACAO = ? " +
                "WHERE IDCONTACORRENTE = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setDouble(1, corrente.getLimiteCredito());
            definirChave(stmt, 2, corrente.getChaveTransacao());
            stmt.setInt(3, corrente.getNumeroConta());

            if (stmt.executeUpdate() != 1) {
                throw new SQLException("Não foi possível atualizar os dados da conta corrente.");
            }
        }
    }

    @Override
    public Conta buscar(Connection conexao, int numeroConta, double saldoAtual, Cliente cliente)
            throws SQLException {
        String sql = "SELECT LIMITECREDITO, CHAVETRANSACAO FROM CONTACORRENTE WHERE IDCONTACORRENTE = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, numeroConta);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Os detalhes da conta não foram encontrados.");
                }

                ContaCorrente conta = new ContaCorrente(saldoAtual, cliente);
                conta.setNumeroConta(numeroConta);
                conta.setLimiteCredito(rs.getDouble("LIMITECREDITO"));
                conta.setChaveTransacao(rs.getLong("CHAVETRANSACAO"));
                return conta;
            }
        }
    }

    private void definirChave(PreparedStatement stmt, int indice, long chave) throws SQLException {
        if (chave > 0) {
            stmt.setLong(indice, chave);
        } else {
            stmt.setNull(indice, Types.BIGINT);
        }
    }
}
