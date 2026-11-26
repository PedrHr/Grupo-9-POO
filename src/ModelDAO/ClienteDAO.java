package ModelDAO;

import Model.Cliente;
import Repository.ClienteRepository;
import Repository.RepositoryException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Objects;

/** Implementa o acesso JDBC aos dados dos clientes. */
public class ClienteDAO implements ClienteRepository {

    private static final String SQL_INSERIR =
            "INSERT INTO CLIENTE (NOME, CPF, ENDERECO, EMAIL, SENHA) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_BUSCAR =
            "SELECT IDCLIENTE, NOME, CPF, ENDERECO, EMAIL, SENHA FROM CLIENTE "
                    + "WHERE EMAIL = ? AND SENHA = ?";

    @Override
    public void inserirCliente(Cliente cliente) {
        Objects.requireNonNull(cliente, "O cliente não pode ser nulo.");

        boolean cadastroExecutado = false;
        try (Connection conexao = ConexaoDAO.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_INSERIR, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, cliente.getNome());
            stmt.setString(2, cliente.getCpf());
            stmt.setString(3, cliente.getEndereco());
            stmt.setString(4, cliente.getEmail());
            stmt.setString(5, cliente.getSenha());

            if (stmt.executeUpdate() != 1) {
                throw new SQLException("O INSERT não cadastrou exatamente um cliente.");
            }
            cadastroExecutado = true;

            try (ResultSet chavesGeradas = stmt.getGeneratedKeys()) {
                if (!chavesGeradas.next()) {
                    throw new SQLException("O banco não retornou o identificador do cliente cadastrado.");
                }

                int idGerado = chavesGeradas.getInt(1);
                if (idGerado <= 0) {
                    throw new SQLException("O banco retornou um identificador de cliente inválido.");
                }
                cliente.setIdCliente(idGerado);
            }
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                throw new RepositoryException(
                        "Não foi possível cadastrar o cliente porque o CPF ou e-mail já está cadastrado, ou algum dado viola uma restrição do banco.",
                        e
                );
            }

            String mensagem = cadastroExecutado
                    ? "O cadastro pode ter sido concluído, mas não foi possível confirmar todos os dados. Consulte o cadastro pelo CPF ou e-mail antes de tentar novamente."
                    : "Não foi possível cadastrar o cliente. Verifique a conexão e os dados informados.";
            throw new RepositoryException(mensagem, e, cadastroExecutado);
        }
    }

    @Override
    public Cliente buscarCliente(String email, String senha) {
        Objects.requireNonNull(email, "O e-mail não pode ser nulo.");
        Objects.requireNonNull(senha, "A senha não pode ser nula.");

        try (Connection conexao = ConexaoDAO.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_BUSCAR)) {

            stmt.setString(1, email);
            stmt.setString(2, senha);

            try (ResultSet resultado = stmt.executeQuery()) {
                if (!resultado.next()) {
                    return null;
                }

                Cliente cliente = new Cliente(
                        resultado.getString("NOME"),
                        resultado.getString("CPF"),
                        resultado.getString("ENDERECO"),
                        resultado.getString("EMAIL"),
                        resultado.getString("SENHA")
                );
                cliente.setIdCliente(resultado.getInt("IDCLIENTE"));
                return cliente;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Não foi possível consultar o cadastro. Tente novamente.", e);
        }
    }
}
