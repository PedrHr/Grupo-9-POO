package View;


import java.awt.*;
import java.time.LocalDateTime;
import javax.swing.*;

import Controller.TransacaoController;
import Model.Transacao;
import Model.ContaCorrente;


public class PanelTransacao extends JDialog {

    private static final long serialVersionUID = 1L;

    private JTextField txtValor;
    private JTextField txtOrigem;
    private JTextField txtDestino;
    private final transient TransacaoController transacaoController;

    // Construtor recebendo a janela pai (owner)
    @SuppressWarnings("this-escape")
    public PanelTransacao(Frame owner, ContaCorrente contaC, TransacaoController transacaoController) {
        super(owner, "Realizar Transação", true);
        this.transacaoController = java.util.Objects.requireNonNull(
                transacaoController, "O controller de transações é obrigatório."); // Modo MODAL ativado
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        // Painel Principal
        JPanel painelPrincipal = new JPanel(new BorderLayout(10, 15));
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // Painel Central com GridBagLayout (Centralizado)
        JPanel painelCentral = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(8, 0, 8, 0); // Espaçamento vertical entre os elementos

        // 1. VALOR
        JLabel labelValor = new JLabel("Valor:");
        txtValor = new JTextField(16);
        JPanel boxValor = criarBoxCampo(labelValor, txtValor);

        // 2. ORIGEM
        JLabel labelOrigem = new JLabel("Origem:");
        txtOrigem = new JTextField(String.valueOf(contaC.getNumeroConta()));
        JPanel boxOrigem = criarBoxCampo(labelOrigem, txtOrigem);


        // 3. DESTINO
        JLabel labelDestino = new JLabel("Destino:");
        txtDestino = new JTextField(16);
        JPanel boxDestino = criarBoxCampo(labelDestino, txtDestino);

        // ADICIONA OS CAMPOS AO PAINEL CENTRAL
        painelCentral.add(boxValor, gbc);
        painelCentral.add(boxOrigem, gbc);
        painelCentral.add(boxDestino, gbc);

        // BOTÕES ENVIAR E VOLTAR
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        JButton btnEnviar = new JButton("Enviar");
        JButton btnVoltar = new JButton("Voltar");

        btnEnviar.setPreferredSize(new Dimension(150, 35));
        btnVoltar.setPreferredSize(new Dimension(150, 35));

        painelBotoes.add(btnEnviar);
        painelBotoes.add(btnVoltar);

        // AÇÃO DO BOTÃO VOLTAR
        btnVoltar.addActionListener(e -> dispose());

        // AÇÃO DO BOTÃO ENVIAR
        btnEnviar.addActionListener(e -> {


            String strValor = txtValor.getText().trim();
            String strOrigem = txtOrigem.getText().trim();
            String strDestino = txtDestino.getText().trim();

            // VERIFICAÇÃO DE CAMPOS VAZIOS
            if (strValor.isEmpty() || strOrigem.isEmpty() || strDestino.isEmpty()) {
                JOptionPane.showMessageDialog(this, MensagensValidacao.camposVazios(), "Aviso", JOptionPane.WARNING_MESSAGE);
            } else {
                try {
                    double valorTransacao = Double.parseDouble(strValor);
                    int contaOrigem = Integer.parseInt(strOrigem);
                    long contaDestino = Long.parseLong(strDestino);

                    LocalDateTime dataTransacao = LocalDateTime.now();
                    Transacao transacao = new Transacao(
                            valorTransacao,
                            contaOrigem,
                            contaDestino,
                            dataTransacao
                    );

                    String resultado = transacaoController.adicionarTransacao(transacao);
                    boolean transferenciaConcluida = "Transação realizada com sucesso.".equals(resultado);

                    if (transferenciaConcluida) {
                        JOptionPane.showMessageDialog(this, transacao.gerarRelatorio());
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(
                                this,
                                resultado,
                                "Não foi possível realizar a transferência",
                                JOptionPane.WARNING_MESSAGE
                        );
                    }

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Por favor, insira números válidos nos campos de Valor, Origem e Destino.",
                            "Erro de Formatação",
                            JOptionPane.ERROR_MESSAGE
                    );
                } catch (RuntimeException ex) {
                    DialogoErro.exibir(this, "realizar a transferência", ex);
                }
            }
        });

        painelPrincipal.add(painelCentral, BorderLayout.CENTER);
        painelPrincipal.add(painelBotoes, BorderLayout.SOUTH);

        add(painelPrincipal);

        setSize(480, 520);
        setLocationRelativeTo(owner);
    }

    // Método auxiliar para criar campos centralizados na vertical
    private JPanel criarBoxCampo(JLabel label, JComponent campo) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        campo.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(campo);

        return panel;
    }

    // Método estático para ser chamado na panelConta
    public static void exibir(JFrame owner, ContaCorrente contaC, TransacaoController transacaoController) {
        PanelTransacao dialog = new PanelTransacao(owner, contaC, transacaoController);
        dialog.setVisible(true);
    }

}
