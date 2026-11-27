
package View;

import Controller.ClienteAdminController;

import Model.Administrador;
import Model.ClienteResumo;

import Repository.RepositoryException;

import javax.swing.*;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import java.util.Objects;
import java.util.concurrent.ExecutionException;

/**
 * Formulário responsável pela atualização
 * administrativa dos dados cadastrais dos clientes.
 */
public final class DialogoEdicaoCliente extends JDialog {

    private static final long serialVersionUID = 1L;

    private final transient Administrador administrador;

    private final transient ClienteAdminController controller;

    private final transient ClienteResumo cliente;

    /** Campo de entrada de nome. */
    private JTextField campoNome;
    /** Campo de entrada de cpf. */
    private JTextField campoCpf;
    /** Campo de entrada de endereco. */
    private JTextField campoEndereco;
    /** Campo de entrada de email. */
    private JTextField campoEmail;

    /** Botão de salvar. */
    private JButton btnSalvar;
    /** Botão de cancelar. */
    private JButton btnCancelar;

    /** Rótulo de status. */
    private JLabel labelStatus;

    /** Indica que uma operação em segundo plano está em andamento. */
    private boolean processando;
    /** Indica se a listagem deve ser consultada novamente após fechar o diálogo. */
    private boolean atualizarListagem;

    private DialogoEdicaoCliente(
            JFrame owner,
            Administrador administrador,
            ClienteAdminController controller,
            ClienteResumo cliente
    ) {
        super(
                owner,
                "SystemBank | Edição administrativa",
                true
        );

        this.administrador =
                Objects.requireNonNull(administrador);

        this.controller =
                Objects.requireNonNull(controller);

        this.cliente =
                Objects.requireNonNull(cliente);

        configurarJanela();
        montarInterface();
        preencherCampos();

        pack();

        Dimension tela =
                Toolkit.getDefaultToolkit()
                        .getScreenSize();

        setSize(
                Math.min(650, tela.width - 80),
                Math.min(720, tela.height - 100)
        );

        setLocationRelativeTo(owner);
    }

    /**
     * Exibe o formulário de edição administrativa.
     *
     * @param owner janela administrativa
     * @param administrador administrador autenticado
     * @param controller controller de gerenciamento
     * @param cliente cliente que será editado
     * @return true caso a listagem precise ser atualizada
     */
    public static boolean exibir(
            JFrame owner,
            Administrador administrador,
            ClienteAdminController controller,
            ClienteResumo cliente
    ) {
        DialogoEdicaoCliente dialogo =
                new DialogoEdicaoCliente(
                        owner,
                        administrador,
                        controller,
                        cliente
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

                cancelarEdicao();
            }
        });

        getRootPane().registerKeyboardAction(
                e -> cancelarEdicao(),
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
                FormularioVisual.criarCabecalho(
                        "Editar cliente",
                        "Atualize as informações "
                                + "cadastrais do cliente."),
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
                criarRodape(), BorderLayout.SOUTH);

        setContentPane(painelPrincipal);

        getRootPane().setDefaultButton(
                btnSalvar);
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

        painel.add(criarIdentificacaoCliente());

        painel.add(Box.createVerticalStrut(15));

        painel.add(criarDadosPessoais());

        painel.add(Box.createVerticalStrut(15));

        painel.add(criarDadosAcesso());

        painel.add(Box.createVerticalStrut(15));

        painel.add(criarAviso());

        return painel;
    }

    // Apresenta as informações que não podem ser alteradas.
    private JPanel criarIdentificacaoCliente() {

        JPanel painel = new JPanel(
                new GridLayout(1, 3, 10, 0));

        painel.setOpaque(false);

        painel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        JLabel id = new JLabel(
                String.valueOf(cliente.getIdCliente()));

        JLabel numeroConta = new JLabel(
                cliente.getNumeroConta() == null
                        ? "—"
                        : String.valueOf(
                        cliente.getNumeroConta()));

        JLabel tipoConta = new JLabel(
                formatarTipoConta());

        painel.add(
                ComponentesVisuais.criarCartaoInformacao(
                        "ID do cliente",
                        id,
                        18,
                        TemaVisual.TEXTO));

        painel.add(
                ComponentesVisuais.criarCartaoInformacao(
                        "Número da conta",
                        numeroConta,
                        18,
                        TemaVisual.TEXTO));

        painel.add(
                ComponentesVisuais.criarCartaoInformacao(
                        "Modalidade",
                        tipoConta,
                        18,
                        TemaVisual.PRIMARIA));

        return painel;
    }

    // Formata a modalidade para apresentação.
    private String formatarTipoConta() {

        String tipo = cliente.getTipoConta();

        if (tipo == null) {
            return "Sem conta";
        }

        try {
            return Model.Conta.TipoConta.valueOf(tipo).rotulo();
        } catch (IllegalArgumentException e) {
            return "Não identificado";
        }
    }

    // Cria os campos de dados pessoais.
    private JPanel criarDadosPessoais() {

        JPanel painel =
                FormularioVisual.criarSecao(
                        "01 — DADOS PESSOAIS");

        campoNome = new JTextField();

        campoCpf = new JTextField();

        campoEndereco = new JTextField();

        FormularioVisual.adicionarCampo(
                painel,
                "Nome completo",
                campoNome);

        FormularioVisual.adicionarCampo(
                painel,
                "CPF",
                campoCpf);

        FormularioVisual.adicionarCampo(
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
                FormularioVisual.criarSecao(
                        "02 — DADOS DE ACESSO");

        campoEmail = new JTextField();

        FormularioVisual.adicionarCampo(
                painel,
                "E-mail",
                campoEmail);

        return painel;
    }

    // Informa quais dados serão preservados.
    private JPanel criarAviso() {

        JPanel painel =
                new JPanel(new BorderLayout());

        painel.setBackground(
                new Color(219, 234, 254));

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        14, 16, 14, 16));

        JLabel aviso = new JLabel(
                "<html>A edição dos dados cadastrais "
                        + "não modifica a senha, o saldo "
                        + "ou o histórico bancário do cliente."
                        + "</html>");

        aviso.setFont(TemaVisual.FONTE_PADRAO);

        aviso.setForeground(TemaVisual.PRIMARIA);

        painel.add(aviso, BorderLayout.CENTER);

        painel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        return painel;
    }

    // Preenche os campos com os dados atuais.
    private void preencherCampos() {

        campoNome.setText(cliente.getNome());

        campoCpf.setText(cliente.getCpf());

        campoEndereco.setText(cliente.getEndereco());

        campoEmail.setText(cliente.getEmail());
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
                "Altere os dados que desejar.");

        labelStatus.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        labelStatus.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        btnCancelar = new JButton("Cancelar");

        TemaVisual.estilizarBotaoSecundario(
                btnCancelar);

        btnCancelar.addActionListener(
                e -> cancelarEdicao());

        btnSalvar =
                new JButton("Salvar alterações");

        TemaVisual.estilizarBotaoPrincipal(
                btnSalvar);

        btnSalvar.addActionListener(
                e -> salvarAlteracoes());

        JPanel botoes = new JPanel(
                new GridLayout(1, 2, 12, 0));

        botoes.setOpaque(false);

        botoes.add(btnCancelar);
        botoes.add(btnSalvar);

        painel.add(
                labelStatus, BorderLayout.NORTH);

        painel.add(
                botoes, BorderLayout.CENTER);

        return painel;
    }

    // Verifica os dados antes de solicitar a atualização.
    private void salvarAlteracoes() {

        if (processando) {
            return;
        }

        String nome = campoNome.getText().trim();

        String cpf = campoCpf.getText().trim();

        String endereco =
                campoEndereco.getText().trim();

        String email =
                campoEmail.getText().trim();

        if (nome.isBlank()
                || cpf.isBlank()
                || endereco.isBlank()
                || email.isBlank()) {

            DialogoMensagem.aviso(
                    this,
                    "Campos obrigatórios",
                    "Preencha todos os campos "
                            + "do formulário.");

            return;
        }

        if (!possuiAlteracoes()) {

            DialogoMensagem.informacao(
                    this,
                    "Nenhuma alteração",
                    "Nenhum dado cadastral foi modificado.");

            return;
        }

        boolean confirmado =
                DialogoMensagem.confirmar(
                        this,
                        "Salvar alterações",
                        "Deseja salvar as alterações "
                                + "realizadas no cadastro "
                                + "deste cliente?");

        if (!confirmado) {
            return;
        }

        executarAtualizacao(
                nome,
                cpf,
                endereco,
                email
        );
    }

    // Verifica se algum campo foi modificado.
    private boolean possuiAlteracoes() {

        return !Objects.equals(
                campoNome.getText().trim(),
                cliente.getNome())

                || !Objects.equals(
                campoCpf.getText().trim(),
                cliente.getCpf())

                || !Objects.equals(
                campoEndereco.getText().trim(),
                cliente.getEndereco())

                || !Objects.equals(
                campoEmail.getText().trim(),
                cliente.getEmail());
    }

    // Executa a atualização sem bloquear a interface.
    private void executarAtualizacao(
            String nome,
            String cpf,
            String endereco,
            String email
    ) {
        definirProcessamento(true);

        labelStatus.setText(
                "Atualizando dados cadastrais...");

        SwingWorker<Boolean, Void> worker =
                new SwingWorker<Boolean, Void>() {

                    @Override
                    protected Boolean doInBackground() {

                        return controller.atualizarCliente(
                                administrador,
                                cliente.getIdCliente(),
                                nome,
                                cpf,
                                endereco,
                                email
                        );
                    }

                    @Override
                    protected void done() {

                        boolean fecharDialogo = false;

                        try {

                            boolean atualizado = get();

                            atualizarListagem = true;

                            fecharDialogo = true;

                            if (atualizado) {

                                DialogoMensagem.sucesso(
                                        DialogoEdicaoCliente.this,
                                        "Atualização concluída",
                                        "Os dados do cliente foram "
                                                + "atualizados com sucesso.");

                            } else {

                                DialogoMensagem.aviso(
                                        DialogoEdicaoCliente.this,
                                        "Cliente não encontrado",
                                        "O cliente não está mais "
                                                + "cadastrado no sistema.");
                            }

                        } catch (InterruptedException e) {

                            Thread.currentThread().interrupt();

                            atualizarListagem = true;

                            fecharDialogo = true;

                            DialogoMensagem.aviso(
                                    DialogoEdicaoCliente.this,
                                    "Atualização não confirmada",
                                    "Não foi possível confirmar "
                                            + "o resultado da operação. "
                                            + "Consulte a listagem antes "
                                            + "de tentar novamente.");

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
                                    DialogoEdicaoCliente.this,
                                    "atualizar o cliente",
                                    erro);

                            labelStatus.setText(
                                    "Verifique os dados "
                                            + "antes de tentar novamente.");

                        } finally {

                            definirProcessamento(false);

                            if (fecharDialogo) {

                                dispose();

                            } else {

                                campoNome.requestFocusInWindow();
                            }
                        }
                    }
                };

        worker.execute();
    }

    // Controla os campos durante a atualização.
    private void definirProcessamento(boolean estado) {

        processando = estado;

        campoNome.setEnabled(!estado);
        campoCpf.setEnabled(!estado);
        campoEndereco.setEnabled(!estado);
        campoEmail.setEnabled(!estado);

        btnSalvar.setEnabled(!estado);
        btnCancelar.setEnabled(!estado);

        setCursor(Cursor.getPredefinedCursor(
                estado
                        ? Cursor.WAIT_CURSOR
                        : Cursor.DEFAULT_CURSOR));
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

    // Encerra o formulário sem salvar as alterações.
    private void cancelarEdicao() {

        if (processando) {
            return;
        }

        if (possuiAlteracoes()) {

            boolean confirmado =
                    DialogoMensagem.confirmar(
                            this,
                            "Descartar alterações",
                            "Existem alterações não salvas. "
                                    + "Deseja descartá-las?");

            if (!confirmado) {
                return;
            }
        }

        dispose();
    }
}
