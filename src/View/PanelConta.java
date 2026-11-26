
package View;

import Controller.ContaCorrenteController;
import Controller.TransacaoController;
import Model.Cliente;
import Model.Conta;
import Model.ContaCorrente;

import javax.swing.*;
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
    private final transient ContaCorrenteController contaController;
    private final transient TransacaoController transacaoController;

    private transient ContaCorrente contaCorrente;

    private JLabel labelSaldo;
    private JLabel labelLimite;
    private JLabel labelChave;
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

    private PanelConta(
            Cliente cliente,
            ContaCorrente contaCorrente,
            ContaCorrenteController contaController,
            TransacaoController transacaoController
    ) {
        super("SystemBank | Conta corrente");

        this.cliente = cliente;
        this.contaCorrente = contaCorrente;
        this.contaController = contaController;
        this.transacaoController = transacaoController;

        configurarJanela();
        montarInterface();
        atualizarDadosVisuais();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    /**
     * Exibe o dashboard da conta corrente.
     *
     * @param cliente cliente autenticado
     * @param contaCorrente conta vinculada ao cliente
     * @param contaController controller de conta corrente
     * @param transacaoController controller de transações
     */
    public static void exibir(
            Cliente cliente,
            ContaCorrente contaCorrente,
            ContaCorrenteController contaController,
            TransacaoController transacaoController
    ) {
        new PanelConta(
                cliente,
                contaCorrente,
                contaController,
                transacaoController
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

        logo.setFont(new Font("SansSerif", Font.BOLD, 27));
        logo.setForeground(TemaVisual.BRANCO);

        JLabel subtitulo = new JLabel("INTERNET BANKING");

        subtitulo.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        subtitulo.setForeground(new Color(148, 163, 184));

        identidade.add(logo);
        identidade.add(Box.createVerticalStrut(8));
        identidade.add(subtitulo);
        identidade.add(Box.createVerticalStrut(35));

        painel.add(identidade, BorderLayout.NORTH);

        menuLateral = new JPanel();
        menuLateral.setOpaque(false);

        menuLateral.setLayout(
                new BoxLayout(menuLateral, BoxLayout.Y_AXIS));

        JLabel tituloMenu = new JLabel("MINHA CONTA");

        tituloMenu.setForeground(new Color(148, 163, 184));

        tituloMenu.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        menuLateral.add(tituloMenu);
        menuLateral.add(Box.createVerticalStrut(14));

        adicionarBotaoMenu(
                "Visão geral", true, this::atualizarConta);

        adicionarBotaoMenu(
                "Depositar", false,
                () -> solicitarMovimentacao(true));

        adicionarBotaoMenu(
                "Sacar", false,
                () -> solicitarMovimentacao(false));

        adicionarBotaoMenu(
                "Realizar transferência", false,
                this::abrirTransacao);

        adicionarBotaoMenu(
                "Consultar extrato", false,
                this::abrirExtrato);

        adicionarBotaoMenu(
                "Gerar chave", false,
                this::gerarChave);

        painel.add(menuLateral, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new BorderLayout(0, 15));
        rodape.setOpaque(false);

        JButton btnSair = criarBotaoMenu(
                "Sair do sistema", false);

        btnSair.addActionListener(e -> sairSistema());

        JLabel textoRodape =
                new JLabel("SYSTEMBANK • GRUPO 9");

        textoRodape.setFont(
                new Font("SansSerif", Font.PLAIN, 10));

        textoRodape.setForeground(new Color(148, 163, 184));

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

    // Padroniza a aparência dos botões do menu.
    private JButton criarBotaoMenu(
            String texto, boolean destaque
    ) {
        JButton botao = new JButton(texto);

        botao.setFont(TemaVisual.FONTE_BOTAO);

        botao.setForeground(destaque
                ? TemaVisual.BRANCO
                : new Color(203, 213, 225));

        botao.setBackground(destaque
                ? TemaVisual.PRIMARIA
                : TemaVisual.AZUL_ESCURO);

        botao.setHorizontalAlignment(SwingConstants.LEFT);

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

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        adicionarSecao(painel, criarCabecalho(), gbc, 24);

        adicionarSecao(painel, criarCartaoSaldo(), gbc, 20);

        adicionarSecao(painel, criarCartoesInformacoes(),
                gbc, 25);

        JLabel tituloOperacoes =
                new JLabel("Operações rápidas");

        tituloOperacoes.setFont(TemaVisual.FONTE_SUBTITULO);
        tituloOperacoes.setForeground(TemaVisual.TEXTO);

        adicionarSecao(painel, tituloOperacoes, gbc, 14);

        adicionarSecao(painel, criarAtalhos(), gbc, 20);

        labelStatus = new JLabel("Dados da conta atualizados.");

        labelStatus.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        adicionarSecao(painel, labelStatus, gbc, 0);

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
        JPanel painel = new JPanel(new BorderLayout(0, 12));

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

        labelNumeroConta.setFont(TemaVisual.FONTE_PADRAO);

        labelNumeroConta.setForeground(
                new Color(219, 234, 254));

        painel.add(titulo, BorderLayout.NORTH);
        painel.add(labelSaldo, BorderLayout.CENTER);
        painel.add(labelNumeroConta, BorderLayout.SOUTH);

        return painel;
    }

    // Organiza o limite e a chave de transação.
    private JPanel criarCartoesInformacoes() {
        JPanel painel = new JPanel(
                new GridLayout(1, 2, 16, 0));

        painel.setOpaque(false);

        labelLimite = new JLabel();
        labelChave = new JLabel();

        painel.add(criarCartaoInformacao(
                "Limite de crédito", labelLimite, 25));

        painel.add(criarCartaoInformacao(
                "Chave de transação", labelChave, 18));

        return painel;
    }

    // Padroniza os cartões de informações.
    private JPanel criarCartaoInformacao(
            String texto,
            JLabel valor,
            int tamanhoFonte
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

        JLabel titulo = new JLabel(texto);

        titulo.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        valor.setFont(
                new Font("SansSerif", Font.BOLD, tamanhoFonte));

        valor.setForeground(TemaVisual.TEXTO);

        painel.add(titulo, BorderLayout.NORTH);
        painel.add(valor, BorderLayout.CENTER);

        return painel;
    }

    // Cria os atalhos das principais operações.
    private JPanel criarAtalhos() {
        painelAtalhos = new JPanel(
                new GridLayout(1, 4, 12, 0));

        painelAtalhos.setOpaque(false);

        painelAtalhos.add(criarAtalho(
                "+", "Depositar",
                () -> solicitarMovimentacao(true)));

        painelAtalhos.add(criarAtalho(
                "−", "Sacar",
                () -> solicitarMovimentacao(false)));

        painelAtalhos.add(criarAtalho(
                "⇄", "Transferir",
                this::abrirTransacao));

        painelAtalhos.add(criarAtalho(
                "≡", "Extrato",
                this::abrirExtrato));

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
            JOptionPane.showMessageDialog(
                    this,
                    "Informe um valor positivo com até duas casas decimais.",
                    "Valor inválido",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    // Solicita a geração de uma nova chave.
    private void gerarChave() {
        if (!podeMovimentar()) {
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(
                this,
                "Deseja gerar uma nova chave de transação?",
                "Gerar chave",
                JOptionPane.YES_NO_OPTION);

        if (resposta == JOptionPane.YES_OPTION) {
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
                                JOptionPane.showMessageDialog(
                                        PanelConta.this,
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

    // Solicita confirmação antes de encerrar o sistema.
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
