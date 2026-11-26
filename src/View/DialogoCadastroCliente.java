
package View;

import Controller.ClienteAdminController;

import Model.Administrador;
import Model.ClienteResumo;
import Model.Conta;

import Repository.RepositoryException;

import javax.swing.*;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

/**
 * Formulário responsável pelo cadastro administrativo
 * de clientes e suas respectivas contas bancárias.
 */
public final class DialogoCadastroCliente extends JDialog {

    private static final long serialVersionUID = 1L;

    private final transient Administrador administrador;

    private final transient ClienteAdminController controller;

    private JTextField campoNome;
    private JTextField campoCpf;
    private JTextField campoEndereco;
    private JTextField campoEmail;

    private JPasswordField campoSenha;
    private JPasswordField campoConfirmacao;

    private JRadioButton radioCorrente;
    private JRadioButton radioPoupanca;

    private JButton btnCadastrar;
    private JButton btnCancelar;

    private JLabel labelStatus;

    private boolean processando;
    private boolean atualizarListagem;

    private DialogoCadastroCliente(
            JFrame owner,
            Administrador administrador,
            ClienteAdminController controller
    ) {
        super(
                owner,
                "SystemBank | Cadastro administrativo",
                true
        );

        this.administrador =
                Objects.requireNonNull(administrador);

        this.controller =
                Objects.requireNonNull(controller);

        configurarJanela();
        montarInterface();

        pack();

        Dimension tela = Toolkit.getDefaultToolkit()
                .getScreenSize();

        setSize(
                Math.min(650, tela.width - 80),
                Math.min(790, tela.height - 100)
        );

        setLocationRelativeTo(owner);
    }

    /**
     * Exibe o formulário de cadastro administrativo.
     *
     * @param owner janela administrativa
     * @param administrador administrador autenticado
     * @param controller controller de gerenciamento
     * @return true caso seja necessário atualizar a listagem
     */
    public static boolean exibir(
            JFrame owner,
            Administrador administrador,
            ClienteAdminController controller
    ) {
        DialogoCadastroCliente dialogo =
                new DialogoCadastroCliente(
                        owner,
                        administrador,
                        controller
                );

        dialogo.setVisible(true);

        return dialogo.atualizarListagem;
    }

    // Configura as propriedades do diálogo.
    private void configurarJanela() {

        setDefaultCloseOperation(
                JDialog.DO_NOTHING_ON_CLOSE);

        setResizable(true);

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {

                cancelarCadastro();
            }
        });

        getRootPane().registerKeyboardAction(
                e -> cancelarCadastro(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    // Organiza as regiões principais do formulário.
    private void montarInterface() {

        JPanel painelPrincipal =
                new JPanel(new BorderLayout());

        painelPrincipal.setBackground(
                TemaVisual.FUNDO);

        painelPrincipal.add(
                criarCabecalho(),
                BorderLayout.NORTH);

        JScrollPane scroll =
                new JScrollPane(criarFormulario());

        scroll.setBorder(null);

        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        scroll.getVerticalScrollBar()
                .setUnitIncrement(16);

        painelPrincipal.add(
                scroll, BorderLayout.CENTER);

        painelPrincipal.add(
                criarRodape(),
                BorderLayout.SOUTH);

        setContentPane(painelPrincipal);

        getRootPane().setDefaultButton(
                btnCadastrar);
    }

    // Cria o cabeçalho do formulário.
    private JPanel criarCabecalho() {

        JPanel painel = new JPanel();

        painel.setLayout(
                new BoxLayout(
                        painel, BoxLayout.Y_AXIS));

        painel.setBackground(
                TemaVisual.AZUL_ESCURO);

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 30, 20, 30));

        JLabel logo =
                ComponentesVisuais.criarLogo(24);

        logo.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        JLabel titulo =
                new JLabel("Cadastrar cliente");

        titulo.setFont(TemaVisual.FONTE_TITULO);

        titulo.setForeground(TemaVisual.BRANCO);

        titulo.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        JLabel subtitulo = new JLabel(
                "Cadastre um novo cliente "
                        + "e sua conta bancária.");

        subtitulo.setFont(
                TemaVisual.FONTE_PADRAO);

        subtitulo.setForeground(
                new Color(203, 213, 225));

        subtitulo.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        painel.add(logo);

        painel.add(Box.createVerticalStrut(14));

        painel.add(titulo);

        painel.add(Box.createVerticalStrut(6));

        painel.add(subtitulo);

        return painel;
    }

    // Organiza as seções do formulário.
    private JPanel criarFormulario() {

        JPanel painel = new JPanel();

        painel.setLayout(
                new BoxLayout(
                        painel, BoxLayout.Y_AXIS));

        painel.setBackground(TemaVisual.FUNDO);

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 25, 20, 25));

        painel.add(criarDadosPessoais());

        painel.add(Box.createVerticalStrut(15));

        painel.add(criarDadosAcesso());

        painel.add(Box.createVerticalStrut(15));

        painel.add(criarTiposConta());

        painel.add(Box.createVerticalStrut(15));

        painel.add(criarResumoConta());

        return painel;
    }

    // Cria a seção de dados pessoais.
    private JPanel criarDadosPessoais() {

        JPanel painel =
                criarSecao("01 — DADOS PESSOAIS");

        campoNome = new JTextField();

        campoCpf = new JTextField();

        campoEndereco = new JTextField();

        adicionarCampo(
                painel,
                "Nome completo",
                campoNome);

        adicionarCampo(
                painel,
                "CPF",
                campoCpf);

        adicionarCampo(
                painel,
                "Endereço",
                campoEndereco);

        campoCpf.setToolTipText(
                "Informe o CPF com ou sem pontuação.");

        return painel;
    }

    // Cria a seção de dados de acesso.
    private JPanel criarDadosAcesso() {

        JPanel painel =
                criarSecao("02 — DADOS DE ACESSO");

        campoEmail = new JTextField();

        campoSenha = new JPasswordField();

        campoConfirmacao = new JPasswordField();

        adicionarCampo(
                painel,
                "E-mail",
                campoEmail);

        JPanel painelSenhas = new JPanel(
                new GridLayout(1, 2, 12, 0));

        painelSenhas.setOpaque(false);

        painelSenhas.add(
                criarCampo(
                        "Senha inicial",
                        campoSenha));

        painelSenhas.add(
                criarCampo(
                        "Confirme a senha",
                        campoConfirmacao));

        painelSenhas.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        painel.add(painelSenhas);

        return painel;
    }

    // Cria as opções de modalidade da conta.
    private JPanel criarTiposConta() {

        JPanel painel =
                criarSecao("03 — MODALIDADE DA CONTA");

        radioCorrente = new JRadioButton(
                "Conta corrente", true);

        radioPoupanca = new JRadioButton(
                "Conta poupança");

        ButtonGroup grupo = new ButtonGroup();

        grupo.add(radioCorrente);
        grupo.add(radioPoupanca);

        JPanel opcoes = new JPanel(
                new GridLayout(1, 2, 12, 0));

        opcoes.setOpaque(false);

        opcoes.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        opcoes.add(
                criarOpcaoConta(
                        radioCorrente,
                        "Movimentações bancárias"));

        opcoes.add(
                criarOpcaoConta(
                        radioPoupanca,
                        "Economia e rendimento"));

        painel.add(opcoes);

        return painel;
    }

    // Cria um cartão de seleção de conta.
    private JPanel criarOpcaoConta(
            JRadioButton radio,
            String descricao
    ) {
        JPanel painel = new JPanel();

        painel.setLayout(
                new BoxLayout(
                        painel, BoxLayout.Y_AXIS));

        painel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                TemaVisual.BORDA),
                        BorderFactory.createEmptyBorder(
                                10, 10, 10, 10)
                ));

        radio.setFont(TemaVisual.FONTE_BOTAO);

        radio.setForeground(TemaVisual.TEXTO);

        radio.setOpaque(false);

        radio.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        JLabel texto = new JLabel(descricao);

        texto.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        texto.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        texto.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        painel.add(radio);

        painel.add(Box.createVerticalStrut(5));

        painel.add(texto);

        Runnable atualizarSelecao = () -> {

            painel.setBackground(
                    radio.isSelected()
                            ? new Color(239, 246, 255)
                            : TemaVisual.BRANCO
            );
        };

        radio.addItemListener(
                e -> atualizarSelecao.run());

        atualizarSelecao.run();

        return painel;
    }

    // Apresenta o saldo inicial da nova conta.
    private JPanel criarResumoConta() {

        JPanel painel =
                new JPanel(new BorderLayout());

        painel.setBackground(
                new Color(219, 234, 254));

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 16, 15, 16));

        JLabel titulo =
                new JLabel("Saldo inicial da conta");

        titulo.setFont(TemaVisual.FONTE_PADRAO);

        titulo.setForeground(TemaVisual.TEXTO);

        JLabel valor = new JLabel("R$ 0,00");

        valor.setFont(
                TemaVisual.FONTE_SUBTITULO);

        valor.setForeground(TemaVisual.PRIMARIA);

        painel.add(titulo, BorderLayout.WEST);

        painel.add(valor, BorderLayout.EAST);

        painel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        return painel;
    }

    // Cria a estrutura visual de uma seção.
    private JPanel criarSecao(String titulo) {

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

    // Adiciona um campo à seção informada.
    private void adicionarCampo(
            JPanel painel,
            String titulo,
            JTextField campo
    ) {
        painel.add(criarCampo(titulo, campo));

        painel.add(Box.createVerticalStrut(10));
    }

    // Organiza o rótulo e o campo de entrada.
    private JPanel criarCampo(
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

    // Cria os botões e o indicador de processamento.
    private JPanel criarRodape() {

        JPanel painel =
                new JPanel(new BorderLayout(0, 10));

        painel.setBackground(TemaVisual.BRANCO);

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 25, 15, 25));

        labelStatus = new JLabel(
                "Preencha todos os campos.");

        labelStatus.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        labelStatus.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        btnCancelar = new JButton("Cancelar");

        TemaVisual.estilizarBotaoSecundario(
                btnCancelar);

        btnCancelar.addActionListener(
                e -> cancelarCadastro());

        btnCadastrar = new JButton(
                "Cadastrar cliente");

        TemaVisual.estilizarBotaoPrincipal(
                btnCadastrar);

        btnCadastrar.addActionListener(
                e -> cadastrarCliente());

        JPanel botoes = new JPanel(
                new GridLayout(1, 2, 12, 0));

        botoes.setOpaque(false);

        botoes.add(btnCancelar);

        botoes.add(btnCadastrar);

        painel.add(
                labelStatus, BorderLayout.NORTH);

        painel.add(
                botoes, BorderLayout.CENTER);

        return painel;
    }

    // Recupera e valida os dados do formulário.
    private void cadastrarCliente() {

        if (processando) {
            return;
        }

        String nome = campoNome.getText().trim();

        String cpf = campoCpf.getText().trim();

        String endereco =
                campoEndereco.getText().trim();

        String email =
                campoEmail.getText().trim();

        char[] senha = campoSenha.getPassword();

        char[] confirmacao =
                campoConfirmacao.getPassword();

        boolean senhaEncaminhada = false;

        try {

            if (nome.isBlank()
                    || cpf.isBlank()
                    || endereco.isBlank()
                    || email.isBlank()
                    || senha.length == 0
                    || confirmacao.length == 0) {

                DialogoMensagem.aviso(
                        this,
                        "Campos obrigatórios",
                        "Preencha todos os campos "
                                + "do formulário.");

                return;
            }

            if (!Arrays.equals(senha, confirmacao)) {

                DialogoMensagem.aviso(
                        this,
                        "Senhas diferentes",
                        "As senhas informadas "
                                + "não correspondem.");

                campoConfirmacao.requestFocusInWindow();

                return;
            }

            Conta.TipoConta tipoConta =
                    radioCorrente.isSelected()
                            ? Conta.TipoConta.CORRENTE
                            : Conta.TipoConta.POUPANCA;

            executarCadastro(
                    nome,
                    cpf,
                    endereco,
                    email,
                    senha,
                    tipoConta
            );

            senhaEncaminhada = true;

        } finally {

            Arrays.fill(confirmacao, '\0');

            campoSenha.setText("");

            campoConfirmacao.setText("");

            if (!senhaEncaminhada) {
                Arrays.fill(senha, '\0');
            }
        }
    }

    // Executa o cadastro sem bloquear a interface.
    private void executarCadastro(
            String nome,
            String cpf,
            String endereco,
            String email,
            char[] senha,
            Conta.TipoConta tipoConta
    ) {
        definirProcessamento(true);

        labelStatus.setText(
                "Cadastrando cliente e conta bancária...");

        SwingWorker<ClienteResumo, Void> worker =
                new SwingWorker<ClienteResumo, Void>() {

                    @Override
                    protected ClienteResumo doInBackground() {

                        try {

                            return controller.cadastrarCliente(
                                    administrador,
                                    nome,
                                    cpf,
                                    endereco,
                                    email,
                                    new String(senha),
                                    tipoConta
                            );

                        } finally {

                            Arrays.fill(senha, '\0');
                        }
                    }

                    @Override
                    protected void done() {

                        boolean fecharDialogo = false;

                        try {

                            ClienteResumo cliente = get();

                            atualizarListagem = true;

                            fecharDialogo = true;

                            DialogoMensagem.sucesso(
                                    DialogoCadastroCliente.this,
                                    "Cadastro concluído",
                                    "Cliente cadastrado com sucesso!\n\n"
                                            + "Nome: " + cliente.getNome()
                                            + "\nNúmero da conta: "
                                            + cliente.getNumeroConta()
                            );

                        } catch (InterruptedException e) {

                            Thread.currentThread().interrupt();

                            atualizarListagem = true;

                            fecharDialogo = true;

                            DialogoMensagem.aviso(
                                    DialogoCadastroCliente.this,
                                    "Cadastro não confirmado",
                                    "Não foi possível confirmar o resultado. "
                                            + "Consulte a listagem antes "
                                            + "de tentar novamente."
                            );

                        } catch (ExecutionException e) {

                            RuntimeException erro =
                                    converterExcecao(e);

                            if (erro instanceof RepositoryException
                                    && ((RepositoryException) erro)
                                    .isResultadoIndeterminado()) {

                                atualizarListagem = true;

                                fecharDialogo = true;
                            }

                            DialogoErro.exibir(
                                    DialogoCadastroCliente.this,
                                    "cadastrar o cliente",
                                    erro
                            );

                            labelStatus.setText(
                                    "Verifique os dados "
                                            + "antes de tentar novamente.");

                        } finally {

                            definirProcessamento(false);

                            if (fecharDialogo) {

                                dispose();

                            } else {

                                campoSenha.requestFocusInWindow();
                            }
                        }
                    }
                };

        worker.execute();
    }

    // Controla os campos durante o cadastro.
    private void definirProcessamento(boolean estado) {

        processando = estado;

        campoNome.setEnabled(!estado);
        campoCpf.setEnabled(!estado);
        campoEndereco.setEnabled(!estado);
        campoEmail.setEnabled(!estado);

        campoSenha.setEnabled(!estado);
        campoConfirmacao.setEnabled(!estado);

        radioCorrente.setEnabled(!estado);
        radioPoupanca.setEnabled(!estado);

        btnCadastrar.setEnabled(!estado);
        btnCancelar.setEnabled(!estado);

        setCursor(Cursor.getPredefinedCursor(
                estado
                        ? Cursor.WAIT_CURSOR
                        : Cursor.DEFAULT_CURSOR
        ));
    }

    // Recupera a exceção original do SwingWorker.
    private RuntimeException converterExcecao(
            ExecutionException erro
    ) {
        Throwable causa = erro.getCause();

        return causa instanceof RuntimeException
                ? (RuntimeException) causa
                : new RuntimeException(causa);
    }

    // Cancela o formulário quando não há operação em curso.
    private void cancelarCadastro() {

        if (processando) {
            return;
        }

        campoSenha.setText("");

        campoConfirmacao.setText("");

        dispose();
    }
}
