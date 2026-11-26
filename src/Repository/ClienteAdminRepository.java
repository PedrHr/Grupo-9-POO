
package Repository;

import Model.Cliente;
import Model.ClienteResumo;
import Model.Conta;

import java.util.List;

/**
 * Define as operações de persistência utilizadas
 * no gerenciamento administrativo de clientes.
 */
public interface ClienteAdminRepository {

    /**
     * @return lista dos clientes cadastrados
     */
    List<ClienteResumo> listarClientes();

    /**
     * Pesquisa clientes pelo nome ou CPF.
     *
     * @param termo informação utilizada na pesquisa
     * @return clientes encontrados
     */
    List<ClienteResumo> pesquisarClientes(String termo);

    /**
     * Cadastra um cliente e sua conta bancária
     * em uma única transação.
     *
     * @param cliente cliente que será cadastrado
     * @param conta conta vinculada ao cliente
     * @return resumo do cliente cadastrado
     */
    ClienteResumo cadastrarCliente(
            Cliente cliente,
            Conta conta
    );
}
