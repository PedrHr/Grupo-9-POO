package Controller;

import Model.Cliente;
import Repository.ClienteRepository;
import ModelDAO.clienteDAO;

/** Encaminha as operações de clientes para o repositório recebido. */
public class clienteController {
    private final ClienteRepository clienteRepository;

    public clienteController() {
        this(new clienteDAO());
    }

    public clienteController(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public void inserirCliente(Cliente cliente) {
        clienteRepository.inserirCliente(cliente);
    }

    public Cliente buscarCliente(String emailCliente, String senhaCliente) {
        return clienteRepository.buscarCliente(emailCliente, senhaCliente);
    }
}
