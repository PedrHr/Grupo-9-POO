
package Controller;

import Model.Administrador;
import Model.ClienteResumo;
import Service.ClienteAdminService;

import java.util.List;
import java.util.Objects;

/**
 * Intermedeia a comunicação entre a interface
 * administrativa e o serviço de gerenciamento
 * dos clientes.
 */
public final class ClienteAdminController {

    private final ClienteAdminService service;

    /**
     * Inicializa o controller de gerenciamento.
     *
     * @param service serviço administrativo de clientes
     */
    public ClienteAdminController(
            ClienteAdminService service
    ) {
        this.service = Objects.requireNonNull(
                service,
                "O serviço administrativo é obrigatório.");
    }

    /**
     * Encaminha a consulta de todos os clientes.
     *
     * @param administrador administrador autenticado
     * @return lista dos clientes cadastrados
     */
    public List<ClienteResumo> listarClientes(
            Administrador administrador
    ) {
        return service.listarClientes(administrador);
    }

    /**
     * Encaminha uma pesquisa administrativa.
     *
     * @param administrador administrador autenticado
     * @param termo informação utilizada na pesquisa
     * @return lista dos clientes encontrados
     */
    public List<ClienteResumo> pesquisarClientes(
            Administrador administrador,
            String termo
    ) {
        return service.pesquisarClientes(
                administrador,
                termo
        );
    }
}
