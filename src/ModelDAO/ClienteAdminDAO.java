
package ModelDAO;

import Model.ClienteResumo;
import Repository.ClienteAdminRepository;
import Repository.RepositoryException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Implementa as consultas JDBC utilizadas
 * no gerenciamento administrativo dos clientes.
 */
public final class ClienteAdminDAO
        implements ClienteAdminRepository {

    private static final String SQL_BASE =
            "SELECT c.idCliente, c.nome, c.cpf, "
                    + "c.endereco, c.email, "
                    + "ct.numeroConta, ct.tipo "
                    + "FROM Cliente c "
                    + "LEFT JOIN Conta ct "
                    + "ON c.idCliente = ct.idcliente_cliente ";

    private static final String SQL_LISTAR =
            SQL_BASE
                    + "ORDER BY c.nome, c.idCliente";

    private static final String SQL_PESQUISAR =
            SQL_BASE
                    + "WHERE LOCATE(LOWER(?), LOWER(c.nome)) > 0 "
                    + "OR LOCATE(?, c.cpf) > 0 "
                    + "ORDER BY c.nome, c.idCliente";

    /**
     * Consulta todos os clientes cadastrados.
     *
     * @return lista de clientes ordenada pelo nome
     */
    @Override
    public List<ClienteResumo> listarClientes() {
        return executarConsulta(SQL_LISTAR, null);
    }

    /**
     * Pesquisa clientes pelo nome ou CPF.
     *
     * @param termo informação utilizada na pesquisa
     * @return lista dos clientes encontrados
     */
    @Override
    public List<ClienteResumo> pesquisarClientes(
            String termo
    ) {
        Objects.requireNonNull(
                termo,
                "O termo da pesquisa é obrigatório.");

        return executarConsulta(SQL_PESQUISAR, termo);
    }

    // Centraliza a execução das consultas JDBC.
    private List<ClienteResumo> executarConsulta(
            String sql,
            String termo
    ) {
        List<ClienteResumo> clientes =
                new ArrayList<>();

        try (Connection conexao =
                     ConexaoDAO.abrirConexao();

             PreparedStatement stmt =
                     conexao.prepareStatement(sql)) {

            if (termo != null) {
                configurarParametros(stmt, termo);
            }

            try (ResultSet resultado =
                         stmt.executeQuery()) {

                while (resultado.next()) {
                    clientes.add(criarClienteResumo(
                            resultado));
                }
            }

            return clientes;

        } catch (SQLException e) {

            throw new RepositoryException(
                    "Não foi possível consultar os clientes.",
                    e
            );
        }
    }

    // Configura os parâmetros utilizados na pesquisa.
    private void configurarParametros(
            PreparedStatement stmt,
            String termo
    ) throws SQLException {

        String termoCpf = termo;

        // Remove a formatação de um possível CPF.
        if (termo.matches("[0-9.\\-]+")) {

            String cpfNormalizado =
                    termo.replaceAll("\\D", "");

            if (!cpfNormalizado.isEmpty()) {
                termoCpf = cpfNormalizado;
            }
        }

        stmt.setString(1, termo);
        stmt.setString(2, termoCpf);
    }

    // Converte os dados consultados em um objeto Java.
    private ClienteResumo criarClienteResumo(
            ResultSet resultado
    ) throws SQLException {

        int numero = resultado.getInt("numeroConta");

        Integer numeroConta = resultado.wasNull()
                ? null
                : numero;

        return new ClienteResumo(
                resultado.getInt("idCliente"),
                resultado.getString("nome"),
                resultado.getString("cpf"),
                resultado.getString("endereco"),
                resultado.getString("email"),
                numeroConta,
                resultado.getString("tipo")
        );
    }
}
