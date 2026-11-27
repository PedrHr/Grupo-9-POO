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
    /** Inicializa a implementação de cliente dao. */
    public ClienteDAO() {
    }


    private static final String SQL_INSERIR =
            "INSERT INTO CLIENTE (NOME, CPF, ENDERECO, EMAIL, SENHA) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_BUSCAR =
            "SELECT IDCLIENTE, NOME, CPF, ENDERECO, EMAIL, SENHA FROM CLIENTE "
                    + "WHERE EMAIL = ? AND SENHA = ?";


    @Override
    public void inserirCliente(Cliente cliente) {

        Objects.requireNonNull(
                cliente,
                "O cliente não pode ser nulo.");

        boolean cadastroIniciado = false;

        try (Connection conexao =
                     ConexaoDAO.abrirConexao()) {

            cadastroIniciado = true;

            int idGerado = inserirComConexao(
                    conexao, cliente);

            cliente.setIdCliente(idGerado);

        } catch (SQLException e) {

            if ("23000".equals(e.getSQLState())) {
                throw new RepositoryException(
                        "Não foi possível cadastrar o cliente. "
                                + "Verifique se o CPF ou e-mail "
                                + "já está cadastrado.",
                        e
                );
            }

            String mensagem = cadastroIniciado
                    ? "Não foi possível confirmar o cadastro. "
                      + "Consulte os dados antes de tentar novamente."
                    : "Não foi possível cadastrar o cliente.";

            throw new RepositoryException(
                    mensagem,
                    e,
                    cadastroIniciado
            );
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


    /**
     * Insere um cliente utilizando uma conexão existente.
     * O gerenciamento da transação é responsabilidade
     * do método que realiza a chamada.
     *
     * @param conexao conexão JDBC existente
     * @param cliente cliente que será cadastrado
     * @return identificador gerado pelo banco
     * @throws SQLException caso a inserção falhe
     */
    static int inserirComConexao(
            Connection conexao,
            Cliente cliente
    ) throws SQLException {

        try (PreparedStatement stmt =
                     conexao.prepareStatement(
                             SQL_INSERIR,
                             Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, cliente.getNome());
            stmt.setString(2, cliente.getCpf());
            stmt.setString(3, cliente.getEndereco());
            stmt.setString(4, cliente.getEmail());
            stmt.setString(5, cliente.getSenha());

            if (stmt.executeUpdate() != 1) {
                throw new SQLException(
                        "O INSERT não cadastrou exatamente um cliente.");
            }

            try (ResultSet chavesGeradas =
                         stmt.getGeneratedKeys()) {

                if (!chavesGeradas.next()) {
                    throw new SQLException(
                            "O banco não retornou o identificador "
                                    + "do cliente cadastrado.");
                }

                int idGerado = chavesGeradas.getInt(1);

                if (idGerado <= 0) {
                    throw new SQLException(
                            "Identificador de cliente inválido.");
                }

                return idGerado;
            }
        }
    }

}
