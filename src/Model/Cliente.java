package Model;

/** Representa uma pessoa cadastrada no sistema bancário. */
public class Cliente {

    private int idCliente;
    private final String nome;
    private final String cpf;
    private final String endereco;
    private final String email;
    private final String senha;

    public Cliente(String nome, String cpf, String endereco, String email, String senha) {
        this.nome = nome;
        this.cpf = cpf;
        this.endereco = endereco;
        this.email = email;
        this.senha = senha;
    }

    public int getIdCliente() {
        return idCliente;
    }

    /** Define o identificador gerado pelo banco de dados. */
    public void setIdCliente(int idCliente) {
        if (idCliente <= 0) {
            throw new IllegalArgumentException("O identificador do cliente deve ser positivo.");
        }
        this.idCliente = idCliente;
    }

    public String getNome() {
        return nome;
    }

    public String getCpf() {
        return cpf;
    }

    public String getEndereco() {
        return endereco;
    }

    public String getEmail() {
        return email;
    }

    public String getSenha() {
        return senha;
    }
}
