
package Repository;

import Model.ClienteResumo;
import java.util.List;

/**
 * Define as operações de persistência utilizadas
 * no gerenciamento administrativo de clientes.
 */
public interface ClienteAdminRepository {

    /**
     * Consulta todos os clientes cadastrados.
     *
     * @return lista dos clientes cadastrados
     * @throws RepositoryException caso a consulta falhe
     */
    List<ClienteResumo> listarClientes();

    /**
     * Pesquisa clientes pelo nome ou CPF.
     *
     * @param termo informação utilizada na pesquisa
     * @return lista dos clientes encontrados
     * @throws RepositoryException caso a consulta falhe
     */
    List<ClienteResumo> pesquisarClientes(String termo);
}
