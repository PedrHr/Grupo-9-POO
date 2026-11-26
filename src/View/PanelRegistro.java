
package View;

import Controller.ClienteController;
import Controller.ContaCorrenteController;
import Controller.ContaPoupancaController;
import Controller.TransacaoController;
import Model.Cliente;
import Model.ContaCorrente;
import Model.ContaPoupanca;
import Repository.RepositoryException;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.ExecutionException;

/**
 * Interface responsável pelo cadastro de novos clientes
 * e pela abertura de contas bancárias no SystemBank.
 */
public class PanelRegistro extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient ClienteController clienteController;
    private final transient ContaCorrenteController contaCorrenteController;
    private final transient ContaPoupancaController contaPoupancaController;
    private final transient TransacaoController transacaoController;

    private JTextField nome;
    private JTextField cpf;
    private JTextField endereco;
    private JTextField email;
    private JPasswordField senha;

    private JLabel erroNome;
    private JLabel erroCpf;
    private JLabel erroEndereco;
    private JLabel erroEmail;
    private JLabel erroSenha;

    private JRadioButton radioCorrente;
    private JRadioButton radioPoupanca;

    private JButton btnCadastrar;
    private JButton btnVoltar;
    private JButton btnMostrar;

    private boolean cadastrando;

    /**
     * Inicializa a tela de cadastro.
     *
     * @param clienteController controller de clientes
     * @param contaCorrenteController controller de contas correntes
     * @param contaPoupancaController controller de poupança
     * @param transacaoController controller de transações
     */
    @SuppressWarnings("this-escape")
    public PanelRegistro(
            ClienteController clienteController,
            ContaCorrenteController contaCorrenteController,
            ContaPoupancaController contaPoupancaController,
            TransacaoController transacaoController
    ) {
        super("SystemBank | Cadastro");

        this.clienteController = clienteController;
        this.contaCorrenteController = contaCorrenteController;
        this.contaPoupancaController = contaPoupancaController;
        this.transacaoController = transacaoController;

        configurarJanela();
        montarInterface();

        getRootPane().setDefaultButton(btnCadastrar);

        setLocationRelativeTo(null);
        setVisible(true);

        nome.requestFocusInWindow();
    }

    // Configura a janela de cadastro.
    private void configurarJanela() {
        setSize(1100, 760);
        setMinimumSize(new Dimension(900, 620));
        setResizable(true);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (!cadastrando) {
                    voltarLogin();
                }
            }
        });
    }

    // Divide a janela em identidade visual e formulário.
    private void montarInterface() {
        JPanel painelPrincipal = new JPanel(new BorderLayout());

        painelPrincipal.add(
                criarPainelIdentidade(), BorderLayout.WEST);

        JScrollPane scroll = new JScrollPane(
                criarPainelFormulario());

        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        scroll.getVerticalScrollBar().setUnitIncrement(16);

        painelPrincipal.add(scroll, BorderLayout.CENTER);

        setContentPane(painelPrincipal);
    }

    // Cria a identidade visual no lado esquerdo.
    private JPanel criarPainelIdentidade() {
        JPanel painel = new JPanel(new BorderLayout());

        painel.setBackground(TemaVisual.AZUL_ESCURO);
        painel.setPreferredSize(new Dimension(330, 0));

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
                        + "<b>Seu futuro</b></span><br>"
                        + "<span style='font-size:23pt;color:#60A5FA;'>"
                        + "<b>começa aqui.</b></span><br><br>"
                        + "<span style='font-size:11pt;color:#CBD5E1;'>"
                        + "Abra sua conta e tenha mais<br>"
                        + "controle sobre suas finanças.<br><br>"
                        + "&#10003; Cadastro simples<br><br>"
                        + "&#10003; Corrente ou poupança<br><br>"
                        + "&#10003; Praticidade no dia a dia"
                        + "</span></html>"
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.weightx = 1;
        gbc.anchor = GridBagConstraints.WEST;

        apresentacao.add(texto, gbc);

        painel.add(apresentacao, BorderLayout.CENTER);

        JLabel rodape = new JLabel("SYSTEMBANK • GRUPO 9");

        rodape.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        rodape.setForeground(new Color(148, 163, 184));

        painel.add(rodape, BorderLayout.SOUTH);

        return painel;
    }

    // Monta todas as seções do formulário.
    private JPanel criarPainelFormulario() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(TemaVisual.BRANCO);

        painel.setBorder(BorderFactory.createEmptyBorder(
                25, 35, 25, 35));

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        JLabel titulo = new JLabel("Crie sua conta");

        titulo.setFont(TemaVisual.FONTE_TITULO);
        titulo.setForeground(TemaVisual.TEXTO);

        adicionarLinha(painel, titulo, gbc, 0, 5);

        JLabel subtitulo = new JLabel(
                "Preencha seus dados para começar.");

        subtitulo.setForeground(TemaVisual.TEXTO_SECUNDARIO);

        adicionarLinha(painel, subtitulo, gbc, 0, 22);

        adicionarLinha(painel,
                criarSecao("01. Dados pessoais"),
                gbc, 0, 12);

        adicionarLinha(painel,
                criarDadosPessoais(),
                gbc, 0, 16);

        adicionarLinha(painel,
                criarSecao("02. Dados de acesso"),
                gbc, 0, 12);

        adicionarLinha(painel,
                criarDadosAcesso(),
                gbc, 0, 16);

        adicionarLinha(painel,
                criarSecao("03. Tipo de conta"),
                gbc, 0, 12);

        adicionarLinha(painel,
                criarPainelTipoConta(),
                gbc, 0, 22);

        btnCadastrar = new JButton("Criar minha conta");

        TemaVisual.estilizarBotaoPrincipal(btnCadastrar);

        btnCadastrar.addActionListener(
                e -> realizarCadastro());

        adicionarLinha(painel, btnCadastrar, gbc, 0, 12);

        btnVoltar = new JButton(
                "Já tenho conta. Voltar ao login");

        TemaVisual.estilizarBotaoSecundario(btnVoltar);

        btnVoltar.setContentAreaFilled(false);
        btnVoltar.setBorderPainted(false);

        btnVoltar.addActionListener(e -> voltarLogin());

        adicionarLinha(painel, btnVoltar, gbc, 0, 0);

        // Mantém o formulário alinhado ao topo.
        gbc.weighty = 1;
        painel.add(Box.createVerticalGlue(), gbc);

        return painel;
    }

    // Organiza nome, CPF e endereço.
    private JPanel criarDadosPessoais() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setOpaque(false);

        nome = criarCampoTexto();
        cpf = criarCampoTexto();
        endereco = criarCampoTexto();

        erroNome = criarLabelErro();
        erroCpf = criarLabelErro();
        erroEndereco = criarLabelErro();

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.65;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 8, 12);

        painel.add(
                criarGrupoCampo("Nome completo", nome, erroNome),
                gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.35;
        gbc.insets = new Insets(0, 0, 8, 0);

        painel.add(
                criarGrupoCampo("CPF", cpf, erroCpf),
                gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        gbc.insets = new Insets(0, 0, 0, 0);

        painel.add(
                criarGrupoCampo("Endereço", endereco, erroEndereco),
                gbc);

        return painel;
    }

    // Organiza e-mail e senha.
    private JPanel criarDadosAcesso() {
        JPanel painel = new JPanel(new GridLayout(1, 2, 12, 0));
        painel.setOpaque(false);

        email = criarCampoTexto();

        senha = new JPasswordField(12);
        TemaVisual.estilizarCampo(senha);

        erroEmail = criarLabelErro();
        erroSenha = criarLabelErro();

        painel.add(
                criarGrupoCampo("E-mail", email, erroEmail));

        painel.add(
                criarGrupoCampo(
                        "Senha", criarPainelSenha(), erroSenha));

        return painel;
    }

    // Adiciona a opção de mostrar e ocultar a senha.
    private JPanel criarPainelSenha() {
        JPanel painel = new JPanel(new BorderLayout(5, 0));
        painel.setOpaque(false);

        char echoCharPadrao = senha.getEchoChar();

        btnMostrar = new JButton("Mostrar");

        TemaVisual.estilizarBotaoSecundario(btnMostrar);

        btnMostrar.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        btnMostrar.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                TemaVisual.BORDA),
                        BorderFactory.createEmptyBorder(
                                8, 8, 8, 8)));

        btnMostrar.setToolTipText(
                "Mostrar ou ocultar a senha");

        btnMostrar.addActionListener(e -> {
            if (senha.getEchoChar() != 0) {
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

    // Cria as opções de conta bancária.
    private JPanel criarPainelTipoConta() {
        JPanel painel = new JPanel(new GridLayout(1, 2, 12, 0));
        painel.setOpaque(false);

        radioCorrente = new JRadioButton(
                "Conta corrente", true);

        radioPoupanca = new JRadioButton(
                "Conta poupança");

        ButtonGroup grupoConta = new ButtonGroup();

        grupoConta.add(radioCorrente);
        grupoConta.add(radioPoupanca);

        estilizarOpcaoConta(radioCorrente);
        estilizarOpcaoConta(radioPoupanca);

        radioCorrente.addItemListener(
                e -> atualizarOpcoesConta());

        radioPoupanca.addItemListener(
                e -> atualizarOpcoesConta());

        painel.add(radioCorrente);
        painel.add(radioPoupanca);

        atualizarOpcoesConta();

        return painel;
    }

    // Padroniza a aparência das opções de conta.
    private void estilizarOpcaoConta(JRadioButton radio) {
        radio.setFont(TemaVisual.FONTE_PADRAO);
        radio.setForeground(TemaVisual.TEXTO);
        radio.setOpaque(true);
        radio.setBorderPainted(true);
        radio.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // Atualiza o destaque da opção selecionada.
    private void atualizarOpcoesConta() {
        atualizarEstiloRadio(radioCorrente);
        atualizarEstiloRadio(radioPoupanca);
    }

    private void atualizarEstiloRadio(JRadioButton radio) {
        boolean selecionado = radio.isSelected();

        radio.setBackground(selecionado
                ? new Color(239, 246, 255)
                : TemaVisual.BRANCO);

        radio.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                selecionado
                                        ? TemaVisual.PRIMARIA
                                        : TemaVisual.BORDA),
                        BorderFactory.createEmptyBorder(
                                12, 12, 12, 12)));
    }

    // Cria o título e a linha divisória de uma seção.
    private JPanel criarSecao(String texto) {
        JPanel painel = new JPanel(new BorderLayout(0, 8));
        painel.setOpaque(false);

        JLabel titulo = new JLabel(texto);

        titulo.setFont(TemaVisual.FONTE_BOTAO);
        titulo.setForeground(TemaVisual.PRIMARIA);

        JSeparator separador = new JSeparator();
        separador.setForeground(TemaVisual.BORDA);

        painel.add(titulo, BorderLayout.NORTH);
        painel.add(separador, BorderLayout.SOUTH);

        return painel;
    }

    // Cria um campo de texto padronizado.
    private JTextField criarCampoTexto() {
        JTextField campo = new JTextField(12);

        TemaVisual.estilizarCampo(campo);

        return campo;
    }

    // Agrupa rótulo, campo de entrada e aviso de erro.
    private JPanel criarGrupoCampo(
            String texto,
            JComponent campo,
            JLabel erro
    ) {
        JPanel painel = new JPanel(new BorderLayout(0, 5));
        painel.setOpaque(false);

        JLabel rotulo = new JLabel(texto);

        rotulo.setFont(TemaVisual.FONTE_BOTAO);
        rotulo.setForeground(TemaVisual.TEXTO);

        if ("Senha".equals(texto)) {
            rotulo.setLabelFor(senha);
        } else {
            rotulo.setLabelFor(campo);
        }

        painel.add(rotulo, BorderLayout.NORTH);
        painel.add(campo, BorderLayout.CENTER);
        painel.add(erro, BorderLayout.SOUTH);

        return painel;
    }

    // Cria os avisos de validação.
    private JLabel criarLabelErro() {
        JLabel label = new JLabel(" ");

        label.setFont(new Font("SansSerif", Font.PLAIN, 11));
        label.setForeground(TemaVisual.ERRO);

        return label;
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

    // Remove os avisos de uma tentativa anterior.
    private void limparErros() {
        erroNome.setText(" ");
        erroCpf.setText(" ");
        erroEndereco.setText(" ");
        erroEmail.setText(" ");
        erroSenha.setText(" ");
    }

    // Preserva as validações do cadastro original.
    private boolean validarCampos(
            String nomeCliente,
            String cpfCliente,
            String enderecoCliente,
            String emailCliente,
            String senhaCliente
    ) {
        boolean valido = true;

        if (nomeCliente.isEmpty()) {
            erroNome.setText(MensagensValidacao.campoObrigatorio("nome"));
            valido = false;

        } else if (nomeCliente.matches(".*\\d.*")) {
            erroNome.setText("O nome não pode conter números.");
            valido = false;

        } else if (nomeCliente.split("\\s+").length < 2) {
            erroNome.setText("Informe nome e sobrenome.");
            valido = false;
        }

        if (cpfCliente.isEmpty()) {
            erroCpf.setText(MensagensValidacao.campoObrigatorio("CPF"));
            valido = false;

        } else if (cpfCliente.matches(".*[a-zA-Z].*")) {
            erroCpf.setText("O CPF não pode conter letras.");
            valido = false;

        } else if (cpfCliente.replaceAll(
                "[^0-9]", "").length() != 11) {

            erroCpf.setText(MensagensValidacao.cpfInvalido());
            valido = false;
        }

        if (enderecoCliente.isEmpty()) {
            erroEndereco.setText(MensagensValidacao.campoObrigatorio("endereço"));
            valido = false;
        }

        if (emailCliente.isEmpty()) {
            erroEmail.setText(MensagensValidacao.campoObrigatorio("e-mail"));
            valido = false;
        }

        if (senhaCliente.isEmpty()) {
            erroSenha.setText(MensagensValidacao.campoObrigatorio("senha"));
            valido = false;
        }

        return valido;
    }

    // Realiza o cadastro sem bloquear a janela.
    private void realizarCadastro() {
        if (cadastrando) {
            return;
        }

        limparErros();

        String nomeCliente = nome.getText().trim();
        String cpfCliente = cpf.getText().trim();
        String enderecoCliente = endereco.getText().trim();
        String emailCliente = email.getText().trim();

        String senhaCliente =
                new String(senha.getPassword()).trim();

        if (!validarCampos(
                nomeCliente,
                cpfCliente,
                enderecoCliente,
                emailCliente,
                senhaCliente)) {

            return;
        }

        boolean contaCorrente = radioCorrente.isSelected();

        definirCarregamento(true);

        SwingWorker<Void, Void> worker =
                new SwingWorker<Void, Void>() {

                    private boolean clienteCadastrado;

                    @Override
                    protected Void doInBackground() {

                        Cliente cliente = new Cliente(
                                nomeCliente,
                                cpfCliente,
                                enderecoCliente,
                                emailCliente,
                                senhaCliente
                        );

                        clienteController.inserirCliente(cliente);
                        clienteCadastrado = true;

                        criarConta(cliente, contaCorrente);

                        return null;
                    }

                    @Override
                    protected void done() {
                        boolean cadastroConcluido = false;
                        boolean impedirNovaTentativa = false;

                        try {
                            get();

                            cadastroConcluido = true;

                            DialogoMensagem.sucesso(
                                    PanelRegistro.this,
                                    "Cadastro concluído",
                                    "Sua conta foi criada com sucesso!"
                            );

                        } catch (InterruptedException ex) {
                            Thread.currentThread().interrupt();
                            impedirNovaTentativa = true;

                            DialogoErro.exibir(
                                    PanelRegistro.this,
                                    "confirmar o cadastro",
                                    new RuntimeException(ex));

                        } catch (ExecutionException ex) {
                            Throwable causa = ex.getCause();

                            RuntimeException erro =
                                    causa instanceof RuntimeException
                                            ? (RuntimeException) causa
                                            : new RuntimeException(causa);

                            impedirNovaTentativa = clienteCadastrado
                                    || (erro instanceof RepositoryException
                                    && ((RepositoryException) erro)
                                    .isResultadoIndeterminado());

                            DialogoErro.exibir(
                                    PanelRegistro.this,
                                    "realizar o cadastro",
                                    erro);

                        } finally {
                            definirCarregamento(false);

                            if (impedirNovaTentativa) {
                                btnCadastrar.setEnabled(false);
                            }
                        }

                        if (cadastroConcluido) {
                            voltarLogin();
                        }
                    }
                };

        worker.execute();
    }

    // Cria a conta vinculada ao cliente cadastrado.
    private void criarConta(
            Cliente cliente,
            boolean contaCorrente
    ) {
        try {
            if (contaCorrente) {
                ContaCorrente corrente =
                        new ContaCorrente(cliente);

                contaCorrenteController.inserirConta(corrente);

            } else {
                ContaPoupanca poupanca =
                        new ContaPoupanca(cliente);

                contaPoupancaController.inserirConta(poupanca);
            }

        } catch (RuntimeException ex) {
            boolean resultadoIndeterminado =
                    ex instanceof RepositoryException
                            && ((RepositoryException) ex)
                            .isResultadoIndeterminado();

            String mensagem = resultadoIndeterminado
                    ? "O cliente foi cadastrado, mas não foi "
                      + "possível confirmar a criação da conta. "
                      + "Consulte o cadastro antes de tentar novamente."
                    : "O cliente foi cadastrado, mas a conta não "
                      + "foi criada. Não repita o cadastro; solicite "
                      + "a conclusão da abertura da conta.";

            throw new RepositoryException(
                    mensagem,
                    ex,
                    resultadoIndeterminado);
        }
    }

    // Controla os componentes durante o cadastro.
    private void definirCarregamento(boolean carregando) {
        cadastrando = carregando;

        nome.setEnabled(!carregando);
        cpf.setEnabled(!carregando);
        endereco.setEnabled(!carregando);
        email.setEnabled(!carregando);
        senha.setEnabled(!carregando);

        radioCorrente.setEnabled(!carregando);
        radioPoupanca.setEnabled(!carregando);

        btnMostrar.setEnabled(!carregando);
        btnCadastrar.setEnabled(!carregando);
        btnVoltar.setEnabled(!carregando);

        btnCadastrar.setText(carregando
                ? "Criando sua conta..."
                : "Criar minha conta");

        setCursor(Cursor.getPredefinedCursor(
                carregando
                        ? Cursor.WAIT_CURSOR
                        : Cursor.DEFAULT_CURSOR));
    }

    // Retorna à tela de autenticação.
    private void voltarLogin() {
        if (cadastrando) {
            return;
        }

        new PanelLogin(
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
