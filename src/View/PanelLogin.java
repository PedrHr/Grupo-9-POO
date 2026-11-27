
package View;

import Controller.AdministradorController;
import Controller.ClienteAdminController;
import Controller.ClienteController;
import Controller.ContaCorrenteController;
import Controller.ContaPoupancaController;
import Controller.TransacaoController;

import Model.Administrador;
import Model.Cliente;
import Model.Conta;
import Model.ContaCorrente;
import Model.ContaPoupanca;

import javax.swing.*;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

/**
 * Interface responsável pela autenticação
 * dos clientes e administradores do SystemBank.
 */
public final class PanelLogin extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient ClienteController
            clienteController;

    private final transient ContaCorrenteController
            contaCorrenteController;

    private final transient ContaPoupancaController
            contaPoupancaController;

    private final transient TransacaoController
            transacaoController;

    private final transient AdministradorController
            administradorController;

    private final transient ClienteAdminController
            clienteAdminController;

    /** Campo de entrada de email. */
    private JTextField campoEmail;
    /** Campo de entrada de senha. */
    private JPasswordField campoSenha;

    /** Opção de seleção de cliente. */
    private JRadioButton radioCliente;
    /** Opção de seleção de administrador. */
    private JRadioButton radioAdministrador;

    /** Botão de entrar. */
    private JButton btnEntrar;
    /** Botão de registro. */
    private JButton btnRegistro;
    /** Botão de cancelar. */
    private JButton btnCancelar;

    /** Botão de mostrar senha. */
    private JToggleButton btnMostrarSenha;

    /** Rótulo de status. */
    private JLabel labelStatus;
    /** Rótulo de orientacao. */
    private JLabel labelOrientacao;

    /** Indica que uma operação em segundo plano está em andamento. */
    private boolean processando;

    /**
     * Inicializa a tela de login.
     *
     * @param clienteController controller de clientes
     * @param contaCorrenteController controller de contas correntes
     * @param contaPoupancaController controller de poupança
     * @param transacaoController controller de transações
     * @param administradorController controller de autenticação administrativa
     * @param clienteAdminController controller de gerenciamento de clientes
     */
    public PanelLogin(
            ClienteController clienteController,
            ContaCorrenteController contaCorrenteController,
            ContaPoupancaController contaPoupancaController,
            TransacaoController transacaoController,
            AdministradorController administradorController,
            ClienteAdminController clienteAdminController
    ) {
        super("SystemBank | Login");

        this.clienteController =
                Objects.requireNonNull(clienteController);

        this.contaCorrenteController =
                Objects.requireNonNull(contaCorrenteController);

        this.contaPoupancaController =
                Objects.requireNonNull(contaPoupancaController);

        this.transacaoController =
                Objects.requireNonNull(transacaoController);

        this.administradorController =
                Objects.requireNonNull(administradorController);

        this.clienteAdminController =
                Objects.requireNonNull(clienteAdminController);

        configurarJanela();
        montarInterface();
        atualizarPerfilAcesso();

        setLocationRelativeTo(null);
        setVisible(true);

        campoEmail.requestFocusInWindow();
    }

    // Configura as propriedades da janela.
    private void configurarJanela() {

        setSize(1000, 680);

        setMinimumSize(
                new Dimension(850, 620));

        setDefaultCloseOperation(
                JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {

                sairSistema();
            }
        });
    }

    // Organiza as regiões da interface.
    private void montarInterface() {

        JPanel painelPrincipal =
                new JPanel(new BorderLayout());

        painelPrincipal.setBackground(
                TemaVisual.FUNDO);

        painelPrincipal.add(
                criarPainelInstitucional(),
                BorderLayout.WEST);

        painelPrincipal.add(
                criarPainelLogin(),
                BorderLayout.CENTER);

        setContentPane(painelPrincipal);

        getRootPane().setDefaultButton(
                btnEntrar);
    }

    // Cria a região de identidade visual.
    private JPanel criarPainelInstitucional() {

        JPanel painel = new JPanel();

        painel.setLayout(
                new BoxLayout(
                        painel, BoxLayout.Y_AXIS));

        painel.setBackground(
                TemaVisual.AZUL_ESCURO);

        painel.setPreferredSize(
                new Dimension(350, 0));

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        45, 30, 35, 30));

        JLabel logo =
                ComponentesVisuais.criarLogo(32);

        logo.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        JLabel categoria =
                new JLabel("INTERNET BANKING");

        categoria.setForeground(
                new Color(148, 163, 184));

        categoria.setFont(
                TemaVisual.FONTE_BOTAO);

        categoria.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        JLabel titulo = new JLabel(
                "<html>Seu banco,<br>"
                        + "mais perto<br>de você.</html>");

        titulo.setFont(
                new Font(
                        "SansSerif", Font.BOLD, 36));

        titulo.setForeground(TemaVisual.BRANCO);

        titulo.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        JLabel descricao = new JLabel(
                "<html>Segurança e praticidade<br>"
                        + "para acessar sua conta.</html>");

        descricao.setFont(
                TemaVisual.FONTE_PADRAO);

        descricao.setForeground(
                new Color(203, 213, 225));

        descricao.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        JLabel rodape =
                new JLabel("SYSTEMBANK • GRUPO 9");

        rodape.setForeground(
                new Color(148, 163, 184));

        rodape.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        painel.add(logo);
        painel.add(Box.createVerticalStrut(8));
        painel.add(categoria);

        painel.add(Box.createVerticalGlue());

        painel.add(titulo);
        painel.add(Box.createVerticalStrut(18));
        painel.add(descricao);

        painel.add(Box.createVerticalGlue());

        painel.add(rodape);

        return painel;
    }

    // Centraliza o formulário de autenticação.
    private JPanel criarPainelLogin() {

        JPanel painel =
                new JPanel(new GridBagLayout());

        painel.setBackground(
                TemaVisual.FUNDO);

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 35, 20, 35));

        GridBagConstraints gbc =
                new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;

        gbc.weightx = 1;

        gbc.fill =
                GridBagConstraints.HORIZONTAL;

        painel.add(
                criarFormulario(), gbc);

        return painel;
    }

    // Organiza os componentes do formulário.
    private JPanel criarFormulario() {

        JPanel painel = new JPanel();

        painel.setLayout(
                new BoxLayout(
                        painel, BoxLayout.Y_AXIS));

        painel.setBackground(
                TemaVisual.BRANCO);

        painel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                TemaVisual.BORDA),
                        BorderFactory.createEmptyBorder(
                                25, 25, 25, 25)
                ));

        JLabel titulo =
                new JLabel("Acessar o sistema");

        titulo.setFont(
                TemaVisual.FONTE_TITULO);

        titulo.setForeground(TemaVisual.TEXTO);

        titulo.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        labelOrientacao = new JLabel();

        labelOrientacao.setFont(
                TemaVisual.FONTE_PADRAO);

        labelOrientacao.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        labelOrientacao.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        painel.add(titulo);

        painel.add(Box.createVerticalStrut(8));

        painel.add(labelOrientacao);

        painel.add(Box.createVerticalStrut(22));

        painel.add(criarSelecaoPerfil());

        painel.add(Box.createVerticalStrut(18));

        campoEmail = new JTextField();

        FormularioVisual.adicionarCampo(
                painel,
                "E-mail",
                campoEmail);

        painel.add(criarCampoSenha());

        painel.add(Box.createVerticalStrut(10));

        labelStatus = new JLabel(" ");

        labelStatus.setFont(
                new Font(
                        "SansSerif", Font.PLAIN, 12));

        labelStatus.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        labelStatus.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        painel.add(labelStatus);

        painel.add(Box.createVerticalStrut(12));

        painel.add(criarBotoes());

        return painel;
    }

    // Cria a seleção do perfil de acesso.
    private JPanel criarSelecaoPerfil() {

        JPanel painel = new JPanel();

        painel.setLayout(
                new BoxLayout(
                        painel, BoxLayout.Y_AXIS));

        painel.setOpaque(false);

        painel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        JLabel titulo =
                new JLabel("Tipo de acesso");

        titulo.setFont(
                TemaVisual.FONTE_BOTAO);

        titulo.setForeground(TemaVisual.TEXTO);

        titulo.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        radioCliente =
                new JRadioButton("Cliente", true);

        radioAdministrador =
                new JRadioButton("Administrador");

        ButtonGroup grupo = new ButtonGroup();

        grupo.add(radioCliente);

        grupo.add(radioAdministrador);

        JPanel opcoes = new JPanel(
                new GridLayout(1, 2, 10, 0));

        opcoes.setOpaque(false);

        opcoes.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        opcoes.add(
                criarOpcaoPerfil(radioCliente));

        opcoes.add(
                criarOpcaoPerfil(radioAdministrador));

        radioCliente.addActionListener(
                e -> atualizarPerfilAcesso());

        radioAdministrador.addActionListener(
                e -> atualizarPerfilAcesso());

        painel.add(titulo);
        painel.add(Box.createVerticalStrut(8));
        painel.add(opcoes);

        return painel;
    }

    // Padroniza visualmente uma opção de perfil.
    private JPanel criarOpcaoPerfil(
            JRadioButton radio
    ) {
        JPanel painel =
                new JPanel(new BorderLayout());

        radio.setFont(TemaVisual.FONTE_BOTAO);

        radio.setForeground(TemaVisual.TEXTO);

        radio.setOpaque(false);

        painel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                TemaVisual.BORDA),
                        BorderFactory.createEmptyBorder(
                                8, 10, 8, 10)
                ));

        painel.add(radio, BorderLayout.CENTER);

        Runnable atualizarCor = () -> {

            painel.setBackground(
                    radio.isSelected()
                            ? new Color(239, 246, 255)
                            : TemaVisual.BRANCO
            );
        };

        radio.addItemListener(
                e -> atualizarCor.run());

        atualizarCor.run();

        return painel;
    }

    // Cria o campo de senha e sua visualização.
    private JPanel criarCampoSenha() {

        JPanel painel =
                new JPanel(new BorderLayout(0, 6));

        painel.setOpaque(false);

        painel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        JLabel titulo =
                new JLabel("Senha");

        titulo.setFont(
                TemaVisual.FONTE_PADRAO);

        campoSenha =
                new JPasswordField();

        TemaVisual.estilizarCampo(campoSenha);

        titulo.setLabelFor(campoSenha);

        char caractereOriginal =
                campoSenha.getEchoChar();

        btnMostrarSenha =
                new JToggleButton("Mostrar");

        btnMostrarSenha.setFont(
                TemaVisual.FONTE_PADRAO);

        btnMostrarSenha.setToolTipText(
                "Mostrar ou ocultar a senha");

        btnMostrarSenha.addActionListener(e -> {

            boolean mostrar =
                    btnMostrarSenha.isSelected();

            campoSenha.setEchoChar(
                    mostrar
                            ? (char) 0
                            : caractereOriginal);

            btnMostrarSenha.setText(
                    mostrar
                            ? "Ocultar"
                            : "Mostrar");
        });

        JPanel entrada =
                new JPanel(new BorderLayout(8, 0));

        entrada.setOpaque(false);

        entrada.add(
                campoSenha, BorderLayout.CENTER);

        entrada.add(
                btnMostrarSenha, BorderLayout.EAST);

        entrada.setPreferredSize(
                new Dimension(100, 38));

        painel.add(
                titulo, BorderLayout.NORTH);

        painel.add(
                entrada, BorderLayout.CENTER);

        painel.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE, 70));

        return painel;
    }

    // Cria os botões de autenticação e navegação.
    private JPanel criarBotoes() {

        JPanel painel = new JPanel();

        painel.setLayout(
                new BoxLayout(
                        painel, BoxLayout.Y_AXIS));

        painel.setOpaque(false);

        painel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        btnEntrar = new JButton("Entrar");

        TemaVisual.estilizarBotaoPrincipal(
                btnEntrar);

        btnEntrar.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE, 42));

        btnEntrar.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        btnEntrar.addActionListener(
                e -> realizarLogin());

        btnRegistro =
                new JButton("Não tem conta? Cadastre-se");

        TemaVisual.estilizarBotaoSecundario(
                btnRegistro);

        btnRegistro.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE, 38));

        btnRegistro.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        btnRegistro.addActionListener(
                e -> abrirRegistro());

        btnCancelar = new JButton("Sair do sistema");

        TemaVisual.estilizarBotaoSecundario(
                btnCancelar);

        btnCancelar.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE, 38));

        btnCancelar.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        btnCancelar.addActionListener(
                e -> sairSistema());

        painel.add(btnEntrar);

        painel.add(Box.createVerticalStrut(10));

        painel.add(btnRegistro);

        painel.add(Box.createVerticalStrut(10));

        painel.add(btnCancelar);

        return painel;
    }

    // Atualiza os componentes conforme o perfil.
    private void atualizarPerfilAcesso() {

        boolean acessoAdministrativo =
                radioAdministrador.isSelected();

        btnEntrar.setText(
                acessoAdministrativo
                        ? "Acessar painel administrativo"
                        : "Entrar na minha conta");

        btnRegistro.setVisible(
                !acessoAdministrativo);

        labelOrientacao.setText(
                acessoAdministrativo
                        ? "Acesso exclusivo para administradores."
                        : "Informe seus dados para acessar sua conta.");

        campoEmail.setToolTipText(
                acessoAdministrativo
                        ? "E-mail administrativo"
                        : "E-mail do cliente");

        campoSenha.setText("");

        labelStatus.setText(" ");

        revalidate();
        repaint();
    }

    // Recupera os dados e identifica o perfil.
    private void realizarLogin() {

        if (processando) {
            return;
        }

        String email =
                campoEmail.getText().trim();

        char[] senha =
                campoSenha.getPassword();

        campoSenha.setText("");

        if (email.isBlank()
                || senha.length == 0) {

            Arrays.fill(senha, '\0');

            DialogoMensagem.aviso(
                    this,
                    "Campos obrigatórios",
                    "Informe seu e-mail e senha.");

            return;
        }

        if (radioAdministrador.isSelected()) {

            autenticarAdministrador(email, senha);

        } else {

            autenticarCliente(email, senha);
        }
    }

    // Realiza a autenticação administrativa.
    private void autenticarAdministrador(
            String email,
            char[] senha
    ) {
        definirProcessamento(true);

        SwingWorker<Administrador, Void> worker =
                new SwingWorker<Administrador, Void>() {

                    @Override
                    protected Administrador doInBackground() {

                        try {

                            return administradorController
                                    .autenticar(email, senha);

                        } finally {

                            Arrays.fill(senha, '\0');
                        }
                    }

                    @Override
                    protected void done() {

                        try {

                            Administrador administrador = get();

                            if (administrador == null) {

                                apresentarCredenciaisInvalidas();

                                return;
                            }

                            PanelAdmin.exibir(
                                    administrador,
                                    administradorController,
                                    clienteAdminController,
                                    PanelLogin.this::reabrirLogin
                            );

                            dispose();

                        } catch (InterruptedException e) {

                            Thread.currentThread().interrupt();

                            administradorController
                                    .encerrarSessao();

                            apresentarErroLogin(
                                    new RuntimeException(e));

                        } catch (ExecutionException e) {

                            administradorController
                                    .encerrarSessao();

                            apresentarErroLogin(
                                    converterExcecao(e));

                        } catch (RuntimeException e) {

                            administradorController
                                    .encerrarSessao();

                            apresentarErroLogin(e);

                        } finally {

                            definirProcessamento(false);
                        }
                    }
                };

        worker.execute();
    }

    // Realiza a autenticação do cliente comum.
    private void autenticarCliente(
            String email,
            char[] senha
    ) {
        definirProcessamento(true);

        SwingWorker<DadosLoginCliente, Void> worker =
                new SwingWorker<DadosLoginCliente, Void>() {

                    @Override
                    protected DadosLoginCliente doInBackground() {

                        try {

                            Cliente cliente =
                                    clienteController.buscarCliente(
                                            email,
                                            new String(senha)
                                    );

                            if (cliente == null) {
                                return null;
                            }

                            Conta conta =
                                    contaCorrenteController
                                            .buscarContaCliente(cliente);

                            return new DadosLoginCliente(
                                    cliente, conta);

                        } finally {

                            Arrays.fill(senha, '\0');
                        }
                    }

                    @Override
                    protected void done() {

                        try {

                            DadosLoginCliente dados = get();

                            if (dados == null) {

                                apresentarCredenciaisInvalidas();

                                return;
                            }

                            abrirContaCliente(dados);

                        } catch (InterruptedException e) {

                            Thread.currentThread().interrupt();

                            apresentarErroLogin(
                                    new RuntimeException(e));

                        } catch (ExecutionException e) {

                            apresentarErroLogin(
                                    converterExcecao(e));

                        } catch (RuntimeException e) {

                            apresentarErroLogin(e);

                        } finally {

                            definirProcessamento(false);
                        }
                    }
                };

        worker.execute();
    }

    // Direciona o cliente para sua modalidade de conta.
    private void abrirContaCliente(DadosLoginCliente dados) {
        if (dados.conta == null) {
            DialogoMensagem.aviso(
                    this,
                    "Conta não encontrada",
                    "Não foi possível localizar "
                            + "uma conta para este cliente."
            );

            return;
        }

        switch (dados.conta.getTipoConta()) {

            case CORRENTE ->
                    PanelConta.exibir(
                            dados.cliente,
                            (ContaCorrente) dados.conta,
                            contaCorrenteController,
                            transacaoController,
                            this::reabrirLogin
                    );

            case POUPANCA ->
                    PanelPoupanca.exibir(
                            dados.cliente,
                            (ContaPoupanca) dados.conta,
                            contaPoupancaController,
                            this::reabrirLogin
                    );
        }

        dispose();
    }

    // Agrupa o cliente autenticado e sua conta.
    private static final class DadosLoginCliente {

        private final Cliente cliente;

        private final Conta conta;

        private DadosLoginCliente(
                Cliente cliente,
                Conta conta
        ) {
            this.cliente = cliente;
            this.conta = conta;
        }
    }

    // Apresenta uma mensagem genérica de autenticação.
    private void apresentarCredenciaisInvalidas() {

        DialogoMensagem.aviso(
                this,
                "Acesso recusado",
                "E-mail ou senha incorretos.");
    }

    // Apresenta erros técnicos da autenticação.
    private void apresentarErroLogin(
            RuntimeException erro
    ) {
        DialogoErro.exibir(
                this,
                "realizar o login",
                erro);
    }

    // Recupera a exceção original do processamento.
    private RuntimeException converterExcecao(
            ExecutionException erro
    ) {
        Throwable causa = erro.getCause();

        return causa instanceof RuntimeException
                ? (RuntimeException) causa
                : new RuntimeException(causa);
    }

    // Controla os componentes durante a autenticação.
    private void definirProcessamento(boolean estado) {

        processando = estado;

        campoEmail.setEnabled(!estado);
        campoSenha.setEnabled(!estado);

        radioCliente.setEnabled(!estado);
        radioAdministrador.setEnabled(!estado);

        btnMostrarSenha.setEnabled(!estado);

        btnEntrar.setEnabled(!estado);
        btnRegistro.setEnabled(!estado);
        btnCancelar.setEnabled(!estado);

        labelStatus.setText(
                estado
                        ? "Autenticando. Aguarde..."
                        : " ");

        setCursor(Cursor.getPredefinedCursor(
                estado
                        ? Cursor.WAIT_CURSOR
                        : Cursor.DEFAULT_CURSOR));

        if (!estado && isShowing()) {

            campoSenha.requestFocusInWindow();
        }
    }

    // Abre o cadastro público de clientes.
    private void abrirRegistro() {

        if (processando
                || radioAdministrador.isSelected()) {

            return;
        }

        campoSenha.setText("");

        new PanelRegistro(
                clienteController,
                this::reabrirLogin
        );

        dispose();
    }

    // Reabre o login mantendo as dependências.
    private void reabrirLogin() {

        new PanelLogin(
                clienteController,
                contaCorrenteController,
                contaPoupancaController,
                transacaoController,
                administradorController,
                clienteAdminController
        );
    }

    // Encerra a aplicação quando não há operação em curso.
    private void sairSistema() {

        if (processando) {
            return;
        }

        boolean confirmado =
                DialogoMensagem.confirmar(
                        this,
                        "Sair do sistema",
                        "Deseja realmente sair do SystemBank?");

        if (confirmado) {

            campoSenha.setText("");

            administradorController.encerrarSessao();

            dispose();

            System.exit(0);
        }
    }
}
