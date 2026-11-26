
package View;

import Controller.TransacaoController;
import Model.Cliente;
import Model.ContaCorrente;
import Model.Transacao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

/**
 * Interface responsável pela consulta e apresentação
 * do histórico de transferências da conta corrente.
 */
public class PanelExtrato extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient ContaCorrente conta;
    private final transient Cliente cliente;
    private final transient TransacaoController controller;

    private transient List<Transacao> transacoes =
            new ArrayList<>();

    private JTable tabela;
    private DefaultTableModel modelo;

    private JLabel labelRecebido;
    private JLabel labelEnviado;
    private JLabel labelStatus;

    private JComboBox<String> filtro;

    private JButton btnAtualizar;

    private boolean carregando;

    private final NumberFormat formatoMoeda =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("pt-BR"));

    private final DateTimeFormatter formatoData =
            DateTimeFormatter.ofPattern(
                    "dd/MM/yyyy HH:mm:ss");

    private PanelExtrato(
            ContaCorrente conta,
            Cliente cliente,
            TransacaoController controller
    ) {
        super("SystemBank | Extrato bancário");

        this.conta = conta;
        this.cliente = cliente;
        this.controller = controller;

        configurarJanela();
        montarInterface();

        setLocationRelativeTo(null);
        setVisible(true);

        carregarExtrato();
    }

    /**
     * Exibe o histórico de transferências da conta.
     *
     * @param conta conta corrente autenticada
     * @param cliente titular da conta
     * @param controller controller de transações
     */
    public static void exibir(
            ContaCorrente conta,
            Cliente cliente,
            TransacaoController controller
    ) {
        new PanelExtrato(conta, cliente, controller);
    }

    // Configura as propriedades da janela.
    private void configurarJanela() {
        setSize(1050, 700);
        setMinimumSize(new Dimension(850, 580));
        setResizable(true);

        setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE);
    }

    // Organiza as principais regiões da interface.
    private void montarInterface() {
        JPanel painelPrincipal =
                new JPanel(new BorderLayout());

        painelPrincipal.setBackground(TemaVisual.FUNDO);

        painelPrincipal.add(
                criarCabecalho(), BorderLayout.NORTH);

        painelPrincipal.add(
                criarConteudoPrincipal(), BorderLayout.CENTER);

        painelPrincipal.add(
                criarRodape(), BorderLayout.SOUTH);

        setContentPane(painelPrincipal);
    }

    // Cria o cabeçalho e identifica o titular da conta.
    private JPanel criarCabecalho() {
        JPanel painel = new JPanel();

        painel.setLayout(
                new BoxLayout(painel, BoxLayout.Y_AXIS));

        painel.setBackground(TemaVisual.AZUL_ESCURO);

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        22, 30, 24, 30));

        JLabel logo = new JLabel(
                "<html>System<span style='color:#60A5FA'>"
                        + "Bank</span></html>");

        logo.setFont(
                new Font("SansSerif", Font.BOLD, 22));

        logo.setForeground(TemaVisual.BRANCO);

        JLabel titulo = new JLabel("Extrato bancário");

        titulo.setFont(TemaVisual.FONTE_TITULO);
        titulo.setForeground(TemaVisual.BRANCO);

        JLabel subtitulo = new JLabel(
                "Consulte o histórico de transferências "
                        + "da sua conta.");

        subtitulo.setForeground(
                new Color(203, 213, 225));

        JLabel titular = new JLabel(
                cliente.getNome()
                        + "  •  Conta nº "
                        + conta.getNumeroConta());

        titular.setForeground(
                new Color(148, 163, 184));

        painel.add(logo);
        painel.add(Box.createVerticalStrut(15));
        painel.add(titulo);
        painel.add(Box.createVerticalStrut(5));
        painel.add(subtitulo);
        painel.add(Box.createVerticalStrut(12));
        painel.add(titular);

        return painel;
    }

    // Organiza os cartões, filtros e tabela.
    private JPanel criarConteudoPrincipal() {
        JPanel painel =
                new JPanel(new BorderLayout(0, 22));

        painel.setBackground(TemaVisual.FUNDO);

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        22, 30, 10, 30));

        painel.add(
                criarCartoesResumo(), BorderLayout.NORTH);

        JPanel painelHistorico =
                new JPanel(new BorderLayout(0, 12));

        painelHistorico.setOpaque(false);

        painelHistorico.add(
                criarBarraFiltros(), BorderLayout.NORTH);

        painelHistorico.add(
                criarTabela(), BorderLayout.CENTER);

        painel.add(
                painelHistorico, BorderLayout.CENTER);

        return painel;
    }

    // Cria os cartões de resumo financeiro.
    private JPanel criarCartoesResumo() {
        JPanel painel =
                new JPanel(new GridLayout(1, 2, 16, 0));

        painel.setOpaque(false);

        labelRecebido = new JLabel("—");
        labelEnviado = new JLabel("—");

        painel.add(criarCartaoResumo(
                "Total recebido",
                labelRecebido,
                TemaVisual.SUCESSO));

        painel.add(criarCartaoResumo(
                "Total enviado",
                labelEnviado,
                TemaVisual.ERRO));

        return painel;
    }

    // Padroniza a construção dos cartões.
    private JPanel criarCartaoResumo(
            String titulo,
            JLabel valor,
            Color cor
    ) {
        JPanel painel =
                new JPanel(new BorderLayout(0, 12));

        painel.setBackground(TemaVisual.BRANCO);

        painel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                TemaVisual.BORDA),
                        BorderFactory.createEmptyBorder(
                                18, 20, 18, 20)));

        JLabel rotulo = new JLabel(titulo);

        rotulo.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        valor.setFont(
                new Font("SansSerif", Font.BOLD, 28));

        valor.setForeground(cor);

        painel.add(rotulo, BorderLayout.NORTH);
        painel.add(valor, BorderLayout.CENTER);

        return painel;
    }

    // Cria o título do histórico e o filtro.
    private JPanel criarBarraFiltros() {
        JPanel painel =
                new JPanel(new BorderLayout(15, 0));

        painel.setOpaque(false);

        JLabel titulo =
                new JLabel("Histórico de transferências");

        titulo.setFont(TemaVisual.FONTE_SUBTITULO);
        titulo.setForeground(TemaVisual.TEXTO);

        filtro = new JComboBox<>(new String[]{
                "Todas as transferências",
                "Transferências recebidas",
                "Transferências enviadas"
        });

        filtro.setFont(TemaVisual.FONTE_PADRAO);
        filtro.setBackground(TemaVisual.BRANCO);

        filtro.setPreferredSize(
                new Dimension(245, 38));

        filtro.setToolTipText(
                "Filtrar transferências por tipo");

        filtro.setEnabled(false);

        filtro.addActionListener(e -> {
            if (!carregando) {
                atualizarTabela();
            }
        });

        painel.add(titulo, BorderLayout.WEST);
        painel.add(filtro, BorderLayout.EAST);

        return painel;
    }

    // Cria a tabela de transferências.
    private JScrollPane criarTabela() {
        String[] colunas = {
                "Data e hora",
                "Tipo",
                "Origem",
                "Destino",
                "Valor"
        };

        modelo = new DefaultTableModel(colunas, 0) {

            @Override
            public boolean isCellEditable(
                    int linha, int coluna
            ) {
                return false;
            }
        };

        tabela = new JTable(modelo);

        tabela.setFont(TemaVisual.FONTE_PADRAO);
        tabela.setRowHeight(42);

        tabela.setBackground(TemaVisual.BRANCO);
        tabela.setForeground(TemaVisual.TEXTO);

        tabela.setSelectionBackground(
                new Color(219, 234, 254));

        tabela.setSelectionForeground(
                TemaVisual.TEXTO);

        tabela.setFillsViewportHeight(true);
        tabela.setShowVerticalLines(false);
        tabela.setShowHorizontalLines(true);
        tabela.setGridColor(new Color(226, 232, 240));

        tabela.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        configurarCabecalhoTabela();
        configurarColunas();
        configurarRenderizador();

        JScrollPane scroll = new JScrollPane(tabela);

        scroll.setBorder(
                BorderFactory.createLineBorder(
                        TemaVisual.BORDA));

        scroll.getViewport().setBackground(
                TemaVisual.BRANCO);

        scroll.getVerticalScrollBar()
                .setUnitIncrement(16);

        return scroll;
    }

    // Padroniza o cabeçalho da tabela.
    private void configurarCabecalhoTabela() {
        JTableHeader cabecalho =
                tabela.getTableHeader();

        cabecalho.setBackground(
                TemaVisual.AZUL_ESCURO);

        cabecalho.setForeground(
                TemaVisual.BRANCO);

        cabecalho.setFont(
                TemaVisual.FONTE_BOTAO);

        cabecalho.setPreferredSize(
                new Dimension(0, 42));

        cabecalho.setReorderingAllowed(false);

        DefaultTableCellRenderer renderizador =
                new DefaultTableCellRenderer();

        renderizador.setOpaque(true);

        renderizador.setBackground(
                TemaVisual.AZUL_ESCURO);

        renderizador.setForeground(
                TemaVisual.BRANCO);

        renderizador.setFont(
                TemaVisual.FONTE_BOTAO);

        renderizador.setHorizontalAlignment(
                SwingConstants.CENTER);

        renderizador.setBorder(
                BorderFactory.createEmptyBorder(
                        8, 10, 8, 10));

        cabecalho.setDefaultRenderer(renderizador);
    }

    // Define as larguras preferenciais das colunas.
    private void configurarColunas() {
        tabela.getColumnModel()
                .getColumn(0).setPreferredWidth(190);

        tabela.getColumnModel()
                .getColumn(1).setPreferredWidth(120);

        tabela.getColumnModel()
                .getColumn(2).setPreferredWidth(100);

        tabela.getColumnModel()
                .getColumn(3).setPreferredWidth(100);

        tabela.getColumnModel()
                .getColumn(4).setPreferredWidth(150);
    }

    // Personaliza a aparência das células.
    private void configurarRenderizador() {

        DefaultTableCellRenderer renderizador =
                new DefaultTableCellRenderer() {

                    @Override
                    public Component getTableCellRendererComponent(
                            JTable tabela,
                            Object valor,
                            boolean selecionado,
                            boolean foco,
                            int linha,
                            int coluna
                    ) {
                        super.getTableCellRendererComponent(
                                tabela,
                                valor,
                                selecionado,
                                foco,
                                linha,
                                coluna);

                        setFont(TemaVisual.FONTE_PADRAO);

                        setForeground(TemaVisual.TEXTO);

                        setHorizontalAlignment(
                                SwingConstants.CENTER);

                        // Mantém visível a indicação de foco do Swing.
                        if (!foco) {
                            setBorder(
                                    BorderFactory.createEmptyBorder(
                                            0, 12, 0, 12));
                        }

                        if (!selecionado) {
                            setBackground(linha % 2 == 0
                                    ? TemaVisual.BRANCO
                                    : new Color(248, 250, 252));
                        }

                        int linhaModelo =
                                tabela.convertRowIndexToModel(linha);

                        String tipo = String.valueOf(
                                modelo.getValueAt(linhaModelo, 1));

                        boolean recebida =
                                "Recebida".equals(tipo);

                        // Destaca o tipo e o valor da transferência.
                        if (coluna == 1 || coluna == 4) {
                            setForeground(recebida
                                    ? new Color(21, 128, 61)
                                    : TemaVisual.ERRO);

                            setFont(TemaVisual.FONTE_BOTAO);
                        }

                        if (coluna == 4) {
                            setHorizontalAlignment(
                                    SwingConstants.RIGHT);
                        }

                        return this;
                    }
                };

        tabela.setDefaultRenderer(
                Object.class, renderizador);
    }

    // Cria a barra inferior e os botões.
    private JPanel criarRodape() {
        JPanel painel =
                new JPanel(new BorderLayout(15, 0));

        painel.setBackground(TemaVisual.FUNDO);

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 30, 22, 30));

        labelStatus =
                new JLabel("Carregando transferências...");

        labelStatus.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        labelStatus.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        JPanel botoes =
                new JPanel(new FlowLayout(
                        FlowLayout.RIGHT, 10, 0));

        botoes.setOpaque(false);

        btnAtualizar =
                new JButton("Atualizar extrato");

        TemaVisual.estilizarBotaoSecundario(
                btnAtualizar);

        btnAtualizar.addActionListener(
                e -> carregarExtrato());

        JButton btnVoltar = new JButton("Voltar");

        TemaVisual.estilizarBotaoPrincipal(btnVoltar);

        btnVoltar.addActionListener(e -> dispose());

        botoes.add(btnAtualizar);
        botoes.add(btnVoltar);

        painel.add(labelStatus, BorderLayout.CENTER);
        painel.add(botoes, BorderLayout.EAST);

        return painel;
    }

    // Consulta o banco sem bloquear a interface.
    private void carregarExtrato() {
        if (carregando) {
            return;
        }

        definirCarregamento(true);

        SwingWorker<List<Transacao>, Void> worker =
                new SwingWorker<List<Transacao>, Void>() {

                    @Override
                    protected List<Transacao> doInBackground() {
                        return controller.buscarExtrato(
                                conta.getNumeroConta());
                    }

                    @Override
                    protected void done() {
                        boolean sucesso = false;

                        try {
                            transacoes = new ArrayList<>(get());

                            atualizarResumo();
                            atualizarTabela();

                            sucesso = true;

                        } catch (InterruptedException ex) {
                            Thread.currentThread().interrupt();

                            if (isDisplayable()) {
                                DialogoErro.exibir(
                                        PanelExtrato.this,
                                        "consultar o extrato",
                                        new RuntimeException(ex));
                            }

                        } catch (ExecutionException ex) {
                            Throwable causa = ex.getCause();

                            RuntimeException erro =
                                    causa instanceof RuntimeException
                                            ? (RuntimeException) causa
                                            : new RuntimeException(causa);

                            if (isDisplayable()) {
                                DialogoErro.exibir(
                                        PanelExtrato.this,
                                        "consultar o extrato",
                                        erro);
                            }

                        } finally {
                            definirCarregamento(false);

                            filtro.setEnabled(sucesso);

                            if (!sucesso) {
                                limparDados();

                                labelStatus.setForeground(
                                        TemaVisual.ERRO);

                                labelStatus.setText(
                                        "Falha ao carregar. Tente novamente.");
                            }
                        }
                    }
                };

        worker.execute();
    }

    // Calcula os totais das transferências.
    private void atualizarResumo() {
        double totalRecebido = 0;
        double totalEnviado = 0;

        for (Transacao transacao : transacoes) {

            if (transacaoEnviada(transacao)) {
                totalEnviado += transacao.getValor();
            } else {
                totalRecebido += transacao.getValor();
            }
        }

        labelRecebido.setText(
                formatoMoeda.format(totalRecebido));

        labelEnviado.setText(
                formatoMoeda.format(totalEnviado));
    }

    // Identifica se a transferência saiu da conta.
    private boolean transacaoEnviada(
            Transacao transacao
    ) {
        return transacao.getContaOrigem()
                == conta.getNumeroConta();
    }

    // Atualiza as linhas conforme o filtro selecionado.
    private void atualizarTabela() {
        modelo.setRowCount(0);

        int filtroSelecionado =
                filtro.getSelectedIndex();

        for (Transacao transacao : transacoes) {

            boolean enviada =
                    transacaoEnviada(transacao);

            if (filtroSelecionado == 1 && enviada) {
                continue;
            }

            if (filtroSelecionado == 2 && !enviada) {
                continue;
            }

            String tipo = enviada
                    ? "Enviada"
                    : "Recebida";

            String valor = (enviada ? "− " : "+ ")
                    + formatoMoeda.format(
                    transacao.getValor());

            modelo.addRow(new Object[]{
                    transacao.getDataTransacao()
                            .format(formatoData),
                    tipo,
                    transacao.getContaOrigem(),
                    transacao.getContaDestino(),
                    valor
            });
        }

        atualizarStatusTabela();
    }

    // Informa a quantidade de transferências exibidas.
    private void atualizarStatusTabela() {
        int quantidade = modelo.getRowCount();

        labelStatus.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        if (quantidade == 0) {
            labelStatus.setText(
                    "Nenhuma transferência encontrada.");

        } else if (quantidade == 1) {
            labelStatus.setText(
                    "1 transferência encontrada.");

        } else {
            labelStatus.setText(
                    quantidade
                            + " transferências encontradas.");
        }
    }

    // Remove os dados quando a consulta falha.
    private void limparDados() {
        transacoes.clear();
        modelo.setRowCount(0);

        labelRecebido.setText("—");
        labelEnviado.setText("—");
    }

    // Controla os componentes durante a consulta.
    private void definirCarregamento(boolean estado) {
        carregando = estado;

        btnAtualizar.setEnabled(!estado);
        filtro.setEnabled(!estado);

        btnAtualizar.setText(estado
                ? "Carregando..."
                : "Atualizar extrato");

        if (estado) {
            labelStatus.setForeground(
                    TemaVisual.TEXTO_SECUNDARIO);

            labelStatus.setText(
                    "Consultando transferências...");
        }

        setCursor(Cursor.getPredefinedCursor(
                estado
                        ? Cursor.WAIT_CURSOR
                        : Cursor.DEFAULT_CURSOR));
    }
}
