
package Repository;

import Model.ClienteResumo;
import Model.ResultadoExclusaoCliente;

import java.util.List;

/**
 * Define as operações de persistência utilizadas
 * no gerenciamento administrativo de clientes.
 */
public interface ClienteAdminRepository extends CadastroClienteRepository {

    /**
     * Retorna lista dos clientes cadastrados.
     *
     * @return lista dos clientes cadastrados
     * @throws Repository.RepositoryException se a persistência falhar
     */
    List<ClienteResumo> listarClientes();

    /**
     * Pesquisa clientes pelo nome ou CPF.
     *
     * @param termo informação utilizada na pesquisa
     * @return clientes encontrados
     * @throws Repository.RepositoryException se a persistência falhar
     */
    List<ClienteResumo> pesquisarClientes(String termo);

    /**
     * Atualiza os dados cadastrais de um cliente.
     *
     * @param idCliente identificador do cliente
     * @param nome novo nome
     * @param cpf novo CPF
     * @param endereco novo endereço
     * @param email novo e-mail
     * @return true se o cliente existir e a atualização
     * for concluída, ou false caso não exista
     * @throws RepositoryException caso a atualização falhe
     */
    boolean atualizarCliente(
            int idCliente,
            String nome,
            String cpf,
            String endereco,
            String email
    );

    /**
     * Exclui um cliente e sua conta bancária,
     * desde que não existam impedimentos.
     *
     * @param idCliente identificador do cliente
     * @return resultado da tentativa de exclusão
     * @throws RepositoryException caso ocorra uma falha
     */
    ResultadoExclusaoCliente excluirCliente(
            int idCliente
    );
}
