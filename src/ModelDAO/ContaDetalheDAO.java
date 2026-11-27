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
     * Informa se esta implementação persiste os detalhes do objeto recebido.
     *
     * @param conta conta que será verificada
     * @return true quando esta implementação atende ao tipo da conta
     */
    boolean atende(Conta conta);

    /**
     * Informa se esta implementação atende à modalidade armazenada no banco.
     *
     * @param tipoConta modalidade da conta
     * @return true quando esta implementação atende à modalidade
     */
    boolean atendeTipoConta(Conta.TipoConta tipoConta);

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
