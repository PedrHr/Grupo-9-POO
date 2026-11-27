package ModelDAO;

import Model.Cliente;
import Model.Conta;
import Model.ContaCorrente;
import Repository.ContaCorrenteRepository;
import Repository.RepositoryException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Objects;

/** Implementa a persistência dos dados comuns e específicos das contas bancárias. */
public class ContaDAO implements ContaCorrenteRepository {

    private static final String SQL_INSERIR_CONTA =
            "INSERT INTO CONTA (SALDOATUAL, TIPO, IDCLIENTE_CLIENTE) VALUES (?, ?, ?)";
    private static final String SQL_ATUALIZAR_CONTA =
            "UPDATE CONTA SET SALDOATUAL = ? WHERE NUMEROCONTA = ?";
    private static final String SQL_ATUALIZAR_CHAVE =
            "UPDATE CONTACORRENTE SET CHAVETRANSACAO = ? WHERE IDCONTACORRENTE = ?";
    private static final String SQL_BUSCAR_CONTA =
            "SELECT NUMEROCONTA, SALDOATUAL, TIPO FROM CONTA WHERE IDCLIENTE_CLIENTE = ?";

    private final Map<Conta.TipoConta, ContaDetalheDAO> persistenciasDetalhe;

    /**
     * Configura o DAO com as estratégias de persistência por modalidade.
     * @param persistenciasDetalhe estratégias de persistência dos detalhes das modalidades
     * @throws NullPointerException se um argumento obrigatório for nulo
     * @throws IllegalArgumentException se a lista de estratégias estiver vazia ou contiver códigos duplicados
     */
    public ContaDAO(List<ContaDetalheDAO> persistenciasDetalhe) {
        Objects.requireNonNull(persistenciasDetalhe, "A lista de estratégias de conta é obrigatória.");
        Map<Conta.TipoConta, ContaDetalheDAO> mapa = new HashMap<>();
        for (ContaDetalheDAO estrategia : persistenciasDetalhe) {
            Objects.requireNonNull(estrategia);
            Objects.requireNonNull(estrategia.classeConta());
            if (mapa.putIfAbsent(Objects.requireNonNull(estrategia.tipoConta()), estrategia) != null) {
                throw new IllegalArgumentException("Estratégia duplicada para " + estrategia.tipoConta());
            }
        }
        this.persistenciasDetalhe = Map.copyOf(mapa);
        if (this.persistenciasDetalhe.isEmpty()) {
            throw new IllegalArgumentException("É necessário registrar ao menos uma estratégia de conta.");
        }
    }


    /**
     * Insere uma conta e seus detalhes utilizando
     * uma conexão existente.
     *
     * @param conexao conexão JDBC utilizada na transação
     * @param conta conta que será cadastrada
     * @throws SQLException caso a inserção falhe
     */
    void inserirComConexao(
            Connection conexao,
            Conta conta
    ) throws SQLException {

        Objects.requireNonNull(
                conta,
                "A conta não pode ser nula.");

        if (conta.getIdCliente() <= 0) {
            throw new IllegalArgumentException(
                    "A conta precisa estar vinculada "
                            + "a um cliente cadastrado.");
        }

        ContaDetalheDAO persistencia =
                localizarPersistencia(conta);

        try (PreparedStatement stmt =
                     conexao.prepareStatement(
                             SQL_INSERIR_CONTA,
                             Statement.RETURN_GENERATED_KEYS)) {

            stmt.setDouble(1, conta.getSaldoAtual());

            stmt.setString(
                    2, conta.getTipoConta().name());

            stmt.setInt(3, conta.getIdCliente());

            if (stmt.executeUpdate() != 1) {
                throw new SQLException(
                        "O INSERT não cadastrou exatamente uma conta.");
            }

            try (ResultSet chavesGeradas =
                         stmt.getGeneratedKeys()) {

                if (!chavesGeradas.next()) {
                    throw new SQLException(
                            "O banco não retornou "
                                    + "o número da conta criada.");
                }
                conta.setNumeroConta(
                        chavesGeradas.getInt(1));
            }
        }
        persistencia.inserir(conexao, conta);
    }
    
    @Override
    public void inserirConta(Conta conta) {

        Objects.requireNonNull(
                conta,
                "A conta não pode ser nula.");

        if (conta.getIdCliente() <= 0) {
            throw new IllegalArgumentException(
                    "A conta precisa estar vinculada "
                            + "a um cliente já cadastrado.");
        }

        try (Connection conexao =
                     ConexaoDAO.abrirConexao()) {

            executarEmTransacao(
                    conexao,
                    "Não foi possível cadastrar a conta.",
                    conexaoAtual -> {

                        inserirComConexao(
                                conexaoAtual, conta);

                        return null;
                    }
            );

        } catch (SQLException e) {

            throw new RepositoryException(
                    "O cadastro da conta pode ter sido concluído, "
                            + "mas houve uma falha ao liberar a conexão. "
                            + "Consulte a conta antes de tentar novamente.",
                    e,
                    true
            );
        }
    }


    @Override
    public void atualizarConta(Conta conta) {
        Objects.requireNonNull(conta, "A conta não pode ser nula.");
        if (conta.getNumeroConta() <= 0) {
            throw new IllegalArgumentException("A conta precisa ter um número válido para ser atualizada.");
        }

        ContaDetalheDAO persistencia = localizarPersistencia(conta);
        try (Connection conexao = ConexaoDAO.abrirConexao()) {
            executarEmTransacao(conexao, "Não foi possível atualizar a conta.", conexaoAtual -> {
                try (PreparedStatement stmt = conexaoAtual.prepareStatement(SQL_ATUALIZAR_CONTA)) {
                    stmt.setDouble(1, conta.getSaldoAtual());
                    stmt.setInt(2, conta.getNumeroConta());

                    if (stmt.executeUpdate() != 1) {
                        throw new SQLException("A conta não foi encontrada para atualização.");
                    }
                }

                persistencia.atualizar(conexaoAtual, conta);
                return null;
            });
        } catch (SQLException e) {
            throw new RepositoryException(
                    "A atualização do saldo pode ter sido concluída, mas não foi possível confirmar o encerramento da conexão. Consulte o saldo antes de repetir a operação.",
                    e,
                    true
            );
        }
    }

    @Override
    public void adicionarChaveTransacao(ContaCorrente conta) {
        Objects.requireNonNull(conta, "A conta corrente não pode ser nula.");
        if (conta.getNumeroConta() <= 0) {
            throw new IllegalArgumentException("A conta corrente precisa ter um número válido.");
        }

        boolean comandoEnviado = false;
        try (Connection conexao = ConexaoDAO.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_ATUALIZAR_CHAVE)) {
            stmt.setLong(1, conta.getChaveTransacao());
            stmt.setInt(2, conta.getNumeroConta());

            comandoEnviado = true;
            if (stmt.executeUpdate() != 1) {
                throw new RepositoryException(
                        "A conta corrente não foi encontrada para atualizar a chave.",
                        new IllegalStateException("O UPDATE não encontrou uma conta corrente com o número informado.")
                );
            }
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                throw new RepositoryException(
                        "A chave de transação gerada já está em uso. Tente gerar uma nova chave.",
                        e
                );
            }

            String mensagem = comandoEnviado
                    ? "Não foi possível confirmar a atualização da chave. Consulte a conta antes de tentar novamente."
                    : "Não foi possível preparar a atualização da chave de transação.";
            throw new RepositoryException(mensagem, e, comandoEnviado);
        }
    }

    @Override
    public Conta buscarConta(Cliente cliente) {
        Objects.requireNonNull(cliente, "O cliente não pode ser nulo.");
        if (cliente.getIdCliente() <= 0) {
            throw new IllegalArgumentException("O cliente precisa ter um identificador válido para consultar a conta.");
        }

        try (Connection conexao = ConexaoDAO.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_BUSCAR_CONTA)) {
            stmt.setInt(1, cliente.getIdCliente());

            int numeroConta;
            double saldoAtual;
            Conta.TipoConta tipoConta;
            try (ResultSet resultado = stmt.executeQuery()) {
                if (!resultado.next()) {
                    return null;
                }

                numeroConta = resultado.getInt("NUMEROCONTA");
                saldoAtual = resultado.getDouble("SALDOATUAL");
                tipoConta = Conta.TipoConta.valueOf(resultado.getString("TIPO"));
            }

            // O ResultSet principal é fechado antes da consulta dos detalhes específicos.
            ContaDetalheDAO persistencia = localizarPersistencia(tipoConta);
            Conta conta = persistencia.buscar(conexao, numeroConta, saldoAtual, cliente);
            if (conta == null || !tipoConta.equals(conta.getTipoConta())
                    || !persistencia.classeConta().equals(conta.getClass())
                    || !conta.pertenceA(cliente) || conta.getNumeroConta() != numeroConta) {
                throw new RepositoryException(
                        "Os dados da conta estão incompletos no banco de dados.",
                        new IllegalStateException("A linha principal da conta existe, mas seus detalhes não foram encontrados.")
                );
            }
            return conta;
        } catch (SQLException | IllegalArgumentException e) {
            throw new RepositoryException("Não foi possível consultar a conta do cliente.", e);
        }
    }

    private ContaDetalheDAO localizarPersistencia(Conta conta) {
        ContaDetalheDAO estrategia = localizarPersistencia(conta.getTipoConta());
        if (!estrategia.classeConta().equals(conta.getClass())) {
            throw new IllegalArgumentException("Classe incompatível com a modalidade registrada.");
        }
        return estrategia;
    }

    private ContaDetalheDAO localizarPersistencia(Conta.TipoConta tipoConta) {
        ContaDetalheDAO estrategia = persistenciasDetalhe.get(tipoConta);
        if (estrategia == null) {
            throw new IllegalArgumentException("Modalidade sem estratégia registrada: " + tipoConta);
        }
        return estrategia;
    }

    // Usa a mesma estratégia de inserção e consulta para excluir os detalhes.
    void excluirDetalhesComConexao(Connection conexao, int numeroConta, Conta.TipoConta tipoConta)
            throws SQLException {
        localizarPersistencia(tipoConta).excluir(conexao, numeroConta);
    }

    private <T> T executarEmTransacao(
            Connection conexao,
            String mensagemErro,
            OperacaoSQL<T> operacao
    ) {
        boolean transacaoIniciada = false;
        try {
            conexao.setAutoCommit(false);
            transacaoIniciada = true;

            T resultado = operacao.executar(conexao);
            try {
                conexao.commit();
            } catch (SQLException erroCommit) {
                // Uma falha durante commit não permite concluir se o banco confirmou a operação.
                tentarRollback(conexao, erroCommit);
                throw new RepositoryException(
                        mensagemErro + " Não foi possível confirmar o resultado no banco. Consulte os dados antes de repetir.",
                        erroCommit,
                        true
                );
            }
            return resultado;
        } catch (SQLException e) {
            boolean rollbackConcluido = !transacaoIniciada || tentarRollback(conexao, e);
            String mensagem = rollbackConcluido
                    ? mensagemErro
                    : mensagemErro + " Não foi possível confirmar se as alterações foram desfeitas; consulte os dados antes de repetir.";
            throw new RepositoryException(mensagem, e, !rollbackConcluido);
        } catch (RuntimeException e) {
            if (transacaoIniciada && !tentarRollback(conexao, e)) {
                throw new RepositoryException(
                        mensagemErro + " Não foi possível confirmar se as alterações foram desfeitas; consulte os dados antes de repetir.",
                        e,
                        true
                );
            }
            throw e;
        }
    }

    private boolean tentarRollback(Connection conexao, Throwable falhaOriginal) {
        try {
            conexao.rollback();
            return true;
        } catch (SQLException erroRollback) {
            falhaOriginal.addSuppressed(erroRollback);
            return false;
        }
    }

    @FunctionalInterface
    private interface OperacaoSQL<T> {
        T executar(Connection conexao) throws SQLException;
    }
}
