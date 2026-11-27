package ModelDAO;

import Model.Cliente;
import Model.Conta;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Define as operações de persistência específicas de cada modalidade de conta.
 */
public interface ContaDetalheDAO {

    /**
     * Identifica a modalidade suportada por esta estratégia.
     * @return código estável da modalidade
     */
    Conta.TipoConta tipoConta();

    /**
     * Identifica a classe concreta que esta estratégia sabe persistir.
     * @return classe de conta suportada
     */
    Class<? extends Conta> classeConta();

    /**
     * Exclui os detalhes específicos dentro da transação fornecida.
     * @param conexao conexão da transação
     * @param numeroConta identificador da conta
     * @throws SQLException se a exclusão falhar
     */
    void excluir(Connection conexao, int numeroConta) throws SQLException;

    /**
     * Insere os dados específicos da conta.
     *
     * @param conexao conexão utilizada pela operação
     * @param conta conta cujos detalhes serão inseridos
     * @throws SQLException caso a inserção falhe
     */
    void inserir(Connection conexao, Conta conta) throws SQLException;

    /**
     * Atualiza os dados específicos da conta.
     *
     * @param conexao conexão utilizada pela operação
     * @param conta conta cujos detalhes serão atualizados
     * @throws SQLException caso a atualização falhe
     */
    void atualizar(Connection conexao, Conta conta) throws SQLException;

    /**
     * Reconstrói uma conta a partir dos dados específicos armazenados no banco.
     *
     * @param conexao conexão utilizada pela consulta
     * @param numeroConta identificador da conta
     * @param saldoAtual saldo comum da conta
     * @param cliente proprietário da conta
     * @return conta reconstruída
     * @throws SQLException caso a consulta falhe ou os detalhes da conta estejam ausentes
     */
    Conta buscar(Connection conexao, int numeroConta, double saldoAtual, Cliente cliente) throws SQLException;
}
