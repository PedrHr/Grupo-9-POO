package ModelDAO;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Centraliza a obtenção da conexão JDBC, sem acoplar a persistência à interface gráfica. */
public final class conexaoDAO {

    private static final String URL = "jdbc:mysql://localhost:3306/systemBank";
    private static final String USUARIO = "root";
    private static final String SENHA = "";

    private static Connection conexao;

    private conexaoDAO() {
    }

    public static synchronized Connection getConexao() {
        try {
            if (conexao == null || conexao.isClosed()) {
                conexao = DriverManager.getConnection(URL, USUARIO, SENHA);
            }
            return conexao;
        } catch (SQLException e) {
            System.err.println("Não foi possível estabelecer conexão com o banco de dados.");
            e.printStackTrace();
            return null;
        }
    }
}
