
package Service;

import Model.Administrador;
import Model.ClienteResumo;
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
}
