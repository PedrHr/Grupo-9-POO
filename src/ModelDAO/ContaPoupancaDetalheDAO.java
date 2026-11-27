package ModelDAO;

import Model.Cliente;
import Model.Conta;
import Model.ContaPoupanca;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Persistência dos atributos exclusivos de uma conta poupança. */
public class ContaPoupancaDetalheDAO implements ContaDetalheDAO {
    /** Inicializa a implementação de conta poupanca detalhe dao. */
    public ContaPoupancaDetalheDAO() {
    }


    @Override
    public boolean atende(Conta conta) {
        return conta instanceof ContaPoupanca;
    }

    @Override
    public boolean atendeTipoConta(Conta.TipoConta tipoConta) {
        return tipoConta == Conta.TipoConta.POUPANCA;
    }

    @Override
    public void inserir(Connection conexao, Conta conta) throws SQLException {
        ContaPoupanca poupanca = (ContaPoupanca) conta;
        String sql = "INSERT INTO CONTAPOUPANCA (IDCONTAPOUPANCA, TAXARENDIMENTO) VALUES (?, ?)";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, poupanca.getNumeroConta());
            stmt.setDouble(2, poupanca.getTaxaRendimento());
            stmt.executeUpdate();
        }
    }

    @Override
    public void atualizar(Connection conexao, Conta conta) throws SQLException {
        ContaPoupanca poupanca = (ContaPoupanca) conta;
        String sql = "UPDATE CONTAPOUPANCA SET TAXARENDIMENTO = ? WHERE IDCONTAPOUPANCA = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setDouble(1, poupanca.getTaxaRendimento());
            stmt.setInt(2, poupanca.getNumeroConta());

            if (stmt.executeUpdate() != 1) {
                throw new SQLException("Não foi possível atualizar os dados da conta poupança.");
            }
        }
    }

    @Override
    public Conta buscar(Connection conexao, int numeroConta, double saldoAtual, Cliente cliente)
            throws SQLException {
        String sql = "SELECT TAXARENDIMENTO FROM CONTAPOUPANCA WHERE IDCONTAPOUPANCA = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, numeroConta);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Os detalhes da conta não foram encontrados.");
                }

                ContaPoupanca conta = new ContaPoupanca(saldoAtual, cliente);
                conta.setNumeroConta(numeroConta);
                conta.setTaxaRendimento(rs.getDouble("TAXARENDIMENTO"));
                return conta;
            }
        }
    }
}
