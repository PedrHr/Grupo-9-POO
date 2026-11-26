
package View;

import Controller.ClienteController;
import Controller.ContaCorrenteController;
import Controller.ContaPoupancaController;
import Controller.TransacaoController;
import Model.Cliente;
import Model.Conta;
import Model.ContaCorrente;
import Model.ContaPoupanca;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.ExecutionException;

/**
 * Interface de autenticação dos clientes do SystemBank.
 * Responsável pela apresentação do formulário de login
 * e pelo direcionamento para a conta bancária.
 */
public class PanelLogin extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient ClienteController clienteController;
    private final transient ContaCorrenteController contaCorrenteController;
    private final transient ContaPoupancaController contaPoupancaController;
    private final transient TransacaoController transacaoController;

    private JTextField email;
    private JPasswordField senha;

    private JLabel erroEmail;
    private JLabel erroSenha;
    private JLabel mensagemLogin;

    private JButton btnEntrar;
    private JButton btnRegistro;

    /**
     * Inicializa a interface de login.
     *
     * @param clienteController controller de clientes
     * @param contaCorrenteController controller de contas correntes
     * @param contaPoupancaController controller de poupança
     * @param transacaoController controller de transações
     */
    @SuppressWarnings("this-escape")
    public PanelLogin(
            ClienteController clienteController,
            ContaCorrenteController contaCorrenteController,
            ContaPoupancaController contaPoupancaController,
            TransacaoController transacaoController
    ) {
        super("SystemBank | Login");

        this.clienteController = clienteController;
        this.contaCorrenteController = contaCorrenteController;
        this.contaPoupancaController = contaPoupancaController;
        this.transacaoController = transacaoController;

        configurarJanela();
        montarInterface();

        getRootPane().setDefaultButton(btnEntrar);

        setLocationRelativeTo(null);
        setVisible(true);

        email.requestFocusInWindow();
    }

    // Configura as propriedades da janela.
    private void configurarJanela() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 620);
        setMinimumSize(new Dimension(860, 560));
        setResizable(true);
    }

    // Organiza os dois lados da tela.
    private void montarInterface() {
        JPanel painelPrincipal = new JPanel(new BorderLayout());

        painelPrincipal.add(criarPainelIdentidade(),
                BorderLayout.WEST);

        painelPrincipal.add(criarPainelFormulario(),
                BorderLayout.CENTER);

        setContentPane(painelPrincipal);
    }

    // Cria o painel esquerdo com a identidade do banco.
    private JPanel criarPainelIdentidade() {
        JPanel painel = new JPanel(new BorderLayout());

        painel.setBackground(TemaVisual.AZUL_ESCURO);
        painel.setPreferredSize(new Dimension(380, 0));

        painel.setBorder(BorderFactory.createEmptyBorder(
                40, 35, 30, 35));

        JLabel logo = new JLabel(
                "<html>System<span style='color:#60A5FA'>"
                        + "Bank</span></html>");

        logo.setFont(new Font("SansSerif", Font.BOLD, 36));
        logo.setForeground(TemaVisual.BRANCO);

        painel.add(logo, BorderLayout.NORTH);

        JPanel apresentacao = new JPanel(new GridBagLayout());
        apresentacao.setOpaque(false);

        JLabel texto = new JLabel(
                "<html>"
                        + "<span style='font-size:23pt;color:white;'>"
                        + "<b>Seu banco.</b></span><br>"
                        + "<span style='font-size:20pt;color:#60A5FA;'>"
                        + "<b>Suas possibilidades.</b></span>"
                        + "<br><br>"
                        + "<span style='font-size:11pt;color:#CBD5E1;'>"
                        + "Gerencie suas finanças com<br>"
                        + "praticidade e segurança."
                        + "</span></html>"
        );

        texto.setFont(TemaVisual.FONTE_PADRAO);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.weightx = 1;
        gbc.anchor = GridBagConstraints.WEST;

        apresentacao.add(texto, gbc);

        painel.add(apresentacao, BorderLayout.CENTER);

        JLabel rodape = new JLabel("SYSTEMBANK • GRUPO 9");
        rodape.setFont(new Font("SansSerif", Font.PLAIN, 11));
        rodape.setForeground(new Color(148, 163, 184));

        painel.add(rodape, BorderLayout.SOUTH);

        return painel;
    }

    // Cria o formulário de autenticação.
    private JPanel criarPainelFormulario() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(TemaVisual.BRANCO);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(TemaVisual.BRANCO);

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Título
        JLabel titulo = new JLabel("Bem-vindo de volta!");
        titulo.setFont(TemaVisual.FONTE_TITULO);
        titulo.setForeground(TemaVisual.TEXTO);

        adicionarLinha(formulario, titulo, gbc, 0, 5);

        // Subtítulo
        JLabel subtitulo = new JLabel(
                "Acesse sua conta para continuar.");

        subtitulo.setForeground(TemaVisual.TEXTO_SECUNDARIO);

        adicionarLinha(formulario, subtitulo, gbc, 0, 25);

        // Campo de e-mail
        JLabel labelEmail = criarRotulo("E-mail");

        email = new JTextField(24);
        TemaVisual.estilizarCampo(email);

        labelEmail.setLabelFor(email);
        labelEmail.setDisplayedMnemonic('E');

        erroEmail = criarLabelErro();

        adicionarLinha(formulario, labelEmail, gbc, 0, 6);
        adicionarLinha(formulario, email, gbc, 0, 3);
        adicionarLinha(formulario, erroEmail, gbc, 0, 12);

        // Campo de senha
        JLabel labelSenha = criarRotulo("Senha");

        senha = new JPasswordField(24);
        TemaVisual.estilizarCampo(senha);

        labelSenha.setLabelFor(senha);
        labelSenha.setDisplayedMnemonic('S');

        erroSenha = criarLabelErro();

        adicionarLinha(formulario, labelSenha, gbc, 0, 6);
        adicionarLinha(formulario, criarPainelSenha(), gbc, 0, 3);
        adicionarLinha(formulario, erroSenha, gbc, 0, 4);

        // Feedback da autenticação
        mensagemLogin = criarLabelErro();

        adicionarLinha(formulario, mensagemLogin, gbc, 0, 12);

        // Botão de login
        btnEntrar = new JButton("Entrar na minha conta");

        TemaVisual.estilizarBotaoPrincipal(btnEntrar);

        btnEntrar.addActionListener(e -> realizarLogin());

        adicionarLinha(formulario, btnEntrar, gbc, 0, 20);

        // Registro
        JLabel textoRegistro = new JLabel(
                "Ainda não tem conta?",
                SwingConstants.CENTER);

        textoRegistro.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        adicionarLinha(formulario, textoRegistro, gbc, 0, 2);

        btnRegistro = criarBotaoLink("Criar minha conta");

        btnRegistro.addActionListener(e -> abrirRegistro());

        adicionarLinha(formulario, btnRegistro, gbc, 0, 12);

        // Botão de saída
        JButton btnSair = criarBotaoLink("Sair do sistema");
        btnSair.setForeground(TemaVisual.TEXTO_SECUNDARIO);

        btnSair.addActionListener(e -> System.exit(0));

        adicionarLinha(formulario, btnSair, gbc, 0, 0);

        // Centraliza o formulário na área branca.
        GridBagConstraints externo = new GridBagConstraints();

        externo.weightx = 1;
        externo.fill = GridBagConstraints.HORIZONTAL;
        externo.insets = new Insets(25, 40, 25, 40);

        painel.add(formulario, externo);

        return painel;
    }

    // Agrupa a senha e o botão de visibilidade.
    private JPanel criarPainelSenha() {
        JPanel painel = new JPanel(new BorderLayout(6, 0));
        painel.setOpaque(false);

        char echoCharPadrao = senha.getEchoChar();

        JButton btnMostrar = new JButton("Mostrar");

        TemaVisual.estilizarBotaoSecundario(btnMostrar);

        btnMostrar.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        btnMostrar.setToolTipText("Mostrar ou ocultar senha");

        btnMostrar.addActionListener(e -> {
            boolean senhaOculta = senha.getEchoChar() != 0;

            if (senhaOculta) {
                senha.setEchoChar((char) 0);
                btnMostrar.setText("Ocultar");
            } else {
                senha.setEchoChar(echoCharPadrao);
                btnMostrar.setText("Mostrar");
            }
        });

        painel.add(senha, BorderLayout.CENTER);
        painel.add(btnMostrar, BorderLayout.EAST);

        return painel;
    }

    // Cria os rótulos dos campos.
    private JLabel criarRotulo(String texto) {
        JLabel label = new JLabel(texto);

        label.setFont(TemaVisual.FONTE_BOTAO);
        label.setForeground(TemaVisual.TEXTO);

        return label;
    }

    // Cria um botão com aparência de link.
    private JButton criarBotaoLink(String texto) {
        JButton botao = new JButton(texto);

        botao.setFont(TemaVisual.FONTE_BOTAO);
        botao.setForeground(TemaVisual.PRIMARIA);
        botao.setContentAreaFilled(false);
        botao.setBorderPainted(false);
        botao.setFocusPainted(true);
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botao.setMargin(new Insets(4, 8, 4, 8));

        return botao;
    }

    // Adiciona um componente em uma nova linha.
    private void adicionarLinha(
            JPanel painel,
            JComponent componente,
            GridBagConstraints gbc,
            int margemSuperior,
            int margemInferior
    ) {
        gbc.insets = new Insets(
                margemSuperior, 0, margemInferior, 0);

        painel.add(componente, gbc);
        gbc.gridy++;
    }

    // Cria os avisos de erro.
    private JLabel criarLabelErro() {
        JLabel label = new JLabel(" ");

        label.setForeground(TemaVisual.ERRO);
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));

        return label;
    }

    // Limpa as mensagens anteriores.
    private void limparErros() {
        erroEmail.setText(" ");
        erroSenha.setText(" ");
        mensagemLogin.setText(" ");
    }

    // Verifica o preenchimento dos campos.
    private boolean validarCampos(
            String emailLogin, String senhaLogin
    ) {
        boolean valido = true;

        if (emailLogin.isEmpty()) {
            erroEmail.setText(
                    MensagensValidacao.campoObrigatorio("e-mail"));
            email.requestFocusInWindow();
            valido = false;
        }

        if (senhaLogin.isEmpty()) {
            erroSenha.setText(
                    MensagensValidacao.campoObrigatorio("senha"));

            if (valido) {
                senha.requestFocusInWindow();
            }

            valido = false;
        }

        return valido;
    }

    // Realiza a autenticação sem bloquear a interface.
    private void realizarLogin() {
        limparErros();

        String emailLogin = email.getText().trim();
        String senhaLogin = new String(
                senha.getPassword()).trim();

        if (!validarCampos(emailLogin, senhaLogin)) {
            return;
        }

        definirCarregamento(true);

        SwingWorker<Conta, Void> worker =
                new SwingWorker<Conta, Void>() {

                    private Cliente cliente;

                    @Override
                    protected Conta doInBackground() {
                        cliente = clienteController.buscarCliente(
                                emailLogin, senhaLogin);

                        if (cliente == null) {
                            return null;
                        }

                        return contaCorrenteController
                                .buscarContaCliente(cliente);
                    }

                    @Override
                    protected void done() {
                        try {
                            Conta conta = get();

                            if (cliente == null) {
                                mensagemLogin.setText(
                                        MensagensValidacao.credenciaisInvalidas());
                                return;
                            }

                            if (conta == null) {
                                mensagemLogin.setText(
                                        "Nenhuma conta foi localizada.");
                                return;
                            }

                            abrirConta(cliente, conta);

                        } catch (InterruptedException ex) {
                            Thread.currentThread().interrupt();

                            mensagemLogin.setText(
                                    "A autenticação foi interrompida.");

                        } catch (ExecutionException ex) {
                            Throwable causa = ex.getCause();

                            RuntimeException erro =
                                    causa instanceof RuntimeException
                                            ? (RuntimeException) causa
                                            : new RuntimeException(causa);

                            DialogoErro.exibir(
                                    PanelLogin.this,
                                    "realizar o login",
                                    erro);

                        } catch (RuntimeException ex) {
                            DialogoErro.exibir(
                                    PanelLogin.this,
                                    "realizar o login",
                                    ex);

                        } finally {
                            definirCarregamento(false);
                        }
                    }
                };

        worker.execute();
    }

    // Atualiza a interface durante a autenticação.
    private void definirCarregamento(boolean carregando) {
        btnEntrar.setEnabled(!carregando);
        btnRegistro.setEnabled(!carregando);

        email.setEnabled(!carregando);
        senha.setEnabled(!carregando);

        btnEntrar.setText(carregando
                ? "Entrando..."
                : "Entrar na minha conta");

        setCursor(Cursor.getPredefinedCursor(
                carregando
                        ? Cursor.WAIT_CURSOR
                        : Cursor.DEFAULT_CURSOR
        ));
    }

    // Direciona o cliente para sua respectiva conta.
    private void abrirConta(Cliente cliente, Conta conta) {

        if (conta.getTipoConta() == Conta.TipoConta.CORRENTE) {

            PanelConta.exibir(
                    cliente,
                    (ContaCorrente) conta,
                    contaCorrenteController,
                    transacaoController
            );

            dispose();

        } else if (conta.getTipoConta()
                == Conta.TipoConta.POUPANCA) {

            PanelPoupanca.exibir(
                    cliente,
                    (ContaPoupanca) conta,
                    contaPoupancaController
            );

            dispose();

        } else {
            mensagemLogin.setText("Tipo de conta inválido.");
        }
    }

    // Abre a tela de cadastro.
    private void abrirRegistro() {
        new PanelRegistro(
                clienteController,
                contaCorrenteController,
                contaPoupancaController,
                transacaoController
        );

        dispose();
    }

    /**
     * Inicia a aplicação bancária.
     *
     * @param args argumentos de inicialização
     */
    public static void main(String[] args) {
        Main.BancoApplication.main(args);
    }
}
