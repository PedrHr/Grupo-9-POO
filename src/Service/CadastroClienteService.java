package Service;

import Model.Cliente;
import Model.ClienteResumo;
import Model.Conta;
import Repository.CadastroClienteRepository;
import Repository.RepositoryException;

import java.util.Locale;
import java.util.Map;
import java.util.List;
import java.util.Comparator;
import java.util.Objects;
import java.util.function.Function;

/** Valida os dados e coordena a abertura de conta, independentemente da interface ou sessão administrativa. */
public final class CadastroClienteService {
    private final CadastroClienteRepository repository;
    private final Map<Conta.TipoConta, Function<Cliente, Conta>> modalidades;

    /**
     * Recebe o repositório e as funções de criação das modalidades suportadas.
     * @param repository persistência atômica de cliente e conta
     * @param modalidades funções de criação por tipo de conta
     * @throws NullPointerException se uma dependência for nula
     */
    public CadastroClienteService(CadastroClienteRepository repository,
            Map<Conta.TipoConta, Function<Cliente, Conta>> modalidades) {
        this.repository = Objects.requireNonNull(repository);
        this.modalidades = Map.copyOf(modalidades);
        if (this.modalidades.isEmpty()) throw new IllegalArgumentException("Nenhuma modalidade registrada.");
    }

    /**
     * Lista as modalidades registradas, em ordem estável de código.
     * @return lista imutável de modalidades disponíveis
     */
    public List<Conta.TipoConta> modalidadesDisponiveis() {
        return modalidades.keySet().stream().sorted(Comparator.comparing(Conta.TipoConta::name)).toList();
    }

    /**
     * Valida os dados, cria a modalidade escolhida e persiste cliente e conta juntos.
     * @param nome nome do cliente
     * @param cpf CPF do cliente, com ou sem pontuação
     * @param endereco endereço do cliente
     * @param email e-mail de acesso
     * @param senha senha de acesso (não é normalizada)
     * @param tipoConta modalidade solicitada
     * @return resumo do cadastro concluído
     * @throws IllegalArgumentException se os dados ou a modalidade forem inválidos
     * @throws RepositoryException se a persistência falhar
     */
    public ClienteResumo cadastrarCliente(String nome, String cpf, String endereco,
            String email, String senha, Conta.TipoConta tipoConta) {
        DadosPessoais dados = validarDadosPessoais(nome, cpf, endereco, email);
        if (senha == null || senha.isBlank() || senha.length() > 45) {
            throw new IllegalArgumentException("Informe uma senha com até 45 caracteres.");
        }
        if (tipoConta == null || !modalidades.containsKey(tipoConta)) {
            throw new IllegalArgumentException("Selecione um tipo de conta disponível.");
        }
        Cliente cliente = new Cliente(dados.nome(), dados.cpf(), dados.endereco(), dados.email(), senha);
        Conta conta = modalidades.get(tipoConta).apply(cliente);
        if (conta == null || !tipoConta.equals(conta.getTipoConta()) || !conta.pertenceA(cliente)) {
            throw new IllegalStateException("A fábrica retornou uma conta incompatível com o cadastro.");
        }
        return repository.cadastrarCliente(cliente, conta);
    }

    /** Dados pessoais normalizados, compartilhados pelo cadastro e pela edição. */
    record DadosPessoais(String nome, String cpf, String endereco, String email) {}

    static DadosPessoais validarDadosPessoais(String nome, String cpf, String endereco, String email) {
        nome = normalizarTexto(nome);
        cpf = normalizarTexto(cpf).replace(".", "").replace("-", "");
        endereco = normalizarTexto(endereco);
        email = normalizarTexto(email).toLowerCase(Locale.ROOT);
        if (nome.isBlank() || nome.length() > 100 || nome.matches(".*\\d.*")
                || nome.split("\\s+").length < 2) {
            throw new IllegalArgumentException("Informe nome e sobrenome, sem números, com até 100 caracteres.");
        }
        if (!cpf.matches("\\d{11}")) {
            throw new IllegalArgumentException("O CPF deve conter 11 dígitos.");
        }
        if (endereco.isBlank() || endereco.length() > 150) {
            throw new IllegalArgumentException("Informe um endereço com até 150 caracteres.");
        }
        if (email.length() > 45 || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Informe um e-mail válido com até 45 caracteres.");
        }
        return new DadosPessoais(nome, cpf, endereco, email);
    }

    private static String normalizarTexto(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
