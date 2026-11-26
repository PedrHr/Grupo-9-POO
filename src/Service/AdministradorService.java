
package Service;

import Model.Administrador;
import Repository.AdministradorRepository;
import Repository.CredenciaisAdministrador;
import Security.ProtecaoSenha;

import java.util.Locale;
import java.util.Objects;

/**
 * Responsável pelas regras de autenticação
 * dos administradores do sistema bancário.
 */
public final class AdministradorService {

    private final AdministradorRepository administradorRepository;
    private final ProtecaoSenha protecaoSenha;

    /**
     * Inicializa o serviço de autenticação administrativa.
     *
     * @param administradorRepository repositório de administradores
     * @param protecaoSenha mecanismo de proteção de senhas
     */
    public AdministradorService(
            AdministradorRepository administradorRepository,
            ProtecaoSenha protecaoSenha
    ) {
        this.administradorRepository = Objects.requireNonNull(
                administradorRepository,
                "O repositório de administradores é obrigatório.");

        this.protecaoSenha = Objects.requireNonNull(
                protecaoSenha,
                "A proteção de senhas é obrigatória.");
    }

    /**
     * Autentica um administrador utilizando seu e-mail e senha.
     *
     * @param email e-mail informado pelo administrador
     * @param senha senha informada pelo administrador
     * @return administrador autenticado ou null caso
     * as credenciais sejam inválidas
     * @throws Repository.RepositoryException caso a consulta falhe
     */
    public Administrador autenticar(
            String email,
            char[] senha
    ) {
        if (!credenciaisPreenchidas(email, senha)) {
            return null;
        }

        String emailNormalizado = normalizarEmail(email);

        CredenciaisAdministrador credenciais =
                administradorRepository.buscarPorEmail(
                        emailNormalizado);

        if (credenciais == null) {
            return null;
        }

        boolean senhaValida = protecaoSenha.verificarSenha(
                senha,
                credenciais.getSenhaHash()
        );

        if (!senhaValida) {
            return null;
        }

        return credenciais.getAdministrador();
    }

    // Verifica se as credenciais foram preenchidas.
    private boolean credenciaisPreenchidas(
            String email,
            char[] senha
    ) {
        return email != null
                && !email.isBlank()
                && senha != null
                && senha.length > 0
                && senha.length <= 128;
    }

    // Padroniza o e-mail utilizado na consulta.
    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
