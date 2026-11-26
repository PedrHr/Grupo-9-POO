
package Repository;

/**
 * Define as operações de persistência
 * relacionadas aos administradores do sistema.
 */
public interface AdministradorRepository {

    /**
     * Busca as credenciais de um administrador pelo e-mail.
     *
     * @param email e-mail utilizado na autenticação
     * @return credenciais encontradas ou null caso
     * o administrador não exista
     * @throws RepositoryException caso a consulta falhe
     */
    CredenciaisAdministrador buscarPorEmail(String email);

    /**
     * Cadastra um administrador no banco de dados.
     *
     * @param nome nome do administrador
     * @param email e-mail do administrador
     * @param senhaHash hash da senha protegida
     * @throws RepositoryException caso o cadastro falhe
     */
    void inserirAdministrador(
            String nome,
            String email,
            String senhaHash
    );
}
