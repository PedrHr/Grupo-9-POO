
package View;

import javax.swing.*;
import java.awt.*;

/**
 * Centraliza a criação de componentes gráficos
 * reutilizáveis nas interfaces do SystemBank.
 */
public final class ComponentesVisuais {

    private ComponentesVisuais() {
    }

    /**
     * Cria o logo do SystemBank.
     *
     * @param tamanhoFonte tamanho da fonte do logo
     * @return componente com a identidade visual do banco
     */
    public static JLabel criarLogo(int tamanhoFonte) {
        JLabel logo = new JLabel(
                "<html>System<span style='color:#60A5FA'>"
                        + "Bank</span></html>");

        logo.setFont(
                new Font("SansSerif", Font.BOLD, tamanhoFonte));

        logo.setForeground(TemaVisual.BRANCO);

        return logo;
    }

    /**
     * Cria um cartão para apresentar informações.
     *
     * @param titulo descrição da informação
     * @param valor componente que apresenta o valor
     * @param tamanhoFonte tamanho da fonte do valor
     * @param corValor cor utilizada no valor
     * @return painel contendo o cartão
     */
    public static JPanel criarCartaoInformacao(
            String titulo,
            JLabel valor,
            int tamanhoFonte,
            Color corValor
    ) {
        JPanel painel = new JPanel(
                new BorderLayout(0, 12));

        painel.setBackground(TemaVisual.BRANCO);

        painel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                TemaVisual.BORDA),
                        BorderFactory.createEmptyBorder(
                                20, 20, 20, 20)));

        JLabel rotulo = new JLabel(titulo);

        rotulo.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        valor.setFont(
                new Font("SansSerif", Font.BOLD, tamanhoFonte));

        valor.setForeground(corValor);

        painel.add(rotulo, BorderLayout.NORTH);
        painel.add(valor, BorderLayout.CENTER);

        return painel;
    }

    /**
     * Cria o cartão principal de saldo.
     *
     * @param saldo componente que apresenta o saldo
     * @param numeroConta componente com o número da conta
     * @return cartão de saldo bancário
     */
    public static JPanel criarCartaoSaldo(
            JLabel saldo,
            JLabel numeroConta
    ) {
        JPanel painel = new JPanel(
                new BorderLayout(0, 12));

        painel.setBackground(TemaVisual.PRIMARIA);

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        25, 25, 25, 25));

        Color corSecundaria = new Color(219, 234, 254);

        JLabel titulo = new JLabel("Saldo atual");

        titulo.setFont(TemaVisual.FONTE_PADRAO);
        titulo.setForeground(corSecundaria);

        saldo.setFont(
                new Font("SansSerif", Font.BOLD, 42));

        saldo.setForeground(TemaVisual.BRANCO);

        numeroConta.setFont(TemaVisual.FONTE_PADRAO);
        numeroConta.setForeground(corSecundaria);

        painel.add(titulo, BorderLayout.NORTH);
        painel.add(saldo, BorderLayout.CENTER);
        painel.add(numeroConta, BorderLayout.SOUTH);

        return painel;
    }

    /**
     * Cria um botão de acesso rápido.
     *
     * @param simbolo símbolo apresentado no botão
     * @param texto descrição da operação
     * @param acao operação executada ao clicar
     * @return botão configurado
     */
    public static JButton criarAtalho(
            String simbolo,
            String texto,
            Runnable acao
    ) {
        JButton botao = new JButton(
                "<html><center>"
                        + "<span style='font-size:25pt;color:#2563EB;'>"
                        + simbolo
                        + "</span><br><br>"
                        + texto
                        + "</center></html>");

        TemaVisual.estilizarBotaoSecundario(botao);

        botao.setForeground(TemaVisual.TEXTO);

        botao.setPreferredSize(
                new Dimension(120, 110));

        botao.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                TemaVisual.BORDA),
                        BorderFactory.createEmptyBorder(
                                15, 8, 15, 8)));

        botao.addActionListener(e -> acao.run());

        return botao;
    }

    /**
     * Adiciona uma seção em uma nova linha do painel.
     *
     * @param painel painel que recebe o componente
     * @param componente componente a ser adicionado
     * @param gbc configuração do GridBagLayout
     * @param margemInferior espaço abaixo do componente
     */
    public static void adicionarSecao(
            JPanel painel,
            JComponent componente,
            GridBagConstraints gbc,
            int margemInferior
    ) {
        gbc.insets = new Insets(
                0, 0, margemInferior, 0);

        painel.add(componente, gbc);

        gbc.gridy++;
    }
}
