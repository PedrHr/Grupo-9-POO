package Repository;

import Model.Cliente;

/** Define as operações de consulta e cadastro de clientes. */
public interface ClienteRepository {

    /**
     * Cadastra o cliente e atualiza seu identificador com o valor gerado pelo banco.
     *
     * @param cliente cliente que será cadastrado
     * @throws IllegalArgumentException se o cliente for nulo
     * @throws RepositoryException se o cadastro não puder ser concluído
     */
    void inserirCliente(Cliente cliente);

    /**
     * Procura um cliente pelas credenciais informadas.
     *
     * @param email e-mail utilizado no login
     * @param senha senha utilizada no login
     * @return cliente encontrado ou null quando as credenciais não correspondem a um cadastro
     * @throws RepositoryException se ocorrer uma falha na consulta
     */
    Cliente buscarCliente(String email, String senha);
}
