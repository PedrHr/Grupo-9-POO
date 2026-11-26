
package Model;

/**
 * Representa os dados de um cliente utilizados
 * nas consultas administrativas, sem informações
 * de autenticação.
 */
public final class ClienteResumo {

    private final int idCliente;
    private final String nome;
    private final String cpf;
    private final String endereco;
    private final String email;
    private final Integer numeroConta;
    private final String tipoConta;

    /**
     * Inicializa os dados resumidos do cliente.
     *
     * @param idCliente identificador do cliente
     * @param nome nome completo
     * @param cpf CPF do cliente
     * @param endereco endereço cadastrado
     * @param email e-mail cadastrado
     * @param numeroConta número da conta ou null
     * @param tipoConta tipo da conta ou null
     */
    public ClienteResumo(
            int idCliente,
            String nome,
            String cpf,
            String endereco,
            String email,
            Integer numeroConta,
            String tipoConta
    ) {
        this.idCliente = idCliente;
        this.nome = nome;
        this.cpf = cpf;
        this.endereco = endereco;
        this.email = email;
        this.numeroConta = numeroConta;
        this.tipoConta = tipoConta;
    }

    /** @return identificador do cliente */
    public int getIdCliente() {
        return idCliente;
    }

    /** @return nome do cliente */
    public String getNome() {
        return nome;
    }

    /** @return CPF do cliente */
    public String getCpf() {
        return cpf;
    }

    /** @return endereço cadastrado */
    public String getEndereco() {
        return endereco;
    }

    /** @return e-mail cadastrado */
    public String getEmail() {
        return email;
    }

    /** @return número da conta ou null */
    public Integer getNumeroConta() {
        return numeroConta;
    }

    /** @return tipo da conta ou null */
    public String getTipoConta() {
        return tipoConta;
    }
}
