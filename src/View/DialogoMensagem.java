
package View;

import javax.swing.*;
import java.awt.*;

/**
 * Centraliza a construção de diálogos padronizados
 * de informação, sucesso, aviso, erro e confirmação.
 */
public final class DialogoMensagem {

    private static final Color COR_AVISO =
            new Color(180, 83, 9);

    private DialogoMensagem() {
    }

    /**
     * Exibe uma mensagem de sucesso.
     *
     * @param pai componente pai
     * @param titulo título da mensagem
     * @param mensagem descrição da operação
     */
    public static void sucesso(
            Component pai,
            String titulo,
            String mensagem
    ) {
        exibir(pai, titulo, mensagem,
                TemaVisual.SUCESSO, "✓", false);
    }

    /**
     * Exibe uma mensagem de informação.
     *
     * @param pai componente pai
     * @param titulo título da mensagem
     * @param mensagem informação apresentada
     */
    public static void informacao(
            Component pai,
            String titulo,
            String mensagem
    ) {
        exibir(pai, titulo, mensagem,
                TemaVisual.PRIMARIA, "i", false);
    }

    /**
     * Exibe uma mensagem de atenção.
     *
     * @param pai componente pai
     * @param titulo título do aviso
     * @param mensagem descrição do aviso
     */
    public static void aviso(
            Component pai,
            String titulo,
            String mensagem
    ) {
        exibir(pai, titulo, mensagem,
                COR_AVISO, "!", false);
    }

    /**
     * Exibe uma mensagem de erro.
     *
     * @param pai componente pai
     * @param titulo título do erro
     * @param mensagem descrição da falha
     */
    public static void erro(
            Component pai,
            String titulo,
            String mensagem
    ) {
        exibir(pai, titulo, mensagem,
                TemaVisual.ERRO, "×", false);
    }

    /**
     * Solicita a confirmação de uma operação.
     *
     * @param pai componente pai
     * @param titulo título da confirmação
     * @param mensagem descrição da operação
     * @return true quando o usuário confirma
     */
    public static boolean confirmar(
            Component pai,
            String titulo,
            String mensagem
    ) {
        return exibir(pai, titulo, mensagem,
                TemaVisual.PRIMARIA, "?", true);
    }

    // Constrói e apresenta o diálogo.
    private static boolean exibir(
            Component pai,
            String titulo,
            String mensagem,
            Color cor,
            String simbolo,
            boolean confirmacao
    ) {
        Window proprietario = pai instanceof Window
                ? (Window) pai
                : pai == null
                  ? null
                  : SwingUtilities.getWindowAncestor(pai);

        JDialog dialogo = new JDialog(
                proprietario,
                "SystemBank | " + titulo,
                Dialog.ModalityType.APPLICATION_MODAL);

        dialogo.setDefaultCloseOperation(
                JDialog.DISPOSE_ON_CLOSE);

        JPanel painel = new JPanel(
                new BorderLayout(0, 20));

        painel.setBackground(TemaVisual.BRANCO);

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        25, 30, 25, 30));

        painel.add(
                criarCabecalho(titulo, cor, simbolo),
                BorderLayout.NORTH);

        painel.add(
                criarTextoMensagem(mensagem),
                BorderLayout.CENTER);

        boolean[] confirmado = {false};

        painel.add(
                criarBotoes(
                        dialogo,
                        confirmado,
                        confirmacao),
                BorderLayout.SOUTH);

        dialogo.setContentPane(painel);

        dialogo.pack();

        dialogo.setMinimumSize(
                new Dimension(420, 250));

        dialogo.setSize(
                Math.max(450, dialogo.getWidth()),
                Math.max(250, dialogo.getHeight()));

        dialogo.setResizable(false);
        dialogo.setLocationRelativeTo(pai);

        configurarTeclaEscape(dialogo);

        dialogo.setVisible(true);

        return confirmado[0];
    }

    // Cria o símbolo e o título da mensagem.
    private static JPanel criarCabecalho(
            String titulo,
            Color cor,
            String simbolo
    ) {
        JPanel painel = new JPanel();

        painel.setOpaque(false);

        painel.setLayout(
                new BoxLayout(painel, BoxLayout.Y_AXIS));

        JLabel icone = new JLabel(
                simbolo, SwingConstants.CENTER);

        icone.setFont(
                new Font("SansSerif", Font.BOLD, 32));

        icone.setForeground(cor);

        icone.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        JLabel rotulo = new JLabel(
                titulo, SwingConstants.CENTER);

        rotulo.setFont(TemaVisual.FONTE_SUBTITULO);
        rotulo.setForeground(TemaVisual.TEXTO);

        rotulo.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        painel.add(icone);
        painel.add(Box.createVerticalStrut(12));
        painel.add(rotulo);

        return painel;
    }

    // Cria a descrição da mensagem.
    private static JTextArea criarTextoMensagem(
            String mensagem
    ) {
        JTextArea texto = new JTextArea(mensagem);

        texto.setFont(TemaVisual.FONTE_PADRAO);

        texto.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        texto.setBackground(TemaVisual.BRANCO);

        texto.setEditable(false);
        texto.setLineWrap(true);
        texto.setWrapStyleWord(true);

        texto.setColumns(32);
        texto.setRows(4);

        texto.setFocusable(false);

        return texto;
    }

    // Cria os botões conforme o tipo de diálogo.
    private static JPanel criarBotoes(
            JDialog dialogo,
            boolean[] confirmado,
            boolean confirmacao
    ) {
        JPanel painel = new JPanel(
                new GridLayout(1, confirmacao ? 2 : 1,
                        12, 0));

        painel.setOpaque(false);

        JButton btnPrincipal = new JButton(
                confirmacao ? "Confirmar" : "Entendido");

        TemaVisual.estilizarBotaoPrincipal(
                btnPrincipal);

        btnPrincipal.addActionListener(e -> {
            confirmado[0] = true;
            dialogo.dispose();
        });

        if (confirmacao) {
            JButton btnCancelar =
                    new JButton("Cancelar");

            TemaVisual.estilizarBotaoSecundario(
                    btnCancelar);

            btnCancelar.addActionListener(
                    e -> dialogo.dispose());

            painel.add(btnCancelar);

            dialogo.getRootPane()
                    .setDefaultButton(btnCancelar);

        } else {
            dialogo.getRootPane()
                    .setDefaultButton(btnPrincipal);
        }

        painel.add(btnPrincipal);

        return painel;
    }

    // Permite fechar o diálogo pressionando Escape.
    private static void configurarTeclaEscape(
            JDialog dialogo
    ) {
        dialogo.getRootPane().registerKeyboardAction(
                e -> dialogo.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }
}
