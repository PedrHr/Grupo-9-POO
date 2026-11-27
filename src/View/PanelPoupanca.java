
package View;

import Controller.ContaPoupancaController;
import Model.Cliente;
import Model.Conta;
import Model.ContaPoupanca;

import javax.swing.*;
import java.util.Objects;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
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
    private final transient Runnable acaoAoSair;
    private boolean sessaoEncerrada;
    private final transient ContaPoupancaController contaController;

    private transient ContaPoupanca contaPoupanca;

    /** Rótulo de saldo. */
    private JLabel labelSaldo;
    /** Rótulo de rendimento. */
    private JLabel labelRendimento;
    /** Rótulo de numero conta. */
    private JLabel labelNumeroConta;
    /** Rótulo de status. */
    private JLabel labelStatus;

    /** Componente de navegação lateral. */
    private MenuLateral menuLateral;
    /** Agrupamento dos atalhos para operações bancárias. */
    private JPanel painelAtalhos;

    /** Botão de atualizar. */
    private JButton btnAtualizar;

    /** Indica que uma operação em segundo plano está em andamento. */
    private boolean carregando;
    /** Indica se os dados exibidos correspondem à última consulta bem-sucedida. */
    private boolean dadosAtualizados = true;

    /** Formatador utilizado na exibição de valores monetários. */
    private final NumberFormat formatoMoeda =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("pt-BR"));

    /** Formatador utilizado na exibição de percentuais. */
    private final NumberFormat formatoPercentual =
            NumberFormat.getPercentInstance(
                    Locale.forLanguageTag("pt-BR"));

    private PanelPoupanca(
            Cliente cliente,
            ContaPoupanca contaPoupanca,
            ContaPoupancaController contaController,
            Runnable acaoAoSair
    ) {
        super("SystemBank | Conta poupança");

        this.cliente = cliente;
        this.contaPoupanca = contaPoupanca;
        this.contaController = contaController;
        this.acaoAoSair = Objects.requireNonNull(acaoAoSair);

        formatoPercentual.setMinimumFractionDigits(2);
        formatoPercentual.setMaximumFractionDigits(2);

        configurarJanela();
        montarInterface();
        atualizarDadosVisuais();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    /**
     * Exibe a interface da conta poupança.
     *
     * @param cliente cliente autenticado
     * @param contaPoupanca conta vinculada ao cliente
     * @param contaController controller da conta poupança
     * @param acaoAoSair ação que reabre a tela de login
     */
    public static void exibir(
            Cliente cliente,
            ContaPoupanca contaPoupanca,
            ContaPoupancaController contaController,
            Runnable acaoAoSair
    ) {
        new PanelPoupanca(
                cliente,
                contaPoupanca,
                contaController,
                acaoAoSair
        );
    }

    // Configura as propriedades da janela.
    private void configurarJanela() {
        setSize(1150, 740);
        setMinimumSize(new Dimension(960, 650));

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                sairSistema();
            }
        });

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

        menuLateral = new MenuLateral(
                "MINHA POUPANÇA",
                this::sairSistema
        );

        menuLateral.adicionarOpcao(
                "Visão geral",
                true,
                this::atualizarConta);

        menuLateral.adicionarOpcao(
                "Depositar",
                false,
                () -> solicitarMovimentacao(true));

        menuLateral.adicionarOpcao(
                "Sacar",
                false,
                () -> solicitarMovimentacao(false));

        return menuLateral;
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

        ComponentesVisuais.adicionarSecao(
                painel, criarCabecalho(), gbc, 24);

        ComponentesVisuais.adicionarSecao(
                painel, criarCartaoSaldo(), gbc, 20);

        ComponentesVisuais.adicionarSecao(
                painel, criarCartaoRendimento(), gbc, 25);

        JLabel tituloOperacoes =
                new JLabel("Operações rápidas");

        tituloOperacoes.setFont(
                TemaVisual.FONTE_SUBTITULO);

        tituloOperacoes.setForeground(TemaVisual.TEXTO);

        ComponentesVisuais.adicionarSecao(
                painel, tituloOperacoes, gbc, 14);

        ComponentesVisuais.adicionarSecao(
                painel, criarAtalhos(), gbc, 20);

        labelStatus =
                new JLabel("Dados da conta atualizados.");

        labelStatus.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        ComponentesVisuais.adicionarSecao(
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

        labelSaldo = new JLabel();

        labelNumeroConta = new JLabel();

        return ComponentesVisuais.criarCartaoSaldo(
                labelSaldo,
                labelNumeroConta
        );
    }

    // Cria o cartão da taxa de rendimento.
    private JPanel criarCartaoRendimento() {

        labelRendimento = new JLabel();

        return ComponentesVisuais.criarCartaoInformacao(
                "Taxa de rendimento",
                labelRendimento,
                30,
                TemaVisual.SUCESSO
        );
    }

    // Cria os atalhos de depósito e saque.
    private JPanel criarAtalhos() {

        painelAtalhos = new JPanel(
                new GridLayout(1, 2, 12, 0));

        painelAtalhos.setOpaque(false);

        painelAtalhos.add(
                ComponentesVisuais.criarAtalho(
                        "+", "Depositar",
                        () -> solicitarMovimentacao(true)));

        painelAtalhos.add(
                ComponentesVisuais.criarAtalho(
                        "−", "Sacar",
                        () -> solicitarMovimentacao(false)));

        return painelAtalhos;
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
            DialogoMensagem.aviso(
                    this,
                    "Valor inválido",
                    MensagensValidacao.valorInvalido());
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
                                DialogoMensagem.informacao(
                                        PanelPoupanca.this,
                                        "Resultado da operação",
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
            DialogoMensagem.aviso(
                    this,
                    "Dados desatualizados",
                    MensagensValidacao.dadosDesatualizados());

            return false;
        }

        return true;
    }

    // Controla os componentes durante o processamento.
    private void definirCarregamento(boolean estado) {
        carregando = estado;

        btnAtualizar.setEnabled(!estado);

        menuLateral.definirOpcoesHabilitadas(!estado);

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

    }

    // Solicita confirmação antes de encerrar a sessão.
    private void sairSistema() {
        if (carregando || sessaoEncerrada) {
            return;
        }

        boolean confirmar = DialogoMensagem.confirmar(
                this,
                "Encerrar sessão",
                "Deseja realmente encerrar sua sessão?"
        );

        if (confirmar) {
            sessaoEncerrada = true;
            dispose();
            acaoAoSair.run();
        }
    }
}
