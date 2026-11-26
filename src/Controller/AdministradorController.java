
package Controller;

import Model.Administrador;
import Service.AdministradorService;

import java.util.Objects;

/**
 * Intermedeia a comunicação entre a interface
 * gráfica e o serviço de autenticação administrativa.
 */
public final class AdministradorController {

    private final AdministradorService administradorService;

    /**
     * Inicializa o controller administrativo.
     *
     * @param administradorService serviço de autenticação
     */
    public AdministradorController(
            AdministradorService administradorService
    ) {
        this.administradorService = Objects.requireNonNull(
                administradorService,
                "O serviço de administradores é obrigatório.");
    }

    /**
     * Encaminha uma solicitação de autenticação administrativa.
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
        return administradorService.autenticar(
                email,
                senha
        );
    }
    /**
     * Encerra a sessão administrativa atual.
     */
    public void encerrarSessao() {
        administradorService.encerrarSessao();
    }
}
