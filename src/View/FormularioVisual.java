
package View;

import javax.swing.*;
import java.awt.*;

/**
 * Disponibiliza componentes visuais reutilizáveis
 * para os formulários do SystemBank.
 */
public final class FormularioVisual {

    private FormularioVisual() {
    }

    /**
     * Cria um cabeçalho padronizado para formulários.
     *
     * @param titulo título do formulário
     * @param subtitulo descrição do formulário
     * @return painel contendo o cabeçalho
     */
    public static JPanel criarCabecalho(
            String titulo,
            String subtitulo
    ) {
        JPanel painel = new JPanel();

        painel.setLayout(
                new BoxLayout(
                        painel, BoxLayout.Y_AXIS));

        painel.setBackground(TemaVisual.AZUL_ESCURO);

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 30, 20, 30));

        JLabel logo =
                ComponentesVisuais.criarLogo(24);

        logo.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        JLabel labelTitulo = new JLabel(titulo);

        labelTitulo.setFont(TemaVisual.FONTE_TITULO);

        labelTitulo.setForeground(TemaVisual.BRANCO);

        labelTitulo.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        JLabel labelSubtitulo =
                new JLabel(subtitulo);

        labelSubtitulo.setFont(
                TemaVisual.FONTE_PADRAO);

        labelSubtitulo.setForeground(
                new Color(203, 213, 225));

        labelSubtitulo.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        painel.add(logo);
        painel.add(Box.createVerticalStrut(14));
        painel.add(labelTitulo);
        painel.add(Box.createVerticalStrut(6));
        painel.add(labelSubtitulo);

        return painel;
    }

    /**
     * Cria uma seção padronizada do formulário.
     *
     * @param titulo título da seção
     * @return painel da seção
     */
    public static JPanel criarSecao(String titulo) {

        JPanel painel = new JPanel();

        painel.setLayout(
                new BoxLayout(
                        painel, BoxLayout.Y_AXIS));

        painel.setBackground(TemaVisual.BRANCO);

        painel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                TemaVisual.BORDA),
                        BorderFactory.createEmptyBorder(
                                16, 18, 16, 18)
                ));

        painel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel(titulo);

        label.setFont(TemaVisual.FONTE_BOTAO);

        label.setForeground(TemaVisual.PRIMARIA);

        label.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        painel.add(label);
        painel.add(Box.createVerticalStrut(14));

        return painel;
    }

    /**
     * Organiza um campo de entrada e seu rótulo.
     *
     * @param titulo descrição do campo
     * @param campo componente de entrada
     * @return painel contendo o campo
     */
    public static JPanel criarCampo(
            String titulo,
            JTextField campo
    ) {
        JPanel painel =
                new JPanel(new BorderLayout(0, 6));

        painel.setOpaque(false);

        painel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel(titulo);

        label.setFont(TemaVisual.FONTE_PADRAO);

        label.setForeground(TemaVisual.TEXTO);

        label.setLabelFor(campo);

        TemaVisual.estilizarCampo(campo);

        campo.setPreferredSize(
                new Dimension(100, 38));

        painel.add(label, BorderLayout.NORTH);

        painel.add(campo, BorderLayout.CENTER);

        painel.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE, 70));

        return painel;
    }

    /**
     * Adiciona um campo a uma seção do formulário.
     *
     * @param painel seção que receberá o campo
     * @param titulo descrição do campo
     * @param campo componente de entrada
     */
    public static void adicionarCampo(
            JPanel painel,
            String titulo,
            JTextField campo
    ) {
        painel.add(criarCampo(titulo, campo));

        painel.add(Box.createVerticalStrut(10));
    }
}
