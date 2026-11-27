package Controller;

import Model.Cliente;
import Model.ClienteResumo;
import Model.Conta;
import Service.CadastroClienteService;
import Repository.ClienteRepository;

import java.util.Objects;

/** Encaminha as operações de clientes ao contrato de repositório recebido. */
public class ClienteController {

    private final ClienteRepository clienteRepository;
    private final CadastroClienteService cadastroClienteService;

    /**
     * Inicializa o controller de clientes com a consulta de credenciais e o caso de uso de cadastro.
     * @param clienteRepository repositório para consulta dos clientes
     * @param cadastroClienteService caso de uso de cadastro e abertura de conta
     * @throws NullPointerException se um argumento obrigatório for nulo
     */
    public ClienteController(ClienteRepository clienteRepository, CadastroClienteService cadastroClienteService) {
        this.clienteRepository = Objects.requireNonNull(
                clienteRepository, "O repositório de clientes é obrigatório.");
        this.cadastroClienteService = Objects.requireNonNull(cadastroClienteService);
    }

    /**
     * Encaminha a abertura atômica de conta ao caso de uso de cadastro.
     * @param nome nome do cliente
     * @param cpf CPF do cliente
     * @param endereco endereço cadastral
     * @param email e-mail de acesso
     * @param senha senha inicial
     * @param tipoConta modalidade escolhida
     * @return resumo do cliente e da conta criada
     * @throws IllegalArgumentException se os dados forem inválidos
     * @throws Repository.RepositoryException se a persistência falhar
     */
    public ClienteResumo cadastrarCliente(String nome, String cpf, String endereco, String email,
            String senha, Conta.TipoConta tipoConta) {
        return cadastroClienteService.cadastrarCliente(nome, cpf, endereco, email, senha, tipoConta);
    }

    /**
     * Consulta o cliente pelas credenciais de acesso informadas.
     * @param emailCliente e-mail de acesso do cliente
     * @param senhaCliente senha de acesso do cliente
     * @return cliente encontrado ou {@code null} se as credenciais não corresponderem
     * @throws Repository.RepositoryException se ocorrer falha de persistência
     */
    public Cliente buscarCliente(String emailCliente, String senhaCliente) {
        return clienteRepository.buscarCliente(emailCliente, senhaCliente);
    }
    /**
     * Consulta as modalidades cadastráveis, sem consultar o banco.
     * @return modalidades registradas
     */
    public java.util.List<Conta.TipoConta> modalidadesDisponiveis() {
        return cadastroClienteService.modalidadesDisponiveis();
    }
}
