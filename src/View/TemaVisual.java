
package View;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * Centraliza a identidade visual do sistema bancário.
 * Define cores, fontes e estilos dos componentes.
 */
public final class TemaVisual {

    // Paleta de cores
    public static final Color PRIMARIA = new Color(37, 99, 235);
    public static final Color AZUL_ESCURO = new Color(15, 23, 42);
    public static final Color FUNDO = new Color(241, 245, 249);
    public static final Color BRANCO = Color.WHITE;
    public static final Color TEXTO = new Color(15, 23, 42);
    public static final Color TEXTO_SECUNDARIO = new Color(100, 116, 139);
    public static final Color BORDA = new Color(203, 213, 225);
    public static final Color SUCESSO = new Color(22, 163, 74);
    public static final Color ERRO = new Color(220, 38, 38);

    // Fontes
    public static final Font FONTE_PADRAO =
            new Font("SansSerif", Font.PLAIN, 14);

    public static final Font FONTE_TITULO =
            new Font("SansSerif", Font.BOLD, 28);

    public static final Font FONTE_SUBTITULO =
            new Font("SansSerif", Font.BOLD, 18);

    public static final Font FONTE_BOTAO =
            new Font("SansSerif", Font.BOLD, 14);

    private TemaVisual() {
    }

    /**
     * Aplica as configurações visuais globais do Swing.
     */
    public static void aplicar() {

        UIManager.put("Panel.background", FUNDO);
        UIManager.put("Label.font", FONTE_PADRAO);
        UIManager.put("Label.foreground", TEXTO);

        UIManager.put("Button.font", FONTE_BOTAO);
        UIManager.put("Button.background", PRIMARIA);
        UIManager.put("Button.foreground", BRANCO);

        UIManager.put("TextField.font", FONTE_PADRAO);
        UIManager.put("TextField.background", BRANCO);
        UIManager.put("TextField.foreground", TEXTO);

        UIManager.put("PasswordField.font", FONTE_PADRAO);
        UIManager.put("PasswordField.background", BRANCO);
        UIManager.put("PasswordField.foreground", TEXTO);

        UIManager.put("ComboBox.font", FONTE_PADRAO);
        UIManager.put("ComboBox.background", BRANCO);

        UIManager.put("Table.font", FONTE_PADRAO);
        UIManager.put("Table.rowHeight", 38);
        UIManager.put("Table.background", BRANCO);
        UIManager.put("Table.foreground", TEXTO);
        UIManager.put("Table.selectionBackground", PRIMARIA);
        UIManager.put("Table.selectionForeground", BRANCO);

        UIManager.put("TableHeader.font", FONTE_BOTAO);
        UIManager.put("TableHeader.background", AZUL_ESCURO);
        UIManager.put("TableHeader.foreground", BRANCO);

        UIManager.put("OptionPane.messageFont", FONTE_PADRAO);
    }

    /**
     * Padroniza um botão de ação principal.
     *
     * @param botao botão que receberá o estilo
     */
    public static void estilizarBotaoPrincipal(JButton botao) {
        botao.setBackground(PRIMARIA);
        botao.setForeground(BRANCO);
        botao.setFont(FONTE_BOTAO);
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botao.setOpaque(true);
        botao.setContentAreaFilled(true);

        botao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARIA),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));
    }

    /**
     * Padroniza um botão de ação secundária.
     *
     * @param botao botão que receberá o estilo
     */
    public static void estilizarBotaoSecundario(JButton botao) {
        botao.setBackground(BRANCO);
        botao.setForeground(PRIMARIA);
        botao.setFont(FONTE_BOTAO);
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botao.setOpaque(true);
        botao.setContentAreaFilled(true);

        botao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));
    }

    /**
     * Padroniza os campos de entrada.
     *
     * @param campo campo que receberá o estilo
     */
    public static void estilizarCampo(JComponent campo) {
        campo.setFont(FONTE_PADRAO);
        campo.setBackground(BRANCO);
        campo.setForeground(TEXTO);

        Border borda = BorderFactory.createLineBorder(BORDA);
        Border margem = BorderFactory.createEmptyBorder(10, 12, 10, 12);

        campo.setBorder(
                BorderFactory.createCompoundBorder(borda, margem)
        );
    }
}
