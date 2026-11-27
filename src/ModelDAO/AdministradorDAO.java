
package ModelDAO;

import Model.Administrador;
import Repository.AdministradorRepository;
import Repository.CredenciaisAdministrador;
import Repository.RepositoryException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;

/**
 * Implementa o acesso JDBC aos dados
 * dos administradores do sistema.
 */
public final class AdministradorDAO
        implements AdministradorRepository {
    /** Inicializa a implementação de administrador dao. */
    public AdministradorDAO() {
    }


    private static final String SQL_BUSCAR =
            "SELECT idAdministrador, nome, email, senhaHash "
                    + "FROM Administrador WHERE email = ?";

    private static final String SQL_INSERIR =
            "INSERT INTO Administrador "
                    + "(nome, email, senhaHash) VALUES (?, ?, ?)";

    /**
     * Busca as credenciais de um administrador pelo e-mail.
     *
     * @param email e-mail utilizado na autenticação
     * @return credenciais encontradas ou null
     * @throws RepositoryException caso a consulta falhe
     */
    @Override
    public CredenciaisAdministrador buscarPorEmail(
            String email
    ) {
        Objects.requireNonNull(
                email,
                "O e-mail não pode ser nulo.");

        try (Connection conexao =
                     ConexaoDAO.abrirConexao();

             PreparedStatement stmt =
                     conexao.prepareStatement(SQL_BUSCAR)) {

            stmt.setString(1, email);

            try (ResultSet resultado =
                         stmt.executeQuery()) {

                if (!resultado.next()) {
                    return null;
                }

                return criarCredenciais(resultado);
            }

        } catch (SQLException e) {

            throw new RepositoryException(
                    "Não foi possível consultar "
                            + "o cadastro do administrador.",
                    e
            );
        }
    }

    /**
     * Insere um administrador no banco de dados.
     *
     * @param nome nome do administrador
     * @param email e-mail do administrador
     * @param senhaHash representação protegida da senha
     * @throws RepositoryException caso o cadastro falhe
     */
    @Override
    public void inserirAdministrador(
            String nome,
            String email,
            String senhaHash
    ) {
        Objects.requireNonNull(nome);
        Objects.requireNonNull(email);
        Objects.requireNonNull(senhaHash);

        boolean insercaoIniciada = false;

        try (Connection conexao =
                     ConexaoDAO.abrirConexao();

             PreparedStatement stmt =
                     conexao.prepareStatement(SQL_INSERIR)) {

            stmt.setString(1, nome);
            stmt.setString(2, email);
            stmt.setString(3, senhaHash);

            insercaoIniciada = true;

            if (stmt.executeUpdate() != 1) {
                throw new SQLException(
                        "O administrador não foi "
                                + "cadastrado corretamente.");
            }

        } catch (SQLException e) {

            if ("23000".equals(e.getSQLState())) {

                throw new RepositoryException(
                        "O e-mail já está cadastrado "
                                + "ou algum dado viola uma "
                                + "restrição do banco.",
                        e
                );
            }

            String mensagem = insercaoIniciada
                    ? "Não foi possível confirmar o cadastro. "
                      + "Consulte os dados antes de tentar novamente."
                    : "Não foi possível cadastrar o administrador.";

            throw new RepositoryException(
                    mensagem,
                    e,
                    insercaoIniciada
            );
        }
    }

    // Converte o resultado da consulta em credenciais.
    private CredenciaisAdministrador criarCredenciais(
            ResultSet resultado
    ) throws SQLException {

        Administrador administrador =
                new Administrador(
                        resultado.getInt("idAdministrador"),
                        resultado.getString("nome"),
                        resultado.getString("email")
                );

        return new CredenciaisAdministrador(
                administrador,
                resultado.getString("senhaHash")
        );
    }
}
