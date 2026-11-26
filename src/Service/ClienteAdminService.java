
package Service;

import Model.Administrador;
import Model.ClienteResumo;
import Model.Cliente;
import Model.Conta;
import Model.ContaCorrente;
import Model.ContaPoupanca;
import Model.ResultadoExclusaoCliente;

import java.util.Locale;
import Repository.ClienteAdminRepository;

import java.util.List;
import java.util.Objects;

/**
 * Responsável pelas regras de gerenciamento
 * administrativo dos clientes.
 */
public final class ClienteAdminService {

    private final ClienteAdminRepository repository;

    private final AdministradorService administradorService;

    /**
     * Inicializa o serviço de gerenciamento.
     *
     * @param repository repositório administrativo
     * @param administradorService serviço de autenticação
     */
    public ClienteAdminService(
            ClienteAdminRepository repository,
            AdministradorService administradorService
    ) {
        this.repository = Objects.requireNonNull(
                repository,
                "O repositório é obrigatório.");

        this.administradorService = Objects.requireNonNull(
                administradorService,
                "O serviço de administradores é obrigatório.");
    }


    /**
     * Cadastra um cliente e abre sua conta bancária.
     *
     * @param administrador administrador autenticado
     * @param nome nome completo do cliente
     * @param cpf CPF do cliente
     * @param endereco endereço do cliente
     * @param email e-mail de acesso
     * @param senha senha inicial do cliente
     * @param tipoConta modalidade da conta
     * @return resumo do cliente cadastrado
     */
    public ClienteResumo cadastrarCliente(
            Administrador administrador,
            String nome,
            String cpf,
            String endereco,
            String email,
            String senha,
            Conta.TipoConta tipoConta
    ) {
        administradorService.verificarSessao(
                administrador);

        String nomeNormalizado = normalizarTexto(nome);

        String cpfNormalizado = normalizarCpf(cpf);

        String enderecoNormalizado =
                normalizarTexto(endereco);

        String emailNormalizado =
                normalizarTexto(email)
                        .toLowerCase(Locale.ROOT);

        validarDadosCadastro(
                nomeNormalizado,
                cpfNormalizado,
                enderecoNormalizado,
                emailNormalizado,
                senha,
                tipoConta
        );

        Cliente cliente = new Cliente(
                nomeNormalizado,
                cpfNormalizado,
                enderecoNormalizado,
                emailNormalizado,
                senha
        );

        Conta conta = criarConta(cliente, tipoConta);

        return repository.cadastrarCliente(
                cliente, conta);
    }

    // Valida os dados específicos do cadastro.
    private void validarDadosCadastro(
            String nome,
            String cpf,
            String endereco,
            String email,
            String senha,
            Conta.TipoConta tipoConta
    ) {
        validarDadosPessoais(
                nome,
                cpf,
                endereco,
                email
        );

        if (senha == null
                || senha.isBlank()
                || senha.length() > 45) {

            throw new IllegalArgumentException(
                    "Informe uma senha "
                            + "com até 45 caracteres.");
        }

        if (tipoConta == null) {

            throw new IllegalArgumentException(
                    "Selecione o tipo de conta.");
        }
    }

    // Valida os dados compartilhados pelo cadastro e edição.
    private void validarDadosPessoais(
            String nome,
            String cpf,
            String endereco,
            String email
    ) {
        if (nome.isBlank()
                || nome.length() > 100) {

            throw new IllegalArgumentException(
                    "Informe um nome com até 100 caracteres.");
        }

        if (!cpf.matches("\\d{11}")) {

            throw new IllegalArgumentException(
                    "O CPF deve conter 11 dígitos.");
        }

        if (endereco.isBlank()
                || endereco.length() > 150) {

            throw new IllegalArgumentException(
                    "Informe um endereço "
                            + "com até 150 caracteres.");
        }

        if (email.length() > 45
                || !email.matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalArgumentException(
                    "Informe um e-mail válido "
                            + "com até 45 caracteres.");
        }
    }

    /**
     * Atualiza os dados cadastrais de um cliente.
     *
     * @param administrador administrador autenticado
     * @param idCliente identificador do cliente
     * @param nome novo nome
     * @param cpf novo CPF
     * @param endereco novo endereço
     * @param email novo e-mail
     * @return true se a atualização for concluída
     * ou false caso o cliente não exista
     * @throws SecurityException caso o acesso não seja autorizado
     * @throws IllegalArgumentException caso os dados sejam inválidos
     */
    public boolean atualizarCliente(
            Administrador administrador,
            int idCliente,
            String nome,
            String cpf,
            String endereco,
            String email
    ) {
        administradorService.verificarSessao(
                administrador);

        if (idCliente <= 0) {

            throw new IllegalArgumentException(
                    "Identificador de cliente inválido.");
        }

        String nomeNormalizado =
                normalizarTexto(nome);

        String cpfNormalizado =
                normalizarCpf(cpf);

        String enderecoNormalizado =
                normalizarTexto(endereco);

        String emailNormalizado =
                normalizarTexto(email)
                        .toLowerCase(Locale.ROOT);

        validarDadosPessoais(
                nomeNormalizado,
                cpfNormalizado,
                enderecoNormalizado,
                emailNormalizado
        );

        return repository.atualizarCliente(
                idCliente,
                nomeNormalizado,
                cpfNormalizado,
                enderecoNormalizado,
                emailNormalizado
        );
    }



    // Remove espaços desnecessários.
    private String normalizarTexto(String texto) {
        return texto == null ? "" : texto.trim();
    }

    // Remove a pontuação utilizada na apresentação do CPF.
    private String normalizarCpf(String cpf) {
        return normalizarTexto(cpf)
                .replace(".", "")
                .replace("-", "");
    }

    // Cria a conta conforme a modalidade selecionada.
    private Conta criarConta(
            Cliente cliente,
            Conta.TipoConta tipoConta
    ) {
        return switch (tipoConta) {

            case CORRENTE ->
                    new ContaCorrente(cliente);

            case POUPANCA ->
                    new ContaPoupanca(cliente);
        };
    }

    /**
     * Consulta todos os clientes cadastrados.
     *
     * @param administrador administrador autenticado
     * @return lista dos clientes cadastrados
     * @throws SecurityException caso o acesso não seja autorizado
     */
    public List<ClienteResumo> listarClientes(
            Administrador administrador
    ) {
        administradorService.verificarSessao(
                administrador);

        return repository.listarClientes();
    }

    /**
     * Pesquisa clientes pelo nome ou CPF.
     *
     * @param administrador administrador autenticado
     * @param termo informação utilizada na pesquisa
     * @return lista dos clientes encontrados
     * @throws SecurityException caso o acesso não seja autorizado
     */
    public List<ClienteResumo> pesquisarClientes(
            Administrador administrador,
            String termo
    ) {
        administradorService.verificarSessao(
                administrador);

        if (termo == null || termo.isBlank()) {
            return repository.listarClientes();
        }

        return repository.pesquisarClientes(
                termo.trim());
    }

    /**
     * Solicita a exclusão administrativa de um cliente.
     *
     * @param administrador administrador autenticado
     * @param idCliente identificador do cliente
     * @return resultado da tentativa de exclusão
     * @throws SecurityException caso o acesso
     * não seja autorizado
     * @throws IllegalArgumentException caso o
     * identificador seja inválido
     */
    public ResultadoExclusaoCliente excluirCliente(
            Administrador administrador,
            int idCliente
    ) {
        administradorService.verificarSessao(
                administrador);

        if (idCliente <= 0) {

            throw new IllegalArgumentException(
                    "Identificador de cliente inválido.");
        }

        return repository.excluirCliente(idCliente);
    }

}
