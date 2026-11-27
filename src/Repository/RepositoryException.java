package Repository;

/**
 * Indica uma falha técnica ao consultar ou alterar dados por meio de um repositório.
 * A mensagem é adequada para a camada de apresentação; a causa original preserva
 * os detalhes técnicos para diagnóstico e registro em log.
 */
public class RepositoryException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Indica que o resultado da operação não pôde ser confirmado. */
    private final boolean resultadoIndeterminado;

    /**
     * Cria uma exceção de persistência com resultado não marcado como indeterminado.
     * @param message mensagem segura para apresentação
     * @param cause causa técnica original
     */
    public RepositoryException(String message, Throwable cause) {
        this(message, cause, false);
    }

    /**
     * Cria a exceção com informações sobre a falha e o estado da operação.
     *
     * @param message mensagem segura para apresentação
     * @param cause falha técnica original
     * @param resultadoIndeterminado true quando a operação pode ter sido aplicada e deve ser consultada antes de repetir
     */
    public RepositoryException(String message, Throwable cause, boolean resultadoIndeterminado) {
        super(message, cause);
        this.resultadoIndeterminado = resultadoIndeterminado;
    }

    /**
     * Informa se não é seguro repetir a operação sem consultar antes o estado persistido.
     *
     * @return true quando o resultado da operação pode ser desconhecido
     */
    public boolean isResultadoIndeterminado() {
        return resultadoIndeterminado;
    }
}
