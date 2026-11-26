package View;

import Controller.ClienteController;
import Controller.ContaCorrenteController;
import Controller.ContaPoupancaController;
import Controller.TransacaoController;
import Model.Cliente;
import Model.Conta;
import Model.ContaCorrente;
import Model.ContaPoupanca;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

public class PanelLogin extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient ClienteController clienteController;
    private final transient ContaCorrenteController contaCorrenteController;
    private final transient ContaPoupancaController contaPoupancaController;
    private final transient TransacaoController transacaoController;

    private JTextField email;
    private JPasswordField senha;

    //avisos de erro
    private JLabel erroEmail;
    private JLabel erroSenha;

    @SuppressWarnings("this-escape")
    public PanelLogin(
            ClienteController clienteController,
            ContaCorrenteController contaCorrenteController,
            ContaPoupancaController contaPoupancaController,
            TransacaoController transacaoController
    ) {
        super("Login");
        this.clienteController = clienteController;
        this.contaCorrenteController = contaCorrenteController;
        this.contaPoupancaController = contaPoupancaController;
        this.transacaoController = transacaoController;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        //painel principal
        JPanel painelPrincipal = new JPanel(new BorderLayout(10, 15));
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        //titulo da tela
        JLabel tituloLogin = new JLabel("LOGIN");
        tituloLogin.setFont(new Font("Arial", Font.BOLD, 24));
        tituloLogin.setForeground(new Color(20, 55, 100));
        tituloLogin.setAlignmentX(Component.CENTER_ALIGNMENT);

        //painel do centro
        JPanel painelCentral = new JPanel();
        painelCentral.setLayout(new BoxLayout(painelCentral, BoxLayout.Y_AXIS));

        //campo email
        JLabel labelEmail = new JLabel("E-mail:");
        labelEmail.setAlignmentX(Component.CENTER_ALIGNMENT);
        email = new JTextField(20);
        email.setMaximumSize(new Dimension(160, 30));
        erroEmail = criarLabelErro();
        JPanel boxEmail = criarBoxCampo(labelEmail, email, erroEmail);

        //campo senha
        JLabel labelSenha = new JLabel("Senha:");
        labelSenha.setAlignmentX(Component.CENTER_ALIGNMENT);
        senha = new JPasswordField(16);
        senha.setMaximumSize(new Dimension(300, 30));

        char echoCharPadrao = senha.getEchoChar();
        JToggleButton btnMostrarSenha = new JToggleButton("👁");
        btnMostrarSenha.setToolTipText("Mostrar/Ocultar Senha");
        btnMostrarSenha.setFocusable(false);
        btnMostrarSenha.setMargin(new Insets(2, 5, 2, 5));

        btnMostrarSenha.addActionListener(e -> {
            if (btnMostrarSenha.isSelected()) {
                senha.setEchoChar((char) 0);
            } else {
                senha.setEchoChar(echoCharPadrao);
            }
        });

        JPanel painelSenhaInput = new JPanel(new BorderLayout(5, 0));
        painelSenhaInput.setMaximumSize(new Dimension(160, 30));
        painelSenhaInput.add(senha, BorderLayout.CENTER);
        painelSenhaInput.add(btnMostrarSenha, BorderLayout.EAST);

        erroSenha = criarLabelErro();
        JPanel boxSenha = criarBoxCampo(labelSenha, painelSenhaInput, erroSenha);

        //link de registro
        JLabel lblRegistro = new JLabel("<html><u>Não tem conta? Crie a sua aqui.</u></html>", SwingConstants.CENTER);
        lblRegistro.setForeground(new Color(0, 102, 204));
        lblRegistro.setCursor(new Cursor(Cursor.HAND_CURSOR));

        lblRegistro.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
                //abre tela de registro
                new PanelRegistro(
                        clienteController,
                        contaCorrenteController,
                        contaPoupancaController,
                        transacaoController
                );
            }
        });


        //espaçadores e organizacao dos campos
        painelCentral.add(Box.createVerticalGlue());
        painelCentral.add(tituloLogin);
        painelCentral.add(Box.createRigidArea(new Dimension(0, 20)));
        painelCentral.add(boxEmail);
        painelCentral.add(Box.createRigidArea(new Dimension(0, 10)));
        painelCentral.add(boxSenha);
        painelCentral.add(Box.createVerticalGlue());

        //botoes
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        JButton btnEntrar = new JButton("Entrar");
        JButton btnCancelar = new JButton("Cancelar");

        btnEntrar.setPreferredSize(new Dimension(170, 35));
        btnCancelar.setPreferredSize(new Dimension(170, 35));

        painelBotoes.add(btnEntrar);
        painelBotoes.add(btnCancelar);

        //painel inferior agrupando link e botoes
        JPanel painelSul = new JPanel(new BorderLayout(0, 10));
        painelSul.add(lblRegistro, BorderLayout.NORTH);
        painelSul.add(painelBotoes, BorderLayout.SOUTH);

        // Ação do botão cancelar
        btnCancelar.addActionListener(e -> System.exit(0));

        // Ação do botão entrar
        btnEntrar.addActionListener(e -> {
            limparErros();

            String emailLogin = email.getText().trim();
            String senhaLogin = new String(senha.getPassword()).trim();

            if (emailLogin.isEmpty() || senhaLogin.isEmpty()) {
                if (emailLogin.isEmpty()) {
                    erroEmail.setText("Preencha o e-mail");
                }
                if (senhaLogin.isEmpty()) {
                    erroSenha.setText("Preencha a senha");
                }
            } else {
                try {
                    Cliente cliente = clienteController.buscarCliente(emailLogin, senhaLogin);

                    if (cliente == null) {
                        JOptionPane.showMessageDialog(null, "Senha ou e-mail incorretos.");
                        return;
                    }

                    Conta conta = contaCorrenteController.buscarContaCliente(cliente);
                    if (conta == null) {
                        JOptionPane.showMessageDialog(
                                this,
                                "Não foi possível localizar uma conta para este cliente.",
                                "Conta não encontrada",
                                JOptionPane.WARNING_MESSAGE
                        );
                    } else if (conta.getTipoConta() == Conta.TipoConta.CORRENTE) {
                        dispose();
                        PanelConta.exibir(cliente, (ContaCorrente) conta,
                                contaCorrenteController, transacaoController);
                        JOptionPane.showMessageDialog(null, "Seja bem-vindo à sua conta.");
                    } else if (conta.getTipoConta() == Conta.TipoConta.POUPANCA) {
                        setVisible(false);
                        PanelPoupanca.exibir(cliente, (ContaPoupanca) conta, contaPoupancaController);
                        JOptionPane.showMessageDialog(null, "Seja bem-vindo à sua conta.");
                    }
                } catch (RuntimeException ex) {
                    DialogoErro.exibir(this, "realizar o login", ex);
                }
            }
        });

        painelPrincipal.add(painelCentral, BorderLayout.CENTER);
        painelPrincipal.add(painelSul, BorderLayout.SOUTH);

        add(painelPrincipal);

        setSize(480, 630);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    //monta label de erro
    private JLabel criarLabelErro() {
        JLabel label = new JLabel(" ");
        label.setForeground(Color.RED);
        label.setFont(new Font("SansSerif", Font.PLAIN, 11));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    //junta componentes do campo
    private JPanel criarBoxCampo(JLabel label, JComponent campo, JLabel labelErro) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        campo.setAlignmentX(Component.CENTER_ALIGNMENT);
        labelErro.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(campo);
        panel.add(labelErro);

        return panel;
    }

    //reseta mensagens de erro
    private void limparErros() {
        erroEmail.setText(" ");
        erroSenha.setText(" ");
    }

    public static void main(String[] args) {
        Main.BancoApplication.main(args);
    }
}