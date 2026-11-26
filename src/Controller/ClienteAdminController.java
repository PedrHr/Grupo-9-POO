
package Controller;

import Model.Administrador;
import Model.ClienteResumo;
import Model.Conta;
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
     * Encaminha a solicitação de cadastro
     * de um cliente e sua conta bancária.
     *
     * @param administrador administrador autenticado
     * @param nome nome completo do cliente
     * @param cpf CPF do cliente
     * @param endereco endereço do cliente
     * @param email e-mail do cliente
     * @param senha senha inicial
     * @param tipoConta modalidade da conta
     * @return resumo do cliente cadastrado
     */
    public ClienteResumo cadastrarCliente(
            Administrador administrador,
            String nome,
            String cpf,
            String endereco,
            String email,
            String senha,
            Conta.TipoConta tipoConta
    ) {
        return service.cadastrarCliente(
                administrador,
                nome,
                cpf,
                endereco,
                email,
                senha,
                tipoConta
        );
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
