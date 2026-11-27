
package ModelDAO;

import Model.ClienteResumo;
import Repository.ClienteAdminRepository;
import Repository.RepositoryException;
import Model.Cliente;
import Model.Conta;
import Model.ResultadoExclusaoCliente;
import java.math.BigDecimal;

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

    private static final String SQL_BUSCAR_CONTA_EXCLUSAO =
            "SELECT numeroConta, saldoAtual, tipo "
                    + "FROM Conta "
                    + "WHERE idcliente_cliente = ? FOR UPDATE";

    private static final String SQL_VERIFICAR_TRANSACOES =
            "SELECT idTransacao FROM Transacao "
                    + "WHERE contaOrigem = ? OR contaDestino = ? "
                    + "LIMIT 1 FOR UPDATE";

    private static final String SQL_EXCLUIR_CORRENTE =
            "DELETE FROM contaCorrente "
                    + "WHERE idContaCorrente = ?";

    private static final String SQL_EXCLUIR_POUPANCA =
            "DELETE FROM contaPoupanca "
                    + "WHERE idContaPoupanca = ?";

    private static final String SQL_EXCLUIR_CONTA =
            "DELETE FROM Conta WHERE numeroConta = ?";

    private static final String SQL_EXCLUIR_CLIENTE =
            "DELETE FROM Cliente WHERE idCliente = ?";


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
     * @throws Repository.RepositoryException se a persistência falhar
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
     * @throws Repository.RepositoryException se a persistência falhar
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
     * @throws Repository.RepositoryException se a persistência falhar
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

    /**
     * Exclui um cliente e sua conta bancária
     * utilizando uma única transação.
     *
     * @param idCliente identificador do cliente
     * @return resultado da tentativa de exclusão
     * @throws Repository.RepositoryException se a persistência falhar
     */
    @Override
    public ResultadoExclusaoCliente excluirCliente(
            int idCliente
    ) {
        boolean commitIniciado = false;

        try (Connection conexao =
                     ConexaoDAO.abrirConexao()) {

            conexao.setAutoCommit(false);

            try {
                ResultadoExclusaoCliente resultado =
                        executarExclusao(
                                conexao, idCliente);

                if (resultado !=
                        ResultadoExclusaoCliente.EXCLUIDO) {

                    conexao.rollback();

                    return resultado;
                }

                commitIniciado = true;

                conexao.commit();

                return resultado;

            } catch (SQLException | RuntimeException e) {

                boolean rollbackConcluido =
                        tentarRollback(conexao, e);

                if (commitIniciado || !rollbackConcluido) {

                    throw new RepositoryException(
                            "Não foi possível confirmar a exclusão. "
                                    + "Consulte os dados antes de "
                                    + "tentar novamente.",
                            e,
                            true
                    );
                }

                throw new RepositoryException(
                        "Não foi possível excluir o cliente. "
                                + "Nenhuma exclusão foi confirmada.",
                        e
                );
            }

        } catch (SQLException e) {

            throw new RepositoryException(
                    commitIniciado
                            ? "Não foi possível confirmar a exclusão. "
                              + "Atualize a listagem de clientes."
                            : "Não foi possível iniciar a exclusão.",
                    e,
                    commitIniciado
            );
        }
    }

    // Executa as verificações e exclusões necessárias.
    private ResultadoExclusaoCliente executarExclusao(
            Connection conexao,
            int idCliente
    ) throws SQLException {

        if (!clienteExiste(conexao, idCliente)) {

            return ResultadoExclusaoCliente.NAO_ENCONTRADO;
        }

        ResultadoExclusaoCliente resultadoConta =
                excluirContaVinculada(
                        conexao, idCliente);

        if (resultadoConta !=
                ResultadoExclusaoCliente.EXCLUIDO) {

            return resultadoConta;
        }

        executarDelete(
                conexao,
                SQL_EXCLUIR_CLIENTE,
                idCliente
        );

        return ResultadoExclusaoCliente.EXCLUIDO;
    }

    // Verifica as restrições e exclui a conta vinculada.
    private ResultadoExclusaoCliente excluirContaVinculada(
            Connection conexao,
            int idCliente
    ) throws SQLException {

        int numeroConta;
        BigDecimal saldo;
        String tipoConta;

        try (PreparedStatement stmt =
                     conexao.prepareStatement(
                             SQL_BUSCAR_CONTA_EXCLUSAO)) {

            stmt.setInt(1, idCliente);

            try (ResultSet resultado =
                         stmt.executeQuery()) {

                // O cliente não possui conta vinculada.
                if (!resultado.next()) {

                    return ResultadoExclusaoCliente.EXCLUIDO;
                }

                numeroConta =
                        resultado.getInt("numeroConta");

                saldo =
                        resultado.getBigDecimal("saldoAtual");

                tipoConta =
                        resultado.getString("tipo");
            }
        }

        if (saldo == null) {

            throw new SQLException(
                    "Não foi possível determinar "
                            + "o saldo da conta.");
        }

        if (saldo.compareTo(BigDecimal.ZERO) != 0) {

            return ResultadoExclusaoCliente.POSSUI_SALDO;
        }

        if (possuiTransacoes(conexao, numeroConta)) {

            return ResultadoExclusaoCliente.POSSUI_TRANSACOES;
        }

        excluirDetalhesConta(
                conexao,
                numeroConta,
                tipoConta
        );

        executarDelete(
                conexao,
                SQL_EXCLUIR_CONTA,
                numeroConta
        );

        return ResultadoExclusaoCliente.EXCLUIDO;
    }

    // Verifica se a conta possui transferências registradas.
    private boolean possuiTransacoes(
            Connection conexao,
            int numeroConta
    ) throws SQLException {

        try (PreparedStatement stmt =
                     conexao.prepareStatement(
                             SQL_VERIFICAR_TRANSACOES)) {

            stmt.setInt(1, numeroConta);
            stmt.setInt(2, numeroConta);

            try (ResultSet resultado =
                         stmt.executeQuery()) {

                return resultado.next();
            }
        }
    }

    // Exclui os detalhes conforme a modalidade da conta.
    private void excluirDetalhesConta(
            Connection conexao,
            int numeroConta,
            String tipoConta
    ) throws SQLException {

        if ("CORRENTE".equals(tipoConta)) {

            executarDelete(
                    conexao,
                    SQL_EXCLUIR_CORRENTE,
                    numeroConta
            );

        } else if ("POUPANCA".equals(tipoConta)) {

            executarDelete(
                    conexao,
                    SQL_EXCLUIR_POUPANCA,
                    numeroConta
            );

        } else {

            throw new SQLException(
                    "Tipo de conta não reconhecido.");
        }
    }

    // Executa uma exclusão parametrizada.
    private void executarDelete(
            Connection conexao,
            String sql,
            int identificador
    ) throws SQLException {

        try (PreparedStatement stmt =
                     conexao.prepareStatement(sql)) {

            stmt.setInt(1, identificador);

            int registrosExcluidos =
                    stmt.executeUpdate();

            if (registrosExcluidos != 1) {

                throw new SQLException(
                        "A exclusão não afetou "
                                + "exatamente um registro.");
            }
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
