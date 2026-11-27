
package View;

import Controller.AdministradorController;
import Controller.ClienteAdminController;

import Model.Administrador;
import Model.ClienteResumo;
import Model.ResultadoExclusaoCliente;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

/**
 * Interface responsável pelo gerenciamento
 * administrativo dos clientes do SystemBank.
 */
public final class PanelAdmin extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient Administrador administrador;

    private final transient AdministradorController
            administradorController;

    private final transient ClienteAdminController
            clienteController;

    private final transient Runnable acaoAoSair;

    /** Componente ou estado de modelo tabela mantido pela tela. */
    private final TabelaClientesModel modeloTabela =
            new TabelaClientesModel();

    private transient List<ClienteResumo> todosClientes =
            new ArrayList<>();

    /** Componente de navegação lateral. */
    private MenuLateral menuLateral;

    /** Tabela de dados exibida ao usuário. */
    private JTable tabela;

    /** Campo de entrada de pesquisa. */
    private JTextField campoPesquisa;

    /** Rótulo de total clientes. */
    private JLabel labelTotalClientes;
    /** Indicadores por modalidade, derivados do registro de contas. */
    private final java.util.Map<Model.Conta.TipoConta, JLabel> labelsModalidades = new java.util.LinkedHashMap<>();
    /** Rótulo de status. */
    private JLabel labelStatus;

    /** Botão de pesquisar. */
    private JButton btnPesquisar;
    /** Botão de limpar. */
    private JButton btnLimpar;
    /** Botão de cadastrar. */
    private JButton btnCadastrar;
    /** Botão de editar. */
    private JButton btnEditar;
    /** Botão de excluir. */
    private JButton btnExcluir;

    /** Indica que uma operação em segundo plano está em andamento. */
    private boolean carregando;
    /** Componente ou estado de dados disponiveis mantido pela tela. */
    private boolean dadosDisponiveis;

    private PanelAdmin(
            Administrador administrador,
            AdministradorController administradorController,
            ClienteAdminController clienteController,
            Runnable acaoAoSair
    ) {
        super("SystemBank | Painel administrativo");

        this.administrador =
                Objects.requireNonNull(administrador);

        this.administradorController =
                Objects.requireNonNull(administradorController);

        this.clienteController =
                Objects.requireNonNull(clienteController);

        this.acaoAoSair =
                Objects.requireNonNull(acaoAoSair);

        configurarJanela();
        montarInterface();

        setLocationRelativeTo(null);
        setVisible(true);

        carregarClientes();
    }

    /**
     * Exibe o dashboard administrativo.
     *
     * @param administrador administrador autenticado
     * @param administradorController controller de autenticação
     * @param clienteController controller de gerenciamento
     * @param acaoAoSair ação executada ao encerrar a sessão
     */
    public static void exibir(
            Administrador administrador,
            AdministradorController administradorController,
            ClienteAdminController clienteController,
            Runnable acaoAoSair
    ) {
        new PanelAdmin(
                administrador,
                administradorController,
                clienteController,
                acaoAoSair
        );
    }

    // Configura as propriedades da janela.
    private void configurarJanela() {

        setSize(1250, 760);

        setMinimumSize(new Dimension(1000, 650));

        setResizable(true);

        setDefaultCloseOperation(
                JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {

                encerrarSessao();
            }
        });
    }

    // Organiza as regiões principais da interface.
    private void montarInterface() {

        JPanel painelPrincipal =
                new JPanel(new BorderLayout());

        painelPrincipal.setBackground(TemaVisual.FUNDO);

        painelPrincipal.add(
                criarMenuLateral(),
                BorderLayout.WEST);

        painelPrincipal.add(
                criarConteudoPrincipal(),
                BorderLayout.CENTER);

        setContentPane(painelPrincipal);
    }

    // Cria as opções do menu administrativo.
    private JPanel criarMenuLateral() {

        menuLateral = new MenuLateral(
                "ADMINISTRAÇÃO",
                "Encerrar sessão",
                this::encerrarSessao
        );

        menuLateral.adicionarOpcao(
                "Gerenciar clientes",
                true,
                this::limparPesquisa);

        menuLateral.adicionarOpcao(
                "Cadastrar cliente",
                false,
                this::abrirCadastroCliente);

        menuLateral.adicionarOpcao(
                "Atualizar listagem",
                false,
                this::carregarClientes);

        return menuLateral;
    }

    // Organiza o conteúdo do dashboard.
    private JPanel criarConteudoPrincipal() {

        JPanel painel =
                new JPanel(new BorderLayout(0, 24));

        painel.setBackground(TemaVisual.FUNDO);

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        25, 30, 25, 30));

        JPanel painelSuperior =
                new JPanel(new BorderLayout(0, 22));

        painelSuperior.setOpaque(false);

        painelSuperior.add(
                criarCabecalho(),
                BorderLayout.NORTH);

        painelSuperior.add(
                criarCartoesResumo(),
                BorderLayout.CENTER);

        painel.add(
                painelSuperior,
                BorderLayout.NORTH);

        painel.add(
                criarSecaoClientes(),
                BorderLayout.CENTER);

        painel.add(
                criarRodape(),
                BorderLayout.SOUTH);

        return painel;
    }

    // Cria o cabeçalho do dashboard.
    private JPanel criarCabecalho() {

        JPanel painel =
                new JPanel(new BorderLayout());

        painel.setOpaque(false);

        JPanel textos = new JPanel();

        textos.setOpaque(false);

        textos.setLayout(
                new BoxLayout(
                        textos, BoxLayout.Y_AXIS));

        JLabel titulo =
                new JLabel("Painel administrativo");

        titulo.setFont(TemaVisual.FONTE_TITULO);
        titulo.setForeground(TemaVisual.TEXTO);

        JLabel subtitulo = new JLabel(
                "Bem-vindo, " + administrador.getNome());

        subtitulo.setFont(TemaVisual.FONTE_PADRAO);

        subtitulo.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        textos.add(titulo);
        textos.add(Box.createVerticalStrut(6));
        textos.add(subtitulo);

        JLabel perfil = new JLabel("Administrador");

        perfil.setFont(TemaVisual.FONTE_BOTAO);
        perfil.setForeground(TemaVisual.PRIMARIA);

        perfil.setBackground(new Color(219, 234, 254));

        perfil.setOpaque(true);

        perfil.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 15, 10, 15));

        JPanel painelPerfil =
                new JPanel(new FlowLayout(
                        FlowLayout.RIGHT, 0, 0));

        painelPerfil.setOpaque(false);
        painelPerfil.add(perfil);

        painel.add(textos, BorderLayout.CENTER);

        painel.add(
                painelPerfil, BorderLayout.EAST);

        return painel;
    }

    // Cria os cartões a partir das modalidades registradas.
    private JPanel criarCartoesResumo() {
        JPanel painel = new JPanel(new GridLayout(0, 3, 16, 8));
        painel.setOpaque(false);
        labelTotalClientes = new JLabel("—");
        painel.add(ComponentesVisuais.criarCartaoInformacao("Total de clientes",
                labelTotalClientes, 32, TemaVisual.PRIMARIA));
        for (Model.Conta.TipoConta tipo : clienteController.modalidadesDisponiveis()) {
            JLabel label = new JLabel("—");
            labelsModalidades.put(tipo, label);
            painel.add(ComponentesVisuais.criarCartaoInformacao("Contas: " + tipo.rotulo(),
                    label, 32, TemaVisual.TEXTO));
        }
        // Limita a altura dos indicadores quando novas modalidades são registradas.
        JScrollPane rolagem = new JScrollPane(painel);
        rolagem.setBorder(null);
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        rolagem.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        if (labelsModalidades.size() > 2) {
            int altura = painel.getPreferredSize().height;
            rolagem.setPreferredSize(new Dimension(0, Math.min(altura + 4, 220)));
            JPanel container = new JPanel(new BorderLayout());
            container.setOpaque(false);
            container.add(rolagem);
            return container;
        }
        return painel;
    }

    // Organiza a pesquisa e a tabela de clientes.
    private JPanel criarSecaoClientes() {

        JPanel painel =
                new JPanel(new BorderLayout(0, 15));

        painel.setOpaque(false);

        JPanel painelSuperior =
                new JPanel(new BorderLayout(0, 12));

        painelSuperior.setOpaque(false);

        JLabel titulo =
                new JLabel("Clientes cadastrados");

        titulo.setFont(TemaVisual.FONTE_SUBTITULO);

        titulo.setForeground(TemaVisual.TEXTO);

        painelSuperior.add(
                titulo, BorderLayout.NORTH);

        painelSuperior.add(
                criarBarraPesquisa(),
                BorderLayout.CENTER);

        painel.add(
                painelSuperior, BorderLayout.NORTH);

        painel.add(
                criarTabela(), BorderLayout.CENTER);

        return painel;
    }

    // Cria os componentes utilizados na pesquisa.
    private JPanel criarBarraPesquisa() {

        JPanel painel =
                new JPanel(new BorderLayout(12, 0));

        painel.setOpaque(false);

        campoPesquisa = new JTextField();

        TemaVisual.estilizarCampo(campoPesquisa);

        campoPesquisa.setToolTipText(
                "Informe o nome ou CPF do cliente");

        campoPesquisa.getAccessibleContext()
                .setAccessibleName("Pesquisar por nome ou CPF");

        campoPesquisa.addActionListener(
                e -> pesquisarClientes());

        JLabel labelPesquisa =
                new JLabel("Nome ou CPF:");

        labelPesquisa.setLabelFor(campoPesquisa);

        labelPesquisa.setFont(TemaVisual.FONTE_PADRAO);

        JPanel painelCampo =
                new JPanel(new BorderLayout(8, 0));

        painelCampo.setOpaque(false);

        painelCampo.add(
                labelPesquisa, BorderLayout.WEST);

        painelCampo.add(
                campoPesquisa, BorderLayout.CENTER);

        btnPesquisar = new JButton("Pesquisar");

        TemaVisual.estilizarBotaoPrincipal(
                btnPesquisar);

        btnPesquisar.addActionListener(
                e -> pesquisarClientes());

        btnLimpar = new JButton("Limpar");

        TemaVisual.estilizarBotaoSecundario(
                btnLimpar);

        btnLimpar.addActionListener(
                e -> limparPesquisa());

        JPanel botoes =
                new JPanel(new GridLayout(
                        1, 2, 10, 0));

        botoes.setOpaque(false);

        botoes.add(btnPesquisar);

        botoes.add(btnLimpar);

        painel.add(
                painelCampo, BorderLayout.CENTER);

        painel.add(
                botoes, BorderLayout.EAST);

        return painel;
    }

    // Cria a tabela administrativa.
    private JScrollPane criarTabela() {

        tabela = new JTable(modeloTabela);

        tabela.setFont(TemaVisual.FONTE_PADRAO);

        tabela.setRowHeight(42);

        tabela.setBackground(TemaVisual.BRANCO);

        tabela.setForeground(TemaVisual.TEXTO);

        tabela.setSelectionBackground(
                new Color(219, 234, 254));

        tabela.setSelectionForeground(
                TemaVisual.TEXTO);

        tabela.setShowVerticalLines(false);

        tabela.setShowHorizontalLines(true);

        tabela.setGridColor(
                new Color(226, 232, 240));

        tabela.setFillsViewportHeight(true);

        tabela.setAutoCreateRowSorter(true);

        tabela.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        tabela.getSelectionModel()
                .addListSelectionListener(e -> {

                    if (!e.getValueIsAdjusting()) {
                        atualizarEstadoBotoes();
                    }
                });

        configurarCabecalhoTabela();

        configurarColunas();

        configurarRenderizador();

        JScrollPane scroll =
                new JScrollPane(tabela);

        scroll.setBorder(
                BorderFactory.createLineBorder(
                        TemaVisual.BORDA));

        scroll.getViewport().setBackground(
                TemaVisual.BRANCO);

        scroll.getVerticalScrollBar()
                .setUnitIncrement(16);

        return scroll;
    }

    // Configura a aparência do cabeçalho.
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

        // Preserva o renderizador padrão,
        // incluindo os indicadores de ordenação.
        javax.swing.table.TableCellRenderer original =
                cabecalho.getDefaultRenderer();

        cabecalho.setDefaultRenderer(
                (tbl, valor, selecionado, foco, linha, coluna) -> {

                    Component componente =
                            original.getTableCellRendererComponent(
                                    tbl,
                                    valor,
                                    selecionado,
                                    foco,
                                    linha,
                                    coluna);

                    componente.setBackground(
                            TemaVisual.AZUL_ESCURO);

                    componente.setForeground(
                            TemaVisual.BRANCO);

                    componente.setFont(
                            TemaVisual.FONTE_BOTAO);

                    if (componente instanceof JComponent) {

                        ((JComponent) componente)
                                .setOpaque(true);
                    }

                    return componente;
                });
    }

    // Define as larguras das colunas.
    private void configurarColunas() {

        tabela.getColumnModel()
                .getColumn(0).setPreferredWidth(55);

        tabela.getColumnModel()
                .getColumn(1).setPreferredWidth(240);

        tabela.getColumnModel()
                .getColumn(2).setPreferredWidth(150);

        tabela.getColumnModel()
                .getColumn(3).setPreferredWidth(120);

        tabela.getColumnModel()
                .getColumn(4).setPreferredWidth(125);
    }

    // Personaliza as células da tabela.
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
                                coluna == 1
                                        ? SwingConstants.LEFT
                                        : SwingConstants.CENTER);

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

                        if (valor == null) {
                            setText("—");
                        }

                        if (coluna == 4) {

                            setForeground(TemaVisual.PRIMARIA);

                            setFont(TemaVisual.FONTE_BOTAO);
                        }

                        return this;
                    }
                };

        tabela.setDefaultRenderer(
                String.class, renderizador);

        tabela.setDefaultRenderer(
                Integer.class, renderizador);

        tabela.setDefaultRenderer(
                Object.class, renderizador);
    }

    // Cria os botões das operações administrativas.
    private JPanel criarRodape() {

        JPanel painel =
                new JPanel(new BorderLayout(15, 0));

        painel.setOpaque(false);

        labelStatus =
                new JLabel("Carregando clientes...");

        labelStatus.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        labelStatus.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        btnCadastrar = new JButton("Cadastrar cliente");

        TemaVisual.estilizarBotaoPrincipal(
                btnCadastrar);

        btnCadastrar.setEnabled(false);

        btnCadastrar.addActionListener(
                e -> abrirCadastroCliente());

        btnCadastrar.setToolTipText(
                "Cadastrar um novo cliente e sua conta");

        btnEditar = new JButton("Editar");

        TemaVisual.estilizarBotaoSecundario(
                btnEditar);

        btnEditar.setEnabled(false);

        btnEditar.addActionListener(
                e -> abrirEdicaoCliente());

        btnEditar.setToolTipText(
                "Editar os dados do cliente selecionado");

        btnExcluir = new JButton("Excluir");

        TemaVisual.estilizarBotaoPrincipal(
                btnExcluir);

        btnExcluir.setBackground(TemaVisual.ERRO);

        btnExcluir.addActionListener(
                e -> excluirCliente());

        btnExcluir.setEnabled(false);

        JPanel botoes =
                new JPanel(new FlowLayout(
                        FlowLayout.RIGHT, 10, 0));

        botoes.setOpaque(false);

        botoes.add(btnCadastrar);
        botoes.add(btnEditar);
        botoes.add(btnExcluir);

        painel.add(
                labelStatus, BorderLayout.CENTER);

        painel.add(
                botoes, BorderLayout.EAST);

        return painel;
    }

    // Abre o formulário de edição do cliente selecionado.
    private void abrirEdicaoCliente() {

        if (carregando || !dadosDisponiveis) {
            return;
        }

        ClienteResumo cliente =
                obterClienteSelecionado();

        if (cliente == null) {
            return;
        }

        boolean atualizarListagem =
                DialogoEdicaoCliente.exibir(
                        this,
                        administrador,
                        clienteController,
                        cliente
                );

        if (atualizarListagem) {

            dadosDisponiveis = false;

            campoPesquisa.setText("");

            carregarClientes();
        }
    }

    // Abre o formulário de cadastro administrativo.
    private void abrirCadastroCliente() {

        if (carregando || !dadosDisponiveis) {
            return;
        }

        boolean atualizarListagem =
                DialogoCadastroCliente.exibir(
                        this,
                        administrador,
                        clienteController
                );

        if (atualizarListagem) {

            dadosDisponiveis = false;

            campoPesquisa.setText("");

            carregarClientes();
        }
    }

    // Consulta todos os clientes cadastrados.
    private void carregarClientes() {

        consultarClientes("");
    }

    // Executa a pesquisa informada pelo administrador.
    private void pesquisarClientes() {

        consultarClientes(
                campoPesquisa.getText().trim());
    }

    // Remove o filtro e atualiza a listagem.
    private void limparPesquisa() {

        if (carregando) {
            return;
        }

        campoPesquisa.setText("");

        carregarClientes();
    }

    // Consulta os dados sem bloquear a interface.
    private void consultarClientes(String termo) {

        if (carregando) {
            return;
        }

        definirCarregamento(true);

        labelStatus.setText(
                "Consultando clientes...");

        SwingWorker<DadosConsulta, Void> worker =
                new SwingWorker<DadosConsulta, Void>() {

                    @Override
                    protected DadosConsulta doInBackground() {

                        List<ClienteResumo> clientes =
                                clienteController.listarClientes(
                                        administrador);

                        List<ClienteResumo> filtrados =
                                termo.isBlank()
                                        ? clientes
                                        : clienteController
                                        .pesquisarClientes(
                                                administrador,
                                                termo);

                        return new DadosConsulta(
                                clientes, filtrados);
                    }

                    @Override
                    protected void done() {

                        try {

                            DadosConsulta dados = get();

                            todosClientes =
                                    new ArrayList<>(dados.clientes);

                            modeloTabela.atualizarClientes(
                                    dados.filtrados);

                            dadosDisponiveis = true;

                            tabela.clearSelection();

                            atualizarResumo();

                            atualizarStatus();

                        } catch (InterruptedException e) {

                            Thread.currentThread().interrupt();

                            tratarFalhaConsulta(
                                    new RuntimeException(e));

                        } catch (ExecutionException e) {

                            tratarFalhaConsulta(
                                    converterExcecao(e));

                        } finally {

                            definirCarregamento(false);
                        }
                    }
                };

        worker.execute();
    }

    // Representa os resultados de uma consulta.
    private static final class DadosConsulta {

        private final List<ClienteResumo> clientes;

        private final List<ClienteResumo> filtrados;

        private DadosConsulta(
                List<ClienteResumo> clientes,
                List<ClienteResumo> filtrados
        ) {
            this.clientes = clientes;
            this.filtrados = filtrados;
        }
    }

    // Atualiza os indicadores sem conhecer as classes concretas das contas.
    private void atualizarResumo() {
        labelTotalClientes.setText(String.valueOf(todosClientes.size()));
        labelsModalidades.forEach((tipo, label) -> {
            long total = todosClientes.stream().filter(cliente -> tipo.name().equals(cliente.getTipoConta())).count();
            label.setText(String.valueOf(total));
        });
    }

    // Atualiza a quantidade de resultados encontrados.
    private void atualizarStatus() {

        int quantidade = modeloTabela.getRowCount();

        labelStatus.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        if (quantidade == 0) {

            labelStatus.setText(
                    "Nenhum cliente encontrado.");

        } else if (quantidade == 1) {

            labelStatus.setText(
                    "1 cliente encontrado.");

        } else {

            labelStatus.setText(
                    quantidade + " clientes encontrados.");
        }
    }

    // Recupera o cliente selecionado na tabela.
    private ClienteResumo obterClienteSelecionado() {

        int linhaSelecionada =
                tabela.getSelectedRow();

        if (linhaSelecionada == -1) {

            DialogoMensagem.aviso(
                    this,
                    "Nenhum cliente selecionado",
                    "Selecione um cliente na tabela.");

            return null;
        }

        int linhaModelo =
                tabela.convertRowIndexToModel(
                        linhaSelecionada);

        return modeloTabela.getCliente(linhaModelo);
    }

    // Solicita a confirmação da exclusão.
    private void excluirCliente() {

        if (carregando || !dadosDisponiveis) {
            return;
        }

        ClienteResumo cliente =
                obterClienteSelecionado();

        if (cliente == null) {
            return;
        }

        boolean confirmado =
                DialogoMensagem.confirmar(
                        this,
                        "Excluir cliente",
                        "Deseja realmente excluir o cliente "
                                + cliente.getNome()
                                + " (ID: " + cliente.getIdCliente() + ")?\n\n"
                                + "Esta operação não poderá ser desfeita.");

        if (!confirmado) {
            return;
        }

        executarExclusao(cliente);
    }

    // Executa a exclusão sem bloquear a interface.
    private void executarExclusao(
            ClienteResumo cliente
    ) {
        definirCarregamento(true);

        labelStatus.setText(
                "Processando exclusão...");

        SwingWorker<ResultadoExclusaoCliente, Void> worker =
                new SwingWorker<ResultadoExclusaoCliente, Void>() {

                    @Override
                    protected ResultadoExclusaoCliente doInBackground() {

                        return clienteController.excluirCliente(
                                administrador,
                                cliente.getIdCliente());
                    }

                    @Override
                    protected void done() {

                        try {

                            ResultadoExclusaoCliente resultado =
                                    get();

                            apresentarResultadoExclusao(
                                    resultado);

                        } catch (InterruptedException e) {

                            Thread.currentThread().interrupt();

                            DialogoErro.exibir(
                                    PanelAdmin.this,
                                    "confirmar a exclusão",
                                    new RuntimeException(e));

                        } catch (ExecutionException e) {

                            DialogoErro.exibir(
                                    PanelAdmin.this,
                                    "excluir o cliente",
                                    converterExcecao(e));

                        } finally {

                            dadosDisponiveis = false;

                            definirCarregamento(false);

                            campoPesquisa.setText("");

                            carregarClientes();
                        }
                    }
                };

        worker.execute();
    }

    // Apresenta o resultado da tentativa de exclusão.
    private void apresentarResultadoExclusao(
            ResultadoExclusaoCliente resultado
    ) {
        switch (resultado) {

            case EXCLUIDO ->

                    DialogoMensagem.sucesso(
                            this,
                            "Cliente excluído",
                            "O cliente foi excluído com sucesso.");

            case NAO_ENCONTRADO ->

                    DialogoMensagem.aviso(
                            this,
                            "Cliente não encontrado",
                            "O cliente não está mais cadastrado.");

            case POSSUI_SALDO ->

                    DialogoMensagem.aviso(
                            this,
                            "Exclusão não permitida",
                            "A conta possui saldo diferente de zero.");

            case POSSUI_TRANSACOES ->

                    DialogoMensagem.aviso(
                            this,
                            "Exclusão não permitida",
                            "O cliente possui histórico "
                                    + "de transferências.");
        }
    }

    // Controla os componentes durante as operações.
    private void definirCarregamento(boolean estado) {

        carregando = estado;

        campoPesquisa.setEnabled(!estado);

        btnPesquisar.setEnabled(!estado);

        btnLimpar.setEnabled(!estado);

        tabela.setEnabled(!estado);

        menuLateral.definirOpcoesHabilitadas(
                !estado);

        setCursor(Cursor.getPredefinedCursor(
                estado
                        ? Cursor.WAIT_CURSOR
                        : Cursor.DEFAULT_CURSOR));

        atualizarEstadoBotoes();
    }
    
    // Controla a disponibilidade das operações.
    private void atualizarEstadoBotoes() {

        if (btnCadastrar == null
                || btnEditar == null
                || btnExcluir == null
                || tabela == null) {

            return;
        }

        boolean possuiSelecao =
                tabela.getSelectedRow() != -1;

        boolean operacoesDisponiveis =
                !carregando && dadosDisponiveis;

        btnCadastrar.setEnabled(
                operacoesDisponiveis);

        btnEditar.setEnabled(
                operacoesDisponiveis
                        && possuiSelecao);

        btnExcluir.setEnabled(
                operacoesDisponiveis
                        && possuiSelecao);
    }

    // Trata falhas ocorridas durante as consultas.
    private void tratarFalhaConsulta(
            RuntimeException erro
    ) {
        dadosDisponiveis = false;

        todosClientes.clear();

        modeloTabela.atualizarClientes(
                List.of());

        labelTotalClientes.setText("—");

        labelsModalidades.values().forEach(label -> label.setText("—"));

        labelStatus.setForeground(
                TemaVisual.ERRO);

        labelStatus.setText(
                "Falha ao consultar os clientes.");

        DialogoErro.exibir(
                this,
                "consultar os clientes",
                erro);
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

    // Encerra a sessão administrativa.
    private void encerrarSessao() {

        if (carregando) {
            return;
        }

        boolean confirmado =
                DialogoMensagem.confirmar(
                        this,
                        "Encerrar sessão",
                        "Deseja realmente encerrar "
                                + "a sessão administrativa?");

        if (confirmado) {

            administradorController.encerrarSessao();

            dadosDisponiveis = false;

            todosClientes.clear();

            modeloTabela.atualizarClientes(
                    List.of());

            dispose();

            acaoAoSair.run();
        }
    }
}
