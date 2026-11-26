package Repository;

/**
 * Representa uma falha ao executar uma operação solicitada a um repositório.
 * A exceção não expõe detalhes específicos de JDBC para as camadas internas.
 */
public class RepositoryException extends RuntimeException {

    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
