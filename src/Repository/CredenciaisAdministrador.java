
package Repository;

import Model.Administrador;
import java.util.Objects;

/**
 * Representa os dados necessários para autenticar
 * um administrador cadastrado no sistema.
 */
public final class CredenciaisAdministrador {

    private final Administrador administrador;
    private final String senhaHash;

    /**
     * Inicializa as credenciais do administrador.
     *
     * @param administrador administrador cadastrado
     * @param senhaHash hash da senha armazenada
     */
    public CredenciaisAdministrador(
            Administrador administrador,
            String senhaHash
    ) {
        this.administrador = Objects.requireNonNull(
                administrador,
                "O administrador é obrigatório.");

        if (senhaHash == null || senhaHash.isBlank()) {
            throw new IllegalArgumentException(
                    "O hash da senha é obrigatório.");
        }

        this.senhaHash = senhaHash;
    }

    /**
     * Retorna administrador associado às credenciais.
     *
     * @return administrador associado às credenciais
     */
    public Administrador getAdministrador() {
        return administrador;
    }

    /**
     * Retorna hash da senha do administrador.
     *
     * @return hash da senha do administrador
     */
    public String getSenhaHash() {
        return senhaHash;
    }
}
