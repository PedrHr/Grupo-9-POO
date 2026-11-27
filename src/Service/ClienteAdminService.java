
package Service;

import Model.Administrador;
import Model.ClienteResumo;
import Model.Conta;
import Model.ResultadoExclusaoCliente;

import Repository.ClienteAdminRepository;

import java.util.List;
import java.util.Objects;

/**
 * Responsável pelas regras de gerenciamento
 * administrativo dos clientes.
 */
public final class ClienteAdminService {

    private final ClienteAdminRepository repository;

    private final AdministradorService administradorService;
    private final CadastroClienteService cadastroClienteService;

    /**
     * Inicializa o serviço de gerenciamento.
     *
     * @param repository repositório administrativo
     * @param administradorService serviço de autenticação
     * @param cadastroClienteService caso de uso compartilhado de abertura de conta
     * @throws NullPointerException se uma dependência for nula
     */
    public ClienteAdminService(
            ClienteAdminRepository repository,
            AdministradorService administradorService,
            CadastroClienteService cadastroClienteService
    ) {
        this.repository = Objects.requireNonNull(
                repository,
                "O repositório é obrigatório.");

        this.administradorService = Objects.requireNonNull(
                administradorService,
                "O serviço de administradores é obrigatório.");
        this.cadastroClienteService = Objects.requireNonNull(cadastroClienteService);
    }


    /**
     * Cadastra um cliente e abre sua conta bancária.
     *
     * @param administrador administrador autenticado
     * @param nome nome completo do cliente
     * @param cpf CPF do cliente
     * @param endereco endereço do cliente
     * @param email e-mail de acesso
     * @param senha senha inicial do cliente
     * @param tipoConta modalidade da conta
     * @return resumo do cliente cadastrado
     * @throws SecurityException se a sessão não for autorizada
     * @throws IllegalArgumentException se os dados forem inválidos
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
        administradorService.verificarSessao(
                administrador);

        return cadastroClienteService.cadastrarCliente(nome, cpf, endereco, email, senha, tipoConta);
    }

    /**
     * Atualiza os dados cadastrais de um cliente.
     *
     * @param administrador administrador autenticado
     * @param idCliente identificador do cliente
     * @param nome novo nome
     * @param cpf novo CPF
     * @param endereco novo endereço
     * @param email novo e-mail
     * @return true se a atualização for concluída
     * ou false caso o cliente não exista
     * @throws SecurityException caso o acesso não seja autorizado
     * @throws IllegalArgumentException caso os dados sejam inválidos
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
        administradorService.verificarSessao(
                administrador);

        if (idCliente <= 0) {

            throw new IllegalArgumentException(
                    "Identificador de cliente inválido.");
        }

        CadastroClienteService.DadosPessoais dados = CadastroClienteService.validarDadosPessoais(
                nome, cpf, endereco, email);
        return repository.atualizarCliente(idCliente, dados.nome(), dados.cpf(), dados.endereco(), dados.email());
    }

    /**
     * Consulta todos os clientes cadastrados.
     *
     * @param administrador administrador autenticado
     * @return lista dos clientes cadastrados
     * @throws SecurityException caso o acesso não seja autorizado
     * @throws Repository.RepositoryException se a persistência falhar
     */
    public List<ClienteResumo> listarClientes(
            Administrador administrador
    ) {
        administradorService.verificarSessao(
                administrador);

        return repository.listarClientes();
    }

    /**
     * Pesquisa clientes pelo nome ou CPF.
     *
     * @param administrador administrador autenticado
     * @param termo informação utilizada na pesquisa
     * @return lista dos clientes encontrados
     * @throws SecurityException caso o acesso não seja autorizado
     * @throws Repository.RepositoryException se a persistência falhar
     */
    public List<ClienteResumo> pesquisarClientes(
            Administrador administrador,
            String termo
    ) {
        administradorService.verificarSessao(
                administrador);

        if (termo == null || termo.isBlank()) {
            return repository.listarClientes();
        }

        return repository.pesquisarClientes(
                termo.trim());
    }

    /**
     * Solicita a exclusão administrativa de um cliente.
     *
     * @param administrador administrador autenticado
     * @param idCliente identificador do cliente
     * @return resultado da tentativa de exclusão
     * @throws SecurityException caso o acesso
     * não seja autorizado
     * @throws IllegalArgumentException caso o
     * identificador seja inválido
     * @throws Repository.RepositoryException se a persistência falhar
     */
    public ResultadoExclusaoCliente excluirCliente(
            Administrador administrador,
            int idCliente
    ) {
        administradorService.verificarSessao(
                administrador);

        if (idCliente <= 0) {

            throw new IllegalArgumentException(
                    "Identificador de cliente inválido.");
        }

        return repository.excluirCliente(idCliente);
    }

    /**
     * Consulta as modalidades cadastráveis, sem consultar o banco.
     * @return modalidades registradas
     */
    public java.util.List<Conta.TipoConta> modalidadesDisponiveis() {
        return cadastroClienteService.modalidadesDisponiveis();
    }
}
