package ModelDAO;

import Model.Cliente;
import Model.Conta;
import Model.contaCorrente;
import Repository.ContaCorrenteRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;

/** Realiza operações de persistência dos dados comuns das contas bancárias. */
public class contaDAO implements ContaCorrenteRepository {

    private final List<ContaDetalheDAO> persistenciasDetalhe;

    public contaDAO(List<ContaDetalheDAO> persistenciasDetalhe) {
        this.persistenciasDetalhe = List.copyOf(persistenciasDetalhe);
    }

    @Override
    public String inserirConta(Conta conta) {
        if (conta == null) {
            return "Não foi possível inserir uma conta inexistente.";
        }

        ContaDetalheDAO persistencia = localizarPersistencia(conta);
        Connection conexao = conexaoDAO.getConexao();
        if (conexao == null) {
            return "Não foi possível conectar ao banco de dados.";
        }

        boolean autoCommitOriginal = true;
        try {
            autoCommitOriginal = conexao.getAutoCommit();
            conexao.setAutoCommit(false);

            String sql = "INSERT INTO CONTA (SALDOATUAL, TIPO, IDCLIENTE_CLIENTE) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setDouble(1, conta.getSaldoAtual());
                stmt.setString(2, conta.getTipoConta().name());
                stmt.setInt(3, conta.getIdCliente());
                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (!rs.next()) {
                        throw new SQLException("O banco não retornou o número da conta criada.");
                    }
                    conta.setNumeroConta(rs.getInt(1));
                }
            }

            persistencia.inserir(conexao, conta);
            conexao.commit();
            return "Conta inserida com sucesso.";
        } catch (SQLException e) {
            realizarRollback(conexao, e);
            e.printStackTrace();
            return "Erro ao inserir conta.";
        } finally {
            restaurarAutoCommit(conexao, autoCommitOriginal);
        }
    }

    @Override
    public String inserirDeposito(Conta conta) {
        return atualizarConta(conta, "Depósito inserido com sucesso.", "Erro ao depositar valor na conta.");
    }

    @Override
    public String sacarValor(Conta conta) {
        return atualizarConta(conta, "Valor retirado da sua conta com sucesso!", "Erro ao retirar o valor da conta.");
    }

    private String atualizarConta(Conta conta, String mensagemSucesso, String mensagemErro) {
        if (conta == null) {
            return "Não foi possível atualizar uma conta inexistente.";
        }

        ContaDetalheDAO persistencia = localizarPersistencia(conta);
        Connection conexao = conexaoDAO.getConexao();
        if (conexao == null) {
            return "Não foi possível conectar ao banco de dados.";
        }

        boolean autoCommitOriginal = true;
        try {
            autoCommitOriginal = conexao.getAutoCommit();
            conexao.setAutoCommit(false);

            String sql = "UPDATE CONTA SET SALDOATUAL = ? WHERE NUMEROCONTA = ?";
            try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
                stmt.setDouble(1, conta.getSaldoAtual());
                stmt.setInt(2, conta.getNumeroConta());

                if (stmt.executeUpdate() != 1) {
                    throw new SQLException("A conta não foi encontrada para atualização.");
                }
            }

            persistencia.atualizar(conexao, conta);
            conexao.commit();
            return mensagemSucesso;
        } catch (SQLException e) {
            realizarRollback(conexao, e);
            e.printStackTrace();
            return mensagemErro;
        } finally {
            restaurarAutoCommit(conexao, autoCommitOriginal);
        }
    }

    @Override
    public String adicionarChaveTransacao(contaCorrente conta) {
        if (conta == null) {
            return "Não foi possível definir a chave de uma conta inexistente.";
        }

        String sql = "UPDATE CONTACORRENTE SET CHAVETRANSACAO = ? WHERE IDCONTACORRENTE = ?";
        Connection conexao = conexaoDAO.getConexao();
        if (conexao == null) {
            return "Não foi possível conectar ao banco de dados.";
        }

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setLong(1, conta.getChaveTransacao());
            stmt.setInt(2, conta.getNumeroConta());

            if (stmt.executeUpdate() != 1) {
                return "Não foi possível localizar a conta corrente.";
            }
            return "Você definiu sua nova chave de transação com sucesso!";
        } catch (SQLException e) {
            e.printStackTrace();
            return "Erro ao definir nova chave de transação.";
        }
    }

    @Override
    public Conta buscarConta(Cliente cliente) {
        if (cliente == null || cliente.getIdCliente() <= 0) {
            return null;
        }

        Connection conexao = conexaoDAO.getConexao();
        if (conexao == null) {
            return null;
        }

        String sqlConta = "SELECT NUMEROCONTA, SALDOATUAL, TIPO FROM CONTA WHERE IDCLIENTE_CLIENTE = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sqlConta)) {
            stmt.setInt(1, cliente.getIdCliente());

            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                int numeroConta = rs.getInt("NUMEROCONTA");
                double saldoAtual = rs.getDouble("SALDOATUAL");
                Conta.TipoConta tipoConta = Conta.TipoConta.valueOf(rs.getString("TIPO"));

                for (ContaDetalheDAO persistencia : persistenciasDetalhe) {
                    if (persistencia.atendeTipoConta(tipoConta)) {
                        return persistencia.buscar(conexao, numeroConta, saldoAtual, cliente);
                    }
                }
            }
        } catch (SQLException | IllegalArgumentException e) {
            e.printStackTrace();
        }

        return null;
    }

    private ContaDetalheDAO localizarPersistencia(Conta conta) {
        Objects.requireNonNull(conta, "A conta não pode ser nula.");

        return persistenciasDetalhe.stream()
                .filter(persistencia -> persistencia.atende(conta))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Não existe uma estratégia de persistência para " + conta.getClass().getSimpleName()
                ));
    }

    private void realizarRollback(Connection conexao, SQLException excecaoOriginal) {
        try {
            conexao.rollback();
        } catch (SQLException erroRollback) {
            excecaoOriginal.addSuppressed(erroRollback);
        }
    }

    private void restaurarAutoCommit(Connection conexao, boolean autoCommitOriginal) {
        try {
            if (conexao != null && conexao.getAutoCommit() != autoCommitOriginal) {
                conexao.setAutoCommit(autoCommitOriginal);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
