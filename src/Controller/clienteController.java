package Controller;

import Model.Cliente;
import Repository.ClienteRepository;

import java.util.Objects;

/** Encaminha as operações de clientes ao contrato de repositório recebido. */
public class ClienteController {

    private final ClienteRepository clienteRepository;

    public ClienteController(ClienteRepository clienteRepository) {
        this.clienteRepository = Objects.requireNonNull(
                clienteRepository, "O repositório de clientes é obrigatório.");
    }

    public void inserirCliente(Cliente cliente) {
        clienteRepository.inserirCliente(cliente);
    }

    public Cliente buscarCliente(String emailCliente, String senhaCliente) {
        return clienteRepository.buscarCliente(emailCliente, senhaCliente);
    }
}
