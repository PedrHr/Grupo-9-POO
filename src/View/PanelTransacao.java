
package View;

import Controller.TransacaoController;
import Model.Transacao;
import Model.ContaCorrente;
import Repository.RepositoryException;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

/**
 * Interface responsável pela realização de transferências
 * entre contas correntes do SystemBank.
 */
public class PanelTransacao extends JDialog {

    private static final long serialVersionUID = 1L;

    private static final String MENSAGEM_SUCESSO =
            "Transação realizada com sucesso.";

    private final transient TransacaoController transacaoController;

    /** Número da conta que inicia a transferência. */
    private final int numeroContaOrigem;

    /** Campo de entrada de valor. */
    private JTextField txtValor;
    /** Campo de entrada de destino. */
    private JTextField txtDestino;

    /** Aviso de validação de valor. */
    private JLabel erroValor;
    /** Aviso de validação de destino. */
    private JLabel erroDestino;
    /** Rótulo de status. */
    private JLabel labelStatus;

    /** Botão de enviar. */
    private JButton btnEnviar;
    /** Botão de voltar. */
    private JButton btnVoltar;

    /** Indica que uma operação em segundo plano está em andamento. */
    private boolean processando;
    /** Indica que o resultado da operação não pôde ser confirmado. */
    private boolean resultadoIndeterminado;

    /** Formatador utilizado na exibição de valores monetários. */
    private final NumberFormat formatoMoeda =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("pt-BR"));

    /**
     * Inicializa a janela de transferência.
     *
     * @param owner janela principal da conta corrente
     * @param contaC conta corrente do cliente autenticado
     * @param transacaoController controller de transações
     */
    @SuppressWarnings("this-escape")
    public PanelTransacao(
            Frame owner,
            ContaCorrente contaC,
            TransacaoController transacaoController
    ) {
        super(owner, "SystemBank | Transferência", true);

        this.transacaoController = Objects.requireNonNull(
                transacaoController,
                "O controller de transações é obrigatório.");

        this.numeroContaOrigem = Objects.requireNonNull(
                        contaC,
                        "A conta de origem é obrigatória.")
                .getNumeroConta();

        configurarJanela();
        montarInterface();

        getRootPane().setDefaultButton(btnEnviar);

        setLocationRelativeTo(owner);
    }

    // Configura as propriedades da janela.
    private void configurarJanela() {
        setSize(620, 760);
        setMinimumSize(new Dimension(520, 620));
        setResizable(true);

        setDefaultCloseOperation(
                JDialog.DISPOSE_ON_CLOSE);
    }

    // Organiza as seções da interface.
    private void montarInterface() {
        JPanel painelPrincipal =
                new JPanel(new BorderLayout());

        painelPrincipal.setBackground(TemaVisual.FUNDO);

        painelPrincipal.add(
                criarCabecalho(),
                BorderLayout.NORTH);

        JScrollPane scroll =
                new JScrollPane(criarFormulario());

        scroll.setBorder(
                BorderFactory.createEmptyBorder());

        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        scroll.getVerticalScrollBar()
                .setUnitIncrement(16);

        painelPrincipal.add(
                scroll, BorderLayout.CENTER);

        painelPrincipal.add(
                criarRodape(), BorderLayout.SOUTH);

        setContentPane(painelPrincipal);
    }

    // Cria o cabeçalho com a identidade visual.
    private JPanel criarCabecalho() {
        JPanel painel = new JPanel();

        painel.setLayout(
                new BoxLayout(painel, BoxLayout.Y_AXIS));

        painel.setBackground(TemaVisual.AZUL_ESCURO);

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        22, 30, 24, 30));

        JLabel logo = ComponentesVisuais.criarLogo(22);

        logo.setFont(
                new Font("SansSerif", Font.BOLD, 22));

        logo.setForeground(TemaVisual.BRANCO);

        JLabel titulo =
                new JLabel("Realizar transferência");

        titulo.setFont(TemaVisual.FONTE_TITULO);
        titulo.setForeground(TemaVisual.BRANCO);

        JLabel subtitulo = new JLabel(
                "Envie dinheiro para outra conta do SystemBank.");

        subtitulo.setForeground(
                new Color(203, 213, 225));

        painel.add(logo);
        painel.add(Box.createVerticalStrut(18));
        painel.add(titulo);
        painel.add(Box.createVerticalStrut(6));
        painel.add(subtitulo);

        return painel;
    }

    // Monta o formulário de transferência.
    private JPanel criarFormulario() {
        JPanel externo =
                new JPanel(new BorderLayout());

        externo.setBackground(TemaVisual.FUNDO);

        externo.setBorder(
                BorderFactory.createEmptyBorder(
                        22, 25, 10, 25));

        JPanel painel =
                new JPanel(new GridBagLayout());

        painel.setBackground(TemaVisual.BRANCO);

        painel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                TemaVisual.BORDA),
                        BorderFactory.createEmptyBorder(
                                22, 22, 22, 22)));

        GridBagConstraints gbc =
                new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        // Conta de origem
        JLabel tituloOrigem =
                new JLabel("CONTA DE ORIGEM");

        tituloOrigem.setFont(TemaVisual.FONTE_BOTAO);
        tituloOrigem.setForeground(TemaVisual.PRIMARIA);

        adicionarLinha(
                painel, tituloOrigem, gbc, 10);

        adicionarLinha(
                painel, criarCartaoOrigem(), gbc, 22);

        // Chave do destinatário
        txtDestino = new JTextField(20);

        TemaVisual.estilizarCampo(txtDestino);

        JLabel labelDestino = criarRotulo(
                "Chave de transação do destinatário");

        labelDestino.setLabelFor(txtDestino);

        erroDestino = criarLabelErro();

        adicionarLinha(
                painel, labelDestino, gbc, 6);

        adicionarLinha(
                painel, txtDestino, gbc, 4);

        adicionarLinha(
                painel, erroDestino, gbc, 5);

        JLabel ajudaDestino = new JLabel(
                "Informe a chave de transação da conta de destino.");

        ajudaDestino.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        ajudaDestino.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        adicionarLinha(
                painel, ajudaDestino, gbc, 20);

        // Valor da transferência
        txtValor = new JTextField(15);

        TemaVisual.estilizarCampo(txtValor);

        txtValor.setFont(
                new Font("SansSerif", Font.BOLD, 24));

        JLabel labelValor =
                criarRotulo("Valor da transferência");

        labelValor.setLabelFor(txtValor);

        erroValor = criarLabelErro();

        adicionarLinha(
                painel, labelValor, gbc, 6);

        adicionarLinha(
                painel, criarCampoValor(), gbc, 4);

        adicionarLinha(
                painel, erroValor, gbc, 12);

        adicionarLinha(
                painel, criarAviso(), gbc, 12);

        labelStatus = criarLabelErro();

        adicionarLinha(
                painel, labelStatus, gbc, 0);

        gbc.weighty = 1;

        painel.add(Box.createVerticalGlue(), gbc);

        externo.add(painel, BorderLayout.CENTER);

        return externo;
    }

    // Apresenta a conta de origem sem permitir alteração.
    private JPanel criarCartaoOrigem() {
        JPanel painel =
                new JPanel(new BorderLayout(0, 8));

        painel.setBackground(TemaVisual.FUNDO);

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 16, 15, 16));

        JLabel descricao =
                new JLabel("Minha conta corrente");

        descricao.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        JLabel numero = new JLabel(
                "Conta nº " + numeroContaOrigem);

        numero.setFont(TemaVisual.FONTE_SUBTITULO);
        numero.setForeground(TemaVisual.TEXTO);

        painel.add(descricao, BorderLayout.NORTH);
        painel.add(numero, BorderLayout.CENTER);

        return painel;
    }

    // Cria o campo monetário com o prefixo R$.
    private JPanel criarCampoValor() {
        JPanel painel =
                new JPanel(new BorderLayout(12, 0));

        painel.setBackground(TemaVisual.BRANCO);

        JLabel moeda = new JLabel("R$");

        moeda.setFont(
                new Font("SansSerif", Font.BOLD, 23));

        moeda.setForeground(TemaVisual.PRIMARIA);

        painel.add(moeda, BorderLayout.WEST);
        painel.add(txtValor, BorderLayout.CENTER);

        return painel;
    }

    // Apresenta uma orientação antes da transferência.
    private JPanel criarAviso() {
        JPanel painel =
                new JPanel(new BorderLayout());

        painel.setBackground(
                new Color(239, 246, 255));

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 12, 12, 12));

        JLabel aviso = new JLabel(
                "<html>Confira os dados com atenção. "
                        + "Você deverá confirmar a operação "
                        + "antes de enviar.</html>");

        aviso.setForeground(TemaVisual.PRIMARIA);

        aviso.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        painel.add(aviso, BorderLayout.CENTER);

        return painel;
    }

    // Cria os botões e o rodapé da janela.
    private JPanel criarRodape() {
        JPanel painel = new JPanel(
                new BorderLayout(0, 12));

        painel.setBackground(TemaVisual.FUNDO);

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 25, 18, 25));

        JPanel botoes =
                new JPanel(new BorderLayout(12, 0));

        botoes.setOpaque(false);

        btnVoltar = new JButton("Cancelar");

        TemaVisual.estilizarBotaoSecundario(btnVoltar);

        btnVoltar.addActionListener(e -> {
            if (!processando) {
                dispose();
            }
        });

        btnEnviar =
                new JButton("Continuar transferência");

        TemaVisual.estilizarBotaoPrincipal(btnEnviar);

        btnEnviar.addActionListener(
                e -> prepararTransferencia());

        botoes.add(btnVoltar, BorderLayout.WEST);
        botoes.add(btnEnviar, BorderLayout.CENTER);

        JLabel rodape = new JLabel(
                "SYSTEMBANK • GRUPO 9",
                SwingConstants.CENTER);

        rodape.setFont(
                new Font("SansSerif", Font.PLAIN, 10));

        rodape.setForeground(
                TemaVisual.TEXTO_SECUNDARIO);

        painel.add(botoes, BorderLayout.CENTER);
        painel.add(rodape, BorderLayout.SOUTH);

        return painel;
    }

    // Cria os rótulos dos campos.
    private JLabel criarRotulo(String texto) {
        JLabel label = new JLabel(texto);

        label.setFont(TemaVisual.FONTE_BOTAO);
        label.setForeground(TemaVisual.TEXTO);

        return label;
    }

    // Cria as mensagens de validação.
    private JLabel criarLabelErro() {
        JLabel label = new JLabel(" ");

        label.setFont(
                new Font("SansSerif", Font.PLAIN, 12));

        label.setForeground(TemaVisual.ERRO);

        return label;
    }

    // Adiciona um componente ao formulário.
    private void adicionarLinha(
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

    // Limpa as mensagens de erro anteriores.
    private void limparErros() {
        erroDestino.setText(" ");
        erroValor.setText(" ");
        labelStatus.setText(" ");
    }

    // Valida os dados e solicita a confirmação.
    private void prepararTransferencia() {
        if (processando || resultadoIndeterminado) {
            return;
        }

        limparErros();

        String destino = txtDestino.getText().trim();
        String valor = txtValor.getText().trim();

        long chaveDestino = 0;
        double valorTransacao = 0;

        boolean valido = true;

        // Validação da chave de destino.
        try {
            if (!destino.matches("\\d+")) {
                throw new NumberFormatException();
            }

            chaveDestino = Long.parseLong(destino);

            if (chaveDestino <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException ex) {
            erroDestino.setText(
                    MensagensValidacao.chaveInvalida());

            txtDestino.requestFocusInWindow();

            valido = false;
        }

        // Validação do valor.
        try {
            if (!valor.matches("\\d+([.,]\\d{1,2})?")) {
                throw new NumberFormatException();
            }

            valorTransacao = Double.parseDouble(
                    valor.replace(',', '.'));

            if (!Double.isFinite(valorTransacao)
                    || valorTransacao <= 0) {

                throw new NumberFormatException();
            }

        } catch (NumberFormatException ex) {
            erroValor.setText(
                    MensagensValidacao.valorInvalido());

            if (valido) {
                txtValor.requestFocusInWindow();
            }

            valido = false;
        }

        if (!valido) {
            return;
        }

        if (!confirmarTransferencia(
                chaveDestino, valorTransacao)) {

            return;
        }

        Transacao transacao = new Transacao(
                valorTransacao,
                numeroContaOrigem,
                chaveDestino,
                LocalDateTime.now()
        );

        realizarTransferencia(transacao);
    }

    // Solicita a confirmação dos dados informados.
    private boolean confirmarTransferencia(
            long chaveDestino,
            double valor
    ) {
        JPanel painel = new JPanel(
                new GridLayout(0, 1, 0, 10));

        painel.add(new JLabel(
                "Confira os dados da transferência:"));

        JLabel labelValor = new JLabel(
                formatoMoeda.format(valor));

        labelValor.setFont(TemaVisual.FONTE_TITULO);
        labelValor.setForeground(TemaVisual.PRIMARIA);

        painel.add(labelValor);

        painel.add(new JLabel(
                "Conta de origem: " + numeroContaOrigem));

        painel.add(new JLabel(
                "Chave de destino: " + chaveDestino));

        painel.add(new JLabel(
                "Deseja confirmar a transferência?"));

        String[] opcoes = {
                "Confirmar transferência",
                "Cancelar"
        };

        int resposta = JOptionPane.showOptionDialog(
                this,
                painel,
                "Confirmar transferência",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opcoes,
                opcoes[1]
        );

        return resposta == JOptionPane.YES_OPTION;
    }

    // Executa a transferência sem bloquear a interface.
    private void realizarTransferencia(
            Transacao transacao
    ) {
        definirCarregamento(true);

        SwingWorker<String, Void> worker =
                new SwingWorker<String, Void>() {

                    @Override
                    protected String doInBackground() {
                        return transacaoController
                                .adicionarTransacao(transacao);
                    }

                    @Override
                    protected void done() {
                        try {
                            String resultado = get();

                            if (MENSAGEM_SUCESSO.equals(resultado)) {

                                exibirComprovante(transacao);

                                dispose();

                            } else {
                                DialogoMensagem.aviso(
                                        PanelTransacao.this,
                                        "Transferência não realizada",
                                        resultado);
                            }

                        } catch (InterruptedException ex) {
                            Thread.currentThread().interrupt();

                            resultadoIndeterminado = true;

                            DialogoErro.exibir(
                                    PanelTransacao.this,
                                    "confirmar a transferência",
                                    new RepositoryException(
                                            "Não foi possível confirmar o "
                                                    + "resultado. Consulte o saldo "
                                                    + "e o extrato antes de repetir.",
                                            ex,
                                            true));

                        } catch (ExecutionException ex) {
                            Throwable causa = ex.getCause();

                            RuntimeException erro =
                                    causa instanceof RuntimeException
                                            ? (RuntimeException) causa
                                            : new RuntimeException(causa);

                            resultadoIndeterminado =
                                    !(erro instanceof RepositoryException)
                                            || ((RepositoryException) erro)
                                            .isResultadoIndeterminado();

                            DialogoErro.exibir(
                                    PanelTransacao.this,
                                    "realizar a transferência",
                                    erro);

                        } finally {
                            definirCarregamento(false);
                        }
                    }
                };

        worker.execute();
    }

    // Apresenta o comprovante após a confirmação.
    private void exibirComprovante(Transacao transacao) {
        JPanel painel = new JPanel();

        painel.setLayout(
                new BoxLayout(painel, BoxLayout.Y_AXIS));

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 20, 15, 20));

        JLabel titulo = new JLabel(
                "Transferência realizada!");

        titulo.setFont(TemaVisual.FONTE_SUBTITULO);
        titulo.setForeground(TemaVisual.SUCESSO);

        JLabel valor = new JLabel(
                formatoMoeda.format(transacao.getValor()));

        valor.setFont(
                new Font("SansSerif", Font.BOLD, 32));

        valor.setForeground(TemaVisual.TEXTO);

        painel.add(titulo);
        painel.add(Box.createVerticalStrut(15));

        painel.add(valor);
        painel.add(Box.createVerticalStrut(20));

        painel.add(new JLabel(
                "Código: " + transacao.getIdTransacao()));

        painel.add(Box.createVerticalStrut(8));

        painel.add(new JLabel(
                "Origem: " + transacao.getContaOrigem()));

        painel.add(Box.createVerticalStrut(8));

        painel.add(new JLabel(
                "Destino: " + transacao.getContaDestino()));

        painel.add(Box.createVerticalStrut(8));

        DateTimeFormatter formatoData =
                DateTimeFormatter.ofPattern(
                        "dd/MM/yyyy 'às' HH:mm:ss");

        painel.add(new JLabel(
                "Data: " + transacao.getDataTransacao()
                        .format(formatoData)));

        JOptionPane.showMessageDialog(
                this,
                painel,
                "Comprovante de transferência",
                JOptionPane.PLAIN_MESSAGE);
    }

    // Controla o estado dos componentes.
    private void definirCarregamento(boolean estado) {
        processando = estado;

        txtDestino.setEnabled(
                !estado && !resultadoIndeterminado);

        txtValor.setEnabled(
                !estado && !resultadoIndeterminado);

        btnEnviar.setEnabled(
                !estado && !resultadoIndeterminado);

        btnVoltar.setEnabled(!estado);

        btnEnviar.setText(estado
                ? "Processando..."
                : "Continuar transferência");

        btnVoltar.setText(resultadoIndeterminado
                ? "Fechar"
                : "Cancelar");

        if (estado) {
            labelStatus.setForeground(
                    TemaVisual.TEXTO_SECUNDARIO);

            labelStatus.setText(
                    "Processando transferência...");

        } else if (resultadoIndeterminado) {
            labelStatus.setForeground(TemaVisual.ERRO);

            labelStatus.setText(
                    "<html>Consulte o saldo e o extrato "
                            + "antes de tentar novamente.</html>");

        } else {
            labelStatus.setText(" ");
        }

        setCursor(Cursor.getPredefinedCursor(
                estado
                        ? Cursor.WAIT_CURSOR
                        : Cursor.DEFAULT_CURSOR));

        setDefaultCloseOperation(estado
                ? JDialog.DO_NOTHING_ON_CLOSE
                : JDialog.DISPOSE_ON_CLOSE);
    }

    /**
     * Exibe a janela de transferência sobre o dashboard.
     *
     * @param owner janela principal da conta corrente
     * @param contaC conta corrente autenticada
     * @param transacaoController controller de transações
     */
    public static void exibir(
            JFrame owner,
            ContaCorrente contaC,
            TransacaoController transacaoController
    ) {
        PanelTransacao dialog = new PanelTransacao(
                owner,
                contaC,
                transacaoController);

        dialog.setVisible(true);
    }
}
