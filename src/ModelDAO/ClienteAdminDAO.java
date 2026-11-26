
package ModelDAO;

import Model.ClienteResumo;
import Repository.ClienteAdminRepository;
import Repository.RepositoryException;
import Model.Cliente;
import Model.Conta;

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

    private static final String SQL_ATUALIZAR =
            "UPDATE Cliente SET nome = ?, cpf = ?, "
                    + "endereco = ?, email = ? "
                    + "WHERE idCliente = ?";

    private static final String SQL_VERIFICAR_CLIENTE =
            "SELECT idCliente FROM Cliente "
                    + "WHERE idCliente = ? FOR UPDATE";

    private final ContaDAO contaDAO;

    /**
     * Inicializa o DAO com as estratégias
     * de persistência das contas bancárias.
     */
    public ClienteAdminDAO() {

        this(new ContaDAO(List.of(
                new ContaCorrenteDetalheDAO(),
                new ContaPoupancaDetalheDAO()
        )));
    }

    /**
     * Inicializa o DAO com uma implementação
     * de persistência de contas fornecida.
     *
     * @param contaDAO persistência das contas
     */
    public ClienteAdminDAO(ContaDAO contaDAO) {

        this.contaDAO = Objects.requireNonNull(
                contaDAO,
                "O DAO de contas é obrigatório.");
    }

    /**
     * Cadastra o cliente e sua conta bancária
     * em uma única transação SQL.
     *
     * @param cliente cliente que será cadastrado
     * @param conta conta vinculada ao cliente
     * @return resumo do cliente cadastrado
     */
    @Override
    public ClienteResumo cadastrarCliente(
            Cliente cliente,
            Conta conta
    ) {
        Objects.requireNonNull(cliente);
        Objects.requireNonNull(conta);

        boolean commitIniciado = false;

        try (Connection conexao =
                     ConexaoDAO.abrirConexao()) {

            conexao.setAutoCommit(false);

            try {
                int idCliente =
                        ClienteDAO.inserirComConexao(
                                conexao, cliente);

                cliente.setIdCliente(idCliente);

                contaDAO.inserirComConexao(
                        conexao, conta);

                ClienteResumo resumo =
                        criarResumoCadastro(
                                cliente, conta);

                commitIniciado = true;

                conexao.commit();

                return resumo;

            } catch (SQLException | RuntimeException e) {

                boolean rollbackConcluido =
                        tentarRollback(conexao, e);

                boolean resultadoIndeterminado =
                        commitIniciado || !rollbackConcluido;

                if (resultadoIndeterminado) {
                    throw new RepositoryException(
                            "Não foi possível confirmar o cadastro. "
                                    + "Consulte os dados antes de "
                                    + "tentar novamente.",
                            e,
                            true
                    );
                }

                if (e instanceof SQLException
                        && "23000".equals(
                        ((SQLException) e).getSQLState())) {

                    throw new RepositoryException(
                            "Não foi possível cadastrar o cliente. "
                                    + "Verifique se o CPF ou e-mail "
                                    + "já está cadastrado.",
                            e
                    );
                }

                throw new RepositoryException(
                        "Não foi possível cadastrar o cliente "
                                + "e sua conta. As alterações foram desfeitas.",
                        e
                );
            }

        } catch (SQLException e) {

            throw new RepositoryException(
                    commitIniciado
                            ? "Não foi possível confirmar o cadastro. "
                              + "Consulte os dados antes de repetir."
                            : "Não foi possível iniciar o cadastro.",
                    e,
                    commitIniciado
            );
        }
    }


    /**
     * Atualiza os dados cadastrais de um cliente,
     * preservando suas informações bancárias.
     *
     * @param idCliente identificador do cliente
     * @param nome novo nome
     * @param cpf novo CPF
     * @param endereco novo endereço
     * @param email novo e-mail
     * @return true se a atualização for concluída
     * ou false caso o cliente não exista
     */
    @Override
    public boolean atualizarCliente(
            int idCliente,
            String nome,
            String cpf,
            String endereco,
            String email
    ) {
        boolean commitIniciado = false;

        try (Connection conexao =
                     ConexaoDAO.abrirConexao()) {

            conexao.setAutoCommit(false);

            try {
                if (!clienteExiste(conexao, idCliente)) {

                    conexao.rollback();

                    return false;
                }

                executarAtualizacao(
                        conexao,
                        idCliente,
                        nome,
                        cpf,
                        endereco,
                        email
                );

                commitIniciado = true;

                conexao.commit();

                return true;

            } catch (SQLException | RuntimeException e) {

                boolean rollbackConcluido =
                        tentarRollback(conexao, e);

                if (commitIniciado || !rollbackConcluido) {

                    throw new RepositoryException(
                            "Não foi possível confirmar a atualização. "
                                    + "Consulte os dados antes de tentar novamente.",
                            e,
                            true
                    );
                }

                if (e instanceof SQLException
                        && "23000".equals(
                        ((SQLException) e).getSQLState())) {

                    throw new RepositoryException(
                            "Não foi possível atualizar o cliente. "
                                    + "Verifique se o CPF ou e-mail "
                                    + "já pertence a outro cliente.",
                            e
                    );
                }

                throw new RepositoryException(
                        "Não foi possível atualizar "
                                + "os dados do cliente.",
                        e
                );
            }

        } catch (SQLException e) {

            throw new RepositoryException(
                    commitIniciado
                            ? "Não foi possível confirmar a atualização. "
                              + "Consulte os dados do cliente."
                            : "Não foi possível iniciar a atualização.",
                    e,
                    commitIniciado
            );
        }
    }

    // Verifica a existência do cliente durante a transação.
    private boolean clienteExiste(
            Connection conexao,
            int idCliente
    ) throws SQLException {

        try (PreparedStatement stmt =
                     conexao.prepareStatement(
                             SQL_VERIFICAR_CLIENTE)) {

            stmt.setInt(1, idCliente);

            try (ResultSet resultado =
                         stmt.executeQuery()) {

                return resultado.next();
            }
        }
    }


    // Executa a atualização dos dados cadastrais.
    private void executarAtualizacao(
            Connection conexao,
            int idCliente,
            String nome,
            String cpf,
            String endereco,
            String email
    ) throws SQLException {

        try (PreparedStatement stmt =
                     conexao.prepareStatement(SQL_ATUALIZAR)) {

            stmt.setString(1, nome);

            stmt.setString(2, cpf);

            stmt.setString(3, endereco);

            stmt.setString(4, email);

            stmt.setInt(5, idCliente);

            int registrosAtualizados =
                    stmt.executeUpdate();

            if (registrosAtualizados > 1) {

                throw new SQLException(
                        "A atualização afetou mais "
                                + "de um cliente.");
            }
        }
    }



    // Cria o resumo do cliente após as inserções.
    private ClienteResumo criarResumoCadastro(
            Cliente cliente,
            Conta conta
    ) {
        return new ClienteResumo(
                cliente.getIdCliente(),
                cliente.getNome(),
                cliente.getCpf(),
                cliente.getEndereco(),
                cliente.getEmail(),
                conta.getNumeroConta(),
                conta.getTipoConta().name()
        );
    }

    // Tenta desfazer as alterações da transação.
    private boolean tentarRollback(
            Connection conexao,
            Throwable falhaOriginal
    ) {
        try {
            conexao.rollback();

            return true;

        } catch (SQLException erroRollback) {

            falhaOriginal.addSuppressed(
                    erroRollback);

            return false;
        }
    }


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
