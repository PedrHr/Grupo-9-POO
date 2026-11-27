package Model;

/** Representa uma pessoa cadastrada no sistema bancário. */
public class Cliente {

    private int idCliente;
    private final String nome;
    private final String cpf;
    private final String endereco;
    private final String email;
    private final String senha;

    /**
     * Cria o objeto de cliente com os dados cadastrais e de acesso; o identificador é atribuído pela persistência.
     * @param nome nome do cliente
     * @param cpf CPF do cliente
     * @param endereco endereço cadastral
     * @param email e-mail de acesso
     * @param senha senha de acesso
     */
    public Cliente(String nome, String cpf, String endereco, String email, String senha) {
        this.nome = nome;
        this.cpf = cpf;
        this.endereco = endereco;
        this.email = email;
        this.senha = senha;
    }

    /**
     * Retorna identificador do cliente, ou zero antes da persistência.
     * @return identificador do cliente, ou zero antes da persistência
     */
    public int getIdCliente() {
        return idCliente;
    }

    /**
     * Define o identificador gerado pelo banco de dados.
     * @param idCliente identificador positivo gerado pelo banco
     * @throws IllegalArgumentException se o identificador não for positivo
     */
    public void setIdCliente(int idCliente) {
        if (idCliente <= 0) {
            throw new IllegalArgumentException("O identificador do cliente deve ser positivo.");
        }
        this.idCliente = idCliente;
    }

    /**
     * Retorna nome cadastrado.
     * @return nome cadastrado
     */
    public String getNome() {
        return nome;
    }

    /**
     * Retorna CPF cadastrado.
     * @return CPF cadastrado
     */
    public String getCpf() {
        return cpf;
    }

    /**
     * Retorna endereço cadastrado.
     * @return endereço cadastrado
     */
    public String getEndereco() {
        return endereco;
    }

    /**
     * Retorna e-mail cadastrado.
     * @return e-mail cadastrado
     */
    public String getEmail() {
        return email;
    }

    /**
     * Retorna senha de acesso mantida pelo objeto; não deve ser exibida.
     * @return senha de acesso mantida pelo objeto; não deve ser exibida
     */
    public String getSenha() {
        return senha;
    }
}
