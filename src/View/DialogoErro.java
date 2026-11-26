
package View;

import Repository.RepositoryException;

import java.awt.Component;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Centraliza o registro técnico e a comunicação
 * segura de falhas na interface.
 */
public final class DialogoErro {

    private static final Logger LOGGER =
            Logger.getLogger(DialogoErro.class.getName());

    private DialogoErro() {
    }

    /**
     * Registra a exceção completa no log e apresenta
     * uma mensagem compreensível ao usuário.
     *
     * @param componente componente pai do diálogo
     * @param operacao descrição da ação que falhou
     * @param erro exceção ocorrida
     */
    public static void exibir(
            Component componente,
            String operacao,
            RuntimeException erro
    ) {
        LOGGER.log(
                Level.SEVERE,
                "Falha ao " + operacao + ".",
                erro);

        String mensagem = obterMensagem(erro);

        DialogoMensagem.erro(
                componente,
                "Não foi possível continuar",
                mensagem);
    }

    // Seleciona uma mensagem adequada ao usuário.
    private static String obterMensagem(
            RuntimeException erro
    ) {
        if (erro instanceof RepositoryException) {

            RepositoryException excecao =
                    (RepositoryException) erro;

            if (excecao.isResultadoIndeterminado()) {
                return "Não foi possível confirmar o resultado "
                        + "da operação. Consulte os dados antes "
                        + "de tentar novamente.";
            }

            if (erro.getMessage() != null
                    && !erro.getMessage().isBlank()) {

                return erro.getMessage();
            }
        }

        if (erro instanceof IllegalArgumentException
                && erro.getMessage() != null
                && !erro.getMessage().isBlank()) {

            return erro.getMessage();
        }

        return "Ocorreu um erro inesperado. "
                + "Tente novamente. Se o problema persistir, "
                + "contate o suporte.";
    }
}
