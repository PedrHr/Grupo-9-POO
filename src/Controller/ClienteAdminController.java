
package Controller;

import Model.Administrador;
import Model.ClienteResumo;
import Model.Conta;
import Service.ClienteAdminService;
import Model.ResultadoExclusaoCliente;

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
     * @throws SecurityException se o acesso não for autorizado
     * @throws IllegalArgumentException se os dados ou o identificador forem inválidos
     * @throws Repository.RepositoryException se a persistência falhar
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
     * @throws SecurityException se o acesso não for autorizado
     * @throws Repository.RepositoryException se a persistência falhar
     */
    public List<ClienteResumo> listarClientes(
            Administrador administrador
    ) {
        return service.listarClientes(administrador);
    }

    /**
     * Encaminha a solicitação de atualização
     * dos dados cadastrais de um cliente.
     *
     * @param administrador administrador autenticado
     * @param idCliente identificador do cliente
     * @param nome novo nome
     * @param cpf novo CPF
     * @param endereco novo endereço
     * @param email novo e-mail
     * @return true se a atualização for concluída
     * ou false caso o cliente não exista
     * @throws SecurityException se o acesso não for autorizado
     * @throws IllegalArgumentException se os dados ou o identificador forem inválidos
     * @throws Repository.RepositoryException se a persistência falhar
     */
    public boolean atualizarCliente(
            Administrador administrador,
            int idCliente,
            String nome,
            String cpf,
            String endereco,
            String email
    ) {
        return service.atualizarCliente(
                administrador,
                idCliente,
                nome,
                cpf,
                endereco,
                email
        );
    }

    /**
     * Encaminha uma pesquisa administrativa.
     *
     * @param administrador administrador autenticado
     * @param termo informação utilizada na pesquisa
     * @return lista dos clientes encontrados
     * @throws SecurityException se o acesso não for autorizado
     * @throws Repository.RepositoryException se a persistência falhar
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

    /**
     * Encaminha a solicitação de exclusão
     * administrativa de um cliente.
     *
     * @param administrador administrador autenticado
     * @param idCliente identificador do cliente
     * @return resultado da tentativa de exclusão
     * @throws SecurityException se o acesso não for autorizado
     * @throws IllegalArgumentException se os dados ou o identificador forem inválidos
     * @throws Repository.RepositoryException se a persistência falhar
     */
    public ResultadoExclusaoCliente excluirCliente(
            Administrador administrador,
            int idCliente
    ) {
        return service.excluirCliente(
                administrador,
                idCliente
        );
    }

    /**
     * Consulta as modalidades cadastráveis, sem consultar o banco.
     * @return modalidades registradas
     */
    public java.util.List<Conta.TipoConta> modalidadesDisponiveis() {
        return service.modalidadesDisponiveis();
    }
}
