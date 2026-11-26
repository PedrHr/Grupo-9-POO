package View;

import Repository.RepositoryException;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Centraliza o registro técnico e a comunicação segura de falhas na interface. */
public final class DialogoErro {

    private static final Logger LOGGER = Logger.getLogger(DialogoErro.class.getName());

    private DialogoErro() {
    }

    /**
     * Registra a exceção completa no log e exibe uma mensagem compreensível ao usuário.
     * Detalhes internos de JDBC não são apresentados na interface.
     *
     * @param componente componente pai da janela de diálogo
     * @param operacao descrição da ação que falhou
     * @param erro exceção ocorrida
     */
    public static void exibir(Component componente, String operacao, RuntimeException erro) {
        LOGGER.log(Level.SEVERE, "Falha ao " + operacao + ".", erro);

        String mensagem;
        if (erro instanceof RepositoryException && erro.getMessage() != null) {
            mensagem = erro.getMessage();
        } else if (erro instanceof IllegalArgumentException
                && erro.getMessage() != null && !erro.getMessage().isBlank()) {
            mensagem = erro.getMessage();
        } else {
            mensagem = "Ocorreu um erro inesperado. Tente novamente. Se o problema persistir, contate o suporte.";
        }

        JOptionPane.showMessageDialog(
                componente,
                mensagem,
                "Não foi possível concluir a operação",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
