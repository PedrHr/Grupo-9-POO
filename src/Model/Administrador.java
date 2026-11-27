
package Model;

/**
 * Representa um administrador do sistema bancário,
 * responsável pelo gerenciamento dos clientes.
 */
public final class Administrador {

    private final int idAdministrador;
    private final String nome;
    private final String email;

    /**
     * Inicializa um administrador cadastrado no sistema.
     *
     * @param idAdministrador identificador do administrador
     * @param nome nome do administrador
     * @param email e-mail utilizado para identificação
     * @throws IllegalArgumentException caso os dados
     * informados sejam inválidos
     */
    public Administrador(
            int idAdministrador,
            String nome,
            String email
    ) {
        if (idAdministrador <= 0) {
            throw new IllegalArgumentException(
                    "O identificador deve ser positivo.");
        }

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome do administrador é obrigatório.");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "O e-mail do administrador é obrigatório.");
        }

        this.idAdministrador = idAdministrador;
        this.nome = nome;
        this.email = email;
    }

    /**
     * Retorna identificador do administrador.
     *
     * @return identificador do administrador
     */
    public int getIdAdministrador() {
        return idAdministrador;
    }

    /**
     * Retorna nome do administrador.
     *
     * @return nome do administrador
     */
    public String getNome() {
        return nome;
    }

    /**
     * Retorna e-mail do administrador.
     *
     * @return e-mail do administrador
     */
    public String getEmail() {
        return email;
    }
}
