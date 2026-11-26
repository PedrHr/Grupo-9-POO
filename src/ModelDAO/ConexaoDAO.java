package ModelDAO;

import Repository.RepositoryException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Cria conexões JDBC independentes para os adaptadores de persistência. */
public final class ConexaoDAO {

    private static final String URL_PADRAO = "jdbc:mysql://localhost:3306/systemBank";
    private static final String USUARIO_PADRAO = "root";
    private static final String SENHA_PADRAO = "";

    private ConexaoDAO() {
    }

    /**
     * Abre uma nova conexão. O chamador é responsável por fechá-la com try-with-resources.
     *
     * @return conexão JDBC aberta
     * @throws RepositoryException quando não for possível conectar ao banco
     */
    public static Connection abrirConexao() {
        String url = obterConfiguracao("DB_URL", "db.url", URL_PADRAO);
        String usuario = obterConfiguracao("DB_USER", "db.user", USUARIO_PADRAO);
        String senha = obterConfiguracao("DB_PASSWORD", "db.password", SENHA_PADRAO);

        try {
            return DriverManager.getConnection(url, usuario, senha);
        } catch (SQLException e) {
            throw new RepositoryException(
                    "Não foi possível conectar ao banco de dados. Verifique se o MySQL está ativo e se as configurações estão corretas.",
                    e
            );
        }
    }

    private static String obterConfiguracao(String variavelAmbiente, String propriedade, String valorPadrao) {
        String valor = System.getProperty(propriedade);
        if (valor == null || valor.isBlank()) {
            valor = System.getenv(variavelAmbiente);
        }
        return valor == null ? valorPadrao : valor;
    }
}
