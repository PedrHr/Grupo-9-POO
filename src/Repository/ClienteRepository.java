package Repository;

import Model.Cliente;

/** Contrato de acesso aos dados dos clientes. */
public interface ClienteRepository {

    String inserirCliente(Cliente cliente);

    Cliente buscarCliente(String email, String senha);
}
