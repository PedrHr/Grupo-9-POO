
package View;

import Controller.ContaPoupancaController;
import Model.Cliente;
import Model.Conta;
import Model.ContaPoupanca;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.function.Supplier;

/**
 * Dashboard responsável pela apresentação dos dados
 * e das operações da conta poupança.
 */
public class PanelPoupanca extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient Cliente cliente;
    private final transient ContaPoupancaController contaController;

    private transient ContaPoupanca contaPoupanca;

    private JLabel labelSaldo;
    private JLabel labelRendimento;
    private JLabel labelNumeroConta;
    private JLabel labelStatus;

    private JPanel menuLateral;
    private JPanel painelAtalhos;

    private JButton btnAtualizar;

    private boolean carregando;
    private boolean dadosAtualizados = true;

    private final NumberFormat formatoMoeda =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("pt-BR"));

    private final NumberFormat formatoPercentual =
            NumberFormat.getPercentInstance(
                    Locale.forLanguageTag("pt-BR"));

    private PanelPoupanca(
            Cliente cliente,
            ContaPoupanca contaPoupanca,
            ContaPoupancaController contaController
    ) {
        super("SystemBank | Conta poupança");

        this.cliente = cliente;
        this.contaPoupanca = contaPoupanca;
        this.contaController = contaController;

        formatoPercentual.setMinimumFractionDigits(2);
        formatoPercentual.setMaximumFractionDigits(2);

        configurarJanela();
        montarInterface();
        atualizarDadosVisuais();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    /**
     * Exibe o dashboard da conta poupança.
     *
     * @param cliente cliente autenticado
     * @param contaPoupanca conta vinculada ao cliente
     * @param contaController controller da conta poupança
     */
    public static void exibir(
            Cliente cliente,
            ContaPoupanca contaPoupanca,
            ContaPoupancaController contaController
    ) {
        new PanelPoupanca(
                cliente,
                contaPoupanca,
                contaController
        );
    }

    // Configura as propriedades da janela.
    private void configurarJanela() {
        setSize(1150, 740);
        setMinimumSize(new Dimension(960, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
    }

    // Organiza o menu lateral e o conteúdo principal.
    private void montarInterface() {
        JPanel painelPrincipal =
                new JPanel(new BorderLayout());

        painelPrincipal.add(
                criarMenuLateral(), BorderLayout.WEST);

        JScrollPane scroll =
                new JScrollPane(criarConteudoPrincipal());

        scroll.setBorder(
                BorderFactory.createEmptyBorder());

        scroll.getVerticalScrollBar()
                .setUnitIncrement(16);

        painelPrincipal.add(scroll, BorderLayout.CENTER);

        setContentPane(painelPrincipal);
    }

    // Cria o menu lateral de navegação.
    private JPanel criarMenuLateral() {
        JPanel painel = new JPanel(new BorderLayout());

        painel.setBackground(TemaVisual.AZUL_ESCURO);
        painel.setPreferredSize(new Dimension(245, 0));

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        30, 16, 20, 16));

        JPanel identidade = new JPanel();
        identidade.setOpaque(false);

        identidade.setLayout(
                new BoxLayout(identidade, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel(
                "<html>System<span style='color:#60A5FA'>"
                        + "Bank</span></html>");

        logo.setFont(
                new Font("SansSerif", Font.BOLD, 27));

        logo.setForeground(TemaVisual.BRANCO);

        JLabel subtitulo =
                new JLabel("INTERNET BANKING");

        subtitulo.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        subtitulo.setForeground(
                new Color(148, 163, 184));

        identidade.add(logo);
        identidade.add(Box.createVerticalStrut(8));
        identidade.add(subtitulo);
        identidade.add(Box.createVerticalStrut(35));

        painel.add(identidade, BorderLayout.NORTH);

        menuLateral = new JPanel();
        menuLateral.setOpaque(false);

        menuLateral.setLayout(
                new BoxLayout(menuLateral, BoxLayout.Y_AXIS));

        JLabel tituloMenu = new JLabel("MINHA POUPANÇA");

        tituloMenu.setForeground(
                new Color(148, 163, 184));

        tituloMenu.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        menuLateral.add(tituloMenu);
        menuLateral.add(Box.createVerticalStrut(14));

        adicionarBotaoMenu(
                "Visão geral", true,
                this::atualizarConta);

        adicionarBotaoMenu(
                "Depositar", false,
                () -> solicitarMovimentacao(true));

        adicionarBotaoMenu(
                "Sacar", false,
                () -> solicitarMovimentacao(false));

        painel.add(menuLateral, BorderLayout.CENTER);

        JPanel rodape =
                new JPanel(new BorderLayout(0, 15));

        rodape.setOpaque(false);

        JButton btnSair = criarBotaoMenu(
                "Sair do sistema", false);

        btnSair.addActionListener(e -> sairSistema());

        JLabel textoRodape =
                new JLabel("SYSTEMBANK • GRUPO 9");

        textoRodape.setFont(
                new Font("SansSerif", Font.PLAIN, 10));

        textoRodape.setForeground(
                new Color(148, 163, 184));

        rodape.add(btnSair, BorderLayout.CENTER);
        rodape.add(textoRodape, BorderLayout.SOUTH);

        painel.add(rodape, BorderLayout.SOUTH);

        return painel;
    }

    // Adiciona um botão ao menu lateral.
    private void adicionarBotaoMenu(
            String texto,
            boolean destaque,
            Runnable acao
    ) {
        JButton botao = criarBotaoMenu(texto, destaque);

        botao.addActionListener(e -> acao.run());

        menuLateral.add(botao);
        menuLateral.add(Box.createVerticalStrut(8));
    }

    // Padroniza os botões do menu.
    private JButton criarBotaoMenu(
            String texto,
            boolean destaque
    ) {
        JButton botao = new JButton(texto);

        botao.setFont(TemaVisual.FONTE_BOTAO);

        botao.setForeground(destaque
                ? TemaVisual.BRANCO
                : new Color(203, 213, 225));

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

    // Monta o conteúdo principal do dashboard.
    private JPanel criarConteudoPrincipal() {
        JPanel painel = new JPanel(new GridBagLayout());

        painel.setBackground(TemaVisual.FUNDO);

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        30, 30, 25, 30));

        GridBagConstraints gbc =
                new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        adicionarSecao(
                painel, criarCabecalho(), gbc, 24);

        adicionarSecao(
                painel, criarCartaoSaldo(), gbc, 20);

        adicionarSecao(
                painel, criarCartaoRendimento(), gbc, 25);

        JLabel tituloOperacoes =
                new JLabel("Operações rápidas");

        tituloOperacoes.setFont(
                TemaVisual.FONTE_SUBTITULO);

        tituloOperacoes.setForeground(TemaVisual.TEXTO);

        adicionarSecao(
                painel, tituloOperacoes, gbc, 14);

        adicionarSecao(
                painel, criarAtalhos(), gbc, 20);

        labelStatus =
                new JLabel("Dados da conta atualizados.");

        labelStatus.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        adicionarSecao(
                painel, labelStatus, gbc, 0);

        gbc.weighty = 1;

        painel.add(Box.createVerticalGlue(), gbc);

        return painel;
    }

    // Cria a saudação e o botão de atualização.
    private JPanel criarCabecalho() {
        JPanel painel =
                new JPanel(new BorderLayout(15, 0));

        painel.setOpaque(false);

        JPanel textos = new JPanel();
        textos.setOpaque(false);

        textos.setLayout(
                new BoxLayout(textos, BoxLayout.Y_AXIS));

        String primeiroNome =
                cliente.getNome().trim().split("\\s+")[0];

        JLabel titulo =
                new JLabel("Olá, " + primeiroNome + "!");

        titulo.setFont(TemaVisual.FONTE_TITULO);
        titulo.setForeground(TemaVisual.TEXTO);

        JLabel subtitulo = new JLabel(
                "Acompanhe sua conta poupança.");

        subtitulo.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        textos.add(titulo);
        textos.add(Box.createVerticalStrut(6));
        textos.add(subtitulo);

        btnAtualizar = new JButton("Atualizar dados");

        TemaVisual.estilizarBotaoSecundario(btnAtualizar);

        btnAtualizar.addActionListener(
                e -> atualizarConta());

        JPanel acoes = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0));

        acoes.setOpaque(false);
        acoes.add(btnAtualizar);

        painel.add(textos, BorderLayout.CENTER);
        painel.add(acoes, BorderLayout.EAST);

        return painel;
    }

    // Cria o cartão de saldo em destaque.
    private JPanel criarCartaoSaldo() {
        JPanel painel =
                new JPanel(new BorderLayout(0, 12));

        painel.setBackground(TemaVisual.PRIMARIA);

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        25, 25, 25, 25));

        JLabel titulo = new JLabel("Saldo atual");

        titulo.setFont(TemaVisual.FONTE_PADRAO);
        titulo.setForeground(new Color(219, 234, 254));

        labelSaldo = new JLabel();

        labelSaldo.setFont(
                new Font("SansSerif", Font.BOLD, 42));

        labelSaldo.setForeground(TemaVisual.BRANCO);

        labelNumeroConta = new JLabel();

        labelNumeroConta.setFont(
                TemaVisual.FONTE_PADRAO);

        labelNumeroConta.setForeground(
                new Color(219, 234, 254));

        painel.add(titulo, BorderLayout.NORTH);
        painel.add(labelSaldo, BorderLayout.CENTER);
        painel.add(labelNumeroConta, BorderLayout.SOUTH);

        return painel;
    }

    // Cria o cartão da taxa de rendimento.
    private JPanel criarCartaoRendimento() {
        JPanel painel =
                new JPanel(new BorderLayout(0, 12));

        painel.setBackground(TemaVisual.BRANCO);

        painel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                TemaVisual.BORDA),
                        BorderFactory.createEmptyBorder(
                                20, 20, 20, 20)));

        JLabel titulo =
                new JLabel("Taxa de rendimento");

        titulo.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        labelRendimento = new JLabel();

        labelRendimento.setFont(
                new Font("SansSerif", Font.BOLD, 30));

        labelRendimento.setForeground(
                TemaVisual.SUCESSO);

        painel.add(titulo, BorderLayout.NORTH);
        painel.add(labelRendimento, BorderLayout.CENTER);

        return painel;
    }

    // Cria os atalhos de depósito e saque.
    private JPanel criarAtalhos() {
        painelAtalhos = new JPanel(
                new GridLayout(1, 2, 12, 0));

        painelAtalhos.setOpaque(false);

        painelAtalhos.add(criarAtalho(
                "+", "Depositar",
                () -> solicitarMovimentacao(true)));

        painelAtalhos.add(criarAtalho(
                "−", "Sacar",
                () -> solicitarMovimentacao(false)));

        return painelAtalhos;
    }

    // Cria um botão de acesso rápido.
    private JButton criarAtalho(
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

    // Adiciona uma seção ao dashboard.
    private void adicionarSecao(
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

    // Atualiza os valores apresentados na interface.
    private void atualizarDadosVisuais() {
        labelSaldo.setText(
                formatoMoeda.format(
                        contaPoupanca.getSaldoAtual()));

        labelRendimento.setText(
                formatoPercentual.format(
                        contaPoupanca.getTaxaRendimento()));

        labelNumeroConta.setText(
                "Conta poupança  •  Nº "
                        + contaPoupanca.getNumeroConta());
    }

    // Solicita o valor de depósito ou saque.
    private void solicitarMovimentacao(boolean deposito) {
        if (!podeMovimentar()) {
            return;
        }

        String titulo = deposito
                ? "Realizar depósito"
                : "Realizar saque";

        JTextField campoValor = new JTextField(15);

        TemaVisual.estilizarCampo(campoValor);

        JPanel painel =
                new JPanel(new BorderLayout(0, 10));

        painel.add(
                new JLabel("Informe o valor em reais (R$):"),
                BorderLayout.NORTH);

        painel.add(campoValor, BorderLayout.CENTER);

        int resposta = JOptionPane.showConfirmDialog(
                this,
                painel,
                titulo,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (resposta != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String texto = campoValor.getText().trim();

            if (!texto.matches("\\d+([.,]\\d{1,2})?")) {
                throw new NumberFormatException();
            }

            double valor = Double.parseDouble(
                    texto.replace(',', '.'));

            if (!Double.isFinite(valor) || valor <= 0) {
                throw new NumberFormatException();
            }

            executarOperacao(
                    deposito ? "realizar o depósito"
                            : "realizar o saque",
                    () -> deposito
                            ? contaController.depositar(
                            contaPoupanca, valor)
                            : contaController.sacar(
                            contaPoupanca, valor));

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Informe um valor positivo com até duas casas decimais.",
                    "Valor inválido",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    // Solicita a atualização dos dados da conta.
    private void atualizarConta() {
        executarOperacao(
                "atualizar os dados da conta",
                () -> null);
    }

    // Executa as operações sem bloquear a interface.
    private void executarOperacao(
            String descricao,
            Supplier<String> operacao
    ) {
        if (carregando) {
            return;
        }

        definirCarregamento(true);

        SwingWorker<ContaPoupanca, Void> worker =
                new SwingWorker<ContaPoupanca, Void>() {

                    private String mensagem;
                    private RuntimeException erroOperacao;
                    private RuntimeException erroConsulta;

                    @Override
                    protected ContaPoupanca doInBackground() {
                        try {
                            mensagem = operacao.get();

                        } catch (RuntimeException ex) {
                            erroOperacao = ex;
                        }

                        try {
                            Conta conta =
                                    contaController.buscarContaCliente(
                                            cliente);

                            if (conta instanceof ContaPoupanca) {
                                return (ContaPoupanca) conta;
                            }

                            throw new IllegalStateException(
                                    "Conta poupança não localizada.");

                        } catch (RuntimeException ex) {
                            erroConsulta = ex;
                            return null;
                        }
                    }

                    @Override
                    protected void done() {
                        try {
                            ContaPoupanca contaAtualizada = get();

                            dadosAtualizados =
                                    contaAtualizada != null;

                            if (dadosAtualizados) {
                                contaPoupanca = contaAtualizada;
                                atualizarDadosVisuais();
                            }

                            if (mensagem != null) {
                                JOptionPane.showMessageDialog(
                                        PanelPoupanca.this,
                                        mensagem);
                            }

                            if (erroOperacao != null) {
                                DialogoErro.exibir(
                                        PanelPoupanca.this,
                                        descricao,
                                        erroOperacao);
                            }

                            if (erroConsulta != null) {
                                DialogoErro.exibir(
                                        PanelPoupanca.this,
                                        "atualizar os dados da conta",
                                        erroConsulta);
                            }

                        } catch (InterruptedException ex) {
                            Thread.currentThread().interrupt();

                            dadosAtualizados = false;

                            DialogoErro.exibir(
                                    PanelPoupanca.this,
                                    descricao,
                                    new RuntimeException(ex));

                        } catch (ExecutionException ex) {
                            dadosAtualizados = false;

                            DialogoErro.exibir(
                                    PanelPoupanca.this,
                                    descricao,
                                    new RuntimeException(ex.getCause()));

                        } finally {
                            definirCarregamento(false);
                        }
                    }
                };

        worker.execute();
    }

    // Verifica se os dados permitem uma nova operação.
    private boolean podeMovimentar() {
        if (carregando) {
            return false;
        }

        if (!dadosAtualizados) {
            JOptionPane.showMessageDialog(
                    this,
                    "Atualize os dados antes de realizar uma operação.",
                    "Dados desatualizados",
                    JOptionPane.WARNING_MESSAGE);

            return false;
        }

        return true;
    }

    // Controla os componentes durante o processamento.
    private void definirCarregamento(boolean estado) {
        carregando = estado;

        btnAtualizar.setEnabled(!estado);

        for (Component componente :
                menuLateral.getComponents()) {

            if (componente instanceof JButton) {
                componente.setEnabled(!estado);
            }
        }

        for (Component componente :
                painelAtalhos.getComponents()) {

            componente.setEnabled(!estado);
        }

        labelStatus.setText(estado
                ? "Processando solicitação..."
                : dadosAtualizados
                  ? "Dados da conta atualizados."
                  : "Dados desatualizados. Clique em Atualizar dados.");

        labelStatus.setForeground(dadosAtualizados || estado
                ? TemaVisual.TEXTO_SECUNDARIO
                : TemaVisual.ERRO);

        setCursor(Cursor.getPredefinedCursor(
                estado
                        ? Cursor.WAIT_CURSOR
                        : Cursor.DEFAULT_CURSOR));

        setDefaultCloseOperation(estado
                ? JFrame.DO_NOTHING_ON_CLOSE
                : JFrame.EXIT_ON_CLOSE);
    }

    // Solicita confirmação antes de sair do sistema.
    private void sairSistema() {
        if (carregando) {
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente sair do sistema?",
                "Sair do SystemBank",
                JOptionPane.YES_NO_OPTION);

        if (resposta == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}
