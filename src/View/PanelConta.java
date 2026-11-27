
package View;

import Controller.ContaCorrenteController;
import Controller.TransacaoController;
import Model.Cliente;
import Model.Conta;
import Model.ContaCorrente;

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
 * e das operações da conta corrente.
 */
public class PanelConta extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient Cliente cliente;
    private final transient Runnable acaoAoSair;
    private boolean sessaoEncerrada;
    private final transient ContaCorrenteController contaController;
    private final transient TransacaoController transacaoController;

    private transient ContaCorrente contaCorrente;

    /** Rótulo de saldo. */
    private JLabel labelSaldo;
    /** Rótulo de limite. */
    private JLabel labelLimite;
    /** Rótulo de chave. */
    private JLabel labelChave;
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

    private PanelConta(
            Cliente cliente,
            ContaCorrente contaCorrente,
            ContaCorrenteController contaController,
            TransacaoController transacaoController,
            Runnable acaoAoSair
    ) {
        super("SystemBank | Conta corrente");

        this.cliente = cliente;
        this.contaCorrente = contaCorrente;
        this.contaController = contaController;
        this.transacaoController = transacaoController;
        this.acaoAoSair = Objects.requireNonNull(acaoAoSair);

        configurarJanela();
        montarInterface();
        atualizarDadosVisuais();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    /**
     * Exibe a interface da conta corrente.
     *
     * @param cliente cliente autenticado
     * @param contaCorrente conta vinculada ao cliente
     * @param contaController controller de conta corrente
     * @param transacaoController controller de transações
     * @param acaoAoSair ação que reabre a tela de login
     */
    public static void exibir(
            Cliente cliente,
            ContaCorrente contaCorrente,
            ContaCorrenteController contaController,
            TransacaoController transacaoController,
            Runnable acaoAoSair
    ) {
        new PanelConta(
                cliente,
                contaCorrente,
                contaController,
                transacaoController,
                acaoAoSair
        );
    }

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
                "MINHA CONTA",
                "Encerrar sessão",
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

        menuLateral.adicionarOpcao(
                "Realizar transferência",
                false,
                this::abrirTransacao);

        menuLateral.adicionarOpcao(
                "Consultar extrato",
                false,
                this::abrirExtrato);

        menuLateral.adicionarOpcao(
                "Gerar chave",
                false,
                this::gerarChave);

        return menuLateral;
    }

    // Monta o conteúdo principal do dashboard.
    private JPanel criarConteudoPrincipal() {
        JPanel painel = new JPanel(new GridBagLayout());

        painel.setBackground(TemaVisual.FUNDO);

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        30, 30, 25, 30));

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        ComponentesVisuais.adicionarSecao(
                painel, criarCabecalho(), gbc, 24);

        ComponentesVisuais.adicionarSecao(painel, criarCartaoSaldo(), gbc, 20);

        ComponentesVisuais.adicionarSecao(painel, criarCartoesInformacoes(),
                gbc, 25);

        JLabel tituloOperacoes =
                new JLabel("Operações rápidas");

        tituloOperacoes.setFont(TemaVisual.FONTE_SUBTITULO);
        tituloOperacoes.setForeground(TemaVisual.TEXTO);

        ComponentesVisuais.adicionarSecao(painel, tituloOperacoes, gbc, 14);

        ComponentesVisuais.adicionarSecao(painel, criarAtalhos(), gbc, 20);

        labelStatus = new JLabel("Dados da conta atualizados.");

        labelStatus.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        ComponentesVisuais.adicionarSecao(painel, labelStatus, gbc, 0);

        gbc.weighty = 1;
        painel.add(Box.createVerticalGlue(), gbc);

        return painel;
    }

    // Cria a saudação e o botão de atualização.
    private JPanel criarCabecalho() {
        JPanel painel = new JPanel(new BorderLayout(15, 0));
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
                "Confira o resumo da sua conta corrente.");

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

    // Organiza o limite e a chave de transação.
    private JPanel criarCartoesInformacoes() {

        JPanel painel = new JPanel(
                new GridLayout(1, 2, 16, 0));

        painel.setOpaque(false);

        labelLimite = new JLabel();

        labelChave = new JLabel();

        painel.add(
                ComponentesVisuais.criarCartaoInformacao(
                        "Limite de crédito",
                        labelLimite,
                        25,
                        TemaVisual.TEXTO));

        painel.add(
                ComponentesVisuais.criarCartaoInformacao(
                        "Chave de transação",
                        labelChave,
                        18,
                        TemaVisual.TEXTO));

        return painel;
    }

    // Cria os atalhos das principais operações.
    private JPanel criarAtalhos() {

        painelAtalhos = new JPanel(
                new GridLayout(1, 4, 12, 0));

        painelAtalhos.setOpaque(false);

        painelAtalhos.add(
                ComponentesVisuais.criarAtalho(
                        "+", "Depositar",
                        () -> solicitarMovimentacao(true)));

        painelAtalhos.add(
                ComponentesVisuais.criarAtalho(
                        "−", "Sacar",
                        () -> solicitarMovimentacao(false)));

        painelAtalhos.add(
                ComponentesVisuais.criarAtalho(
                        "⇄", "Transferir",
                        this::abrirTransacao));

        painelAtalhos.add(
                ComponentesVisuais.criarAtalho(
                        "≡", "Extrato",
                        this::abrirExtrato));

        return painelAtalhos;
    }

    // Atualiza os valores apresentados na interface.
    private void atualizarDadosVisuais() {
        labelSaldo.setText(
                formatoMoeda.format(
                        contaCorrente.getSaldoAtual()));

        labelLimite.setText(
                formatoMoeda.format(
                        contaCorrente.getLimiteCredito()));

        long chave = contaCorrente.getChaveTransacao();

        labelChave.setText(chave == 0
                ? "Não cadastrada"
                : String.valueOf(chave));

        labelNumeroConta.setText(
                "Conta corrente  •  Nº "
                        + contaCorrente.getNumeroConta());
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

        JPanel painel = new JPanel(
                new BorderLayout(0, 10));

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
                            contaCorrente, valor)
                            : contaController.sacar(
                            contaCorrente, valor));

        } catch (NumberFormatException ex) {
            DialogoMensagem.aviso(
                    this,
                    "Valor inválido",
                    MensagensValidacao.valorInvalido());
        }
    }

    // Solicita a geração de uma nova chave.
    private void gerarChave() {
        if (!podeMovimentar()) {
            return;
        }

        boolean confirmar = DialogoMensagem.confirmar(
                this,
                "Gerar chave",
                "Deseja gerar uma nova chave de transação?"
        );

        if (confirmar) {
            executarOperacao(
                    "gerar a chave de transação",
                    () -> contaController
                            .adicionarChaveTransacao(
                                    contaCorrente));
        }
    }

    // Abre a janela de transferência existente.
    private void abrirTransacao() {
        if (!podeMovimentar()) {
            return;
        }

        PanelTransacao.exibir(
                this,
                contaCorrente,
                transacaoController);

        // Atualiza o saldo quando a janela é fechada.
        atualizarConta();
    }

    // Abre o extrato mantendo o dashboard disponível.
    private void abrirExtrato() {
        if (carregando) {
            return;
        }

        PanelExtrato.exibir(
                this,
                contaCorrente,
                cliente,
                transacaoController);
    }

    // Solicita uma nova consulta dos dados da conta.
    private void atualizarConta() {
        executarOperacao(
                "atualizar os dados da conta",
                () -> null);
    }

    // Executa operações sem bloquear a interface.
    private void executarOperacao(
            String descricao,
            Supplier<String> operacao
    ) {
        if (carregando) {
            return;
        }

        definirCarregamento(true);

        SwingWorker<ContaCorrente, Void> worker =
                new SwingWorker<ContaCorrente, Void>() {

                    private String mensagem;
                    private RuntimeException erroOperacao;
                    private RuntimeException erroConsulta;

                    @Override
                    protected ContaCorrente doInBackground() {
                        try {
                            mensagem = operacao.get();

                        } catch (RuntimeException ex) {
                            erroOperacao = ex;
                        }

                        // Consulta novamente, inclusive após falhas.
                        try {
                            Conta conta =
                                    contaController.buscarContaCliente(
                                            cliente);

                            if (conta instanceof ContaCorrente) {
                                return (ContaCorrente) conta;
                            }

                            throw new IllegalStateException(
                                    "Conta corrente não localizada.");

                        } catch (RuntimeException ex) {
                            erroConsulta = ex;
                            return null;
                        }
                    }

                    @Override
                    protected void done() {
                        try {
                            ContaCorrente contaAtualizada = get();

                            dadosAtualizados =
                                    contaAtualizada != null;

                            if (dadosAtualizados) {
                                contaCorrente = contaAtualizada;
                                atualizarDadosVisuais();
                            }

                            if (mensagem != null) {
                                DialogoMensagem.informacao(
                                        PanelConta.this,
                                        "Resultado da operação",
                                        mensagem);
                            }

                            if (erroOperacao != null) {
                                DialogoErro.exibir(
                                        PanelConta.this,
                                        descricao,
                                        erroOperacao);
                            }

                            if (erroConsulta != null) {
                                DialogoErro.exibir(
                                        PanelConta.this,
                                        "atualizar os dados da conta",
                                        erroConsulta);
                            }

                        } catch (InterruptedException ex) {
                            Thread.currentThread().interrupt();
                            dadosAtualizados = false;

                            DialogoErro.exibir(
                                    PanelConta.this,
                                    descricao,
                                    new RuntimeException(ex));

                        } catch (ExecutionException ex) {
                            dadosAtualizados = false;

                            DialogoErro.exibir(
                                    PanelConta.this,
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
