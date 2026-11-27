
package View;

import javax.swing.*;
import java.awt.*;

/**
 * Componente reutilizável responsável pela
 * navegação lateral das interfaces do SystemBank.
 */
public class MenuLateral extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color COR_TEXTO_MENU =
            new Color(203, 213, 225);

    private static final Color COR_TEXTO_SECUNDARIO =
            new Color(148, 163, 184);

    /** Agrupamento das opções de navegação. */
    private final JPanel painelOpcoes;

    /** Botão de sair. */
    private final JButton btnSair;

    /**
     * Inicializa o menu lateral com o texto padrão de saída.
     *
     * @param tituloMenu título da seção de navegação
     * @param acaoSair ação executada ao sair
     */
    public MenuLateral(
            String tituloMenu,
            Runnable acaoSair
    ) {
        this(
                tituloMenu,
                "Sair do sistema",
                acaoSair
        );
    }

    /**
     * Inicializa o menu lateral com um texto
     * personalizado para o botão de saída.
     *
     * @param tituloMenu título da seção de navegação
     * @param textoSair texto do botão de saída
     * @param acaoSair ação executada ao sair
     */
    public MenuLateral(
            String tituloMenu,
            String textoSair,
            Runnable acaoSair
    ) {
        super(new BorderLayout());

        setBackground(TemaVisual.AZUL_ESCURO);

        setPreferredSize(new Dimension(245, 0));

        setBorder(
                BorderFactory.createEmptyBorder(
                        30, 16, 20, 16));

        add(criarIdentidade(), BorderLayout.NORTH);

        painelOpcoes = criarPainelOpcoes(tituloMenu);

        add(painelOpcoes, BorderLayout.CENTER);

        btnSair = criarBotao(textoSair, false);

        btnSair.addActionListener(
                e -> acaoSair.run());

        add(criarRodape(), BorderLayout.SOUTH);
    }


    // Cria a identidade visual do menu.
    private JPanel criarIdentidade() {
        JPanel painel = new JPanel();

        painel.setOpaque(false);

        painel.setLayout(
                new BoxLayout(painel, BoxLayout.Y_AXIS));

        JLabel logo =
                ComponentesVisuais.criarLogo(27);

        JLabel subtitulo =
                new JLabel("INTERNET BANKING");

        subtitulo.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        subtitulo.setForeground(
                COR_TEXTO_SECUNDARIO);

        painel.add(logo);
        painel.add(Box.createVerticalStrut(8));
        painel.add(subtitulo);
        painel.add(Box.createVerticalStrut(35));

        return painel;
    }

    // Cria o espaço destinado às opções de navegação.
    private JPanel criarPainelOpcoes(String tituloMenu) {
        JPanel painel = new JPanel();

        painel.setOpaque(false);

        painel.setLayout(
                new BoxLayout(painel, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel(tituloMenu);

        titulo.setForeground(COR_TEXTO_SECUNDARIO);

        titulo.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        painel.add(titulo);

        painel.add(Box.createVerticalStrut(14));

        return painel;
    }

    /**
     * Adiciona uma opção ao menu lateral.
     *
     * @param texto descrição da opção
     * @param destaque indica se o botão deve ser destacado
     * @param acao operação executada ao clicar
     */
    public void adicionarOpcao(
            String texto,
            boolean destaque,
            Runnable acao
    ) {
        JButton botao = criarBotao(texto, destaque);

        botao.addActionListener(e -> acao.run());

        painelOpcoes.add(botao);

        painelOpcoes.add(Box.createVerticalStrut(8));

        revalidate();
        repaint();
    }

    // Cria um botão padronizado para o menu.
    private JButton criarBotao(
            String texto,
            boolean destaque
    ) {
        JButton botao = new JButton(texto);

        botao.setFont(TemaVisual.FONTE_BOTAO);

        botao.setForeground(destaque
                ? TemaVisual.BRANCO
                : COR_TEXTO_MENU);

        botao.setBackground(destaque
                ? TemaVisual.PRIMARIA
                : TemaVisual.AZUL_ESCURO);

        botao.setHorizontalAlignment(
                SwingConstants.LEFT);

        botao.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 12, 12, 12));

        botao.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        botao.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 46));

        botao.setAlignmentX(Component.LEFT_ALIGNMENT);

        botao.setOpaque(true);
        botao.setFocusPainted(true);

        return botao;
    }

    // Cria o rodapé do menu.
    private JPanel criarRodape() {
        JPanel painel = new JPanel(
                new BorderLayout(0, 15));

        painel.setOpaque(false);

        JLabel textoRodape =
                new JLabel("SYSTEMBANK • GRUPO 9");

        textoRodape.setFont(
                new Font("SansSerif", Font.PLAIN, 10));

        textoRodape.setForeground(
                COR_TEXTO_SECUNDARIO);

        painel.add(btnSair, BorderLayout.CENTER);

        painel.add(textoRodape, BorderLayout.SOUTH);

        return painel;
    }

    /**
     * Habilita ou desabilita os botões do menu.
     *
     * @param habilitado estado dos botões
     */
    public void definirOpcoesHabilitadas(
            boolean habilitado
    ) {
        for (Component componente :
                painelOpcoes.getComponents()) {

            if (componente instanceof JButton) {
                componente.setEnabled(habilitado);
            }
        }

        btnSair.setEnabled(habilitado);
    }
}
