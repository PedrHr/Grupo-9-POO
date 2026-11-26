
package Main;

import Infrastructure.Security.ProtecaoSenhaPBKDF2;
import ModelDAO.AdministradorDAO;
import Repository.AdministradorRepository;
import Security.ProtecaoSenha;
import View.TemaVisual;
import View.DialogoErro;
import View.DialogoMensagem;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

/**
 * Ferramenta local de configuração destinada
 * ao cadastro inicial de administradores.
 *
 * Não deve ser disponibilizada aos clientes.
 */
public final class CadastroAdministrador {

    private CadastroAdministrador() {
    }

    /**
     * Inicia a ferramenta de cadastro administrativo.
     *
     * @param args argumentos de inicialização
     */
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            TemaVisual.aplicar();

            AdministradorRepository repository =
                    new AdministradorDAO();

            ProtecaoSenha protecaoSenha =
                    new ProtecaoSenhaPBKDF2();

            exibirFormulario(repository, protecaoSenha);
        });
    }

    // Solicita os dados do administrador.
    private static void exibirFormulario(
            AdministradorRepository repository,
            ProtecaoSenha protecaoSenha
    ) {
        JTextField campoNome = new JTextField(25);
        JTextField campoEmail = new JTextField(25);

        JPasswordField campoSenha =
                new JPasswordField(25);

        JPasswordField campoConfirmacao =
                new JPasswordField(25);

        TemaVisual.estilizarCampo(campoNome);
        TemaVisual.estilizarCampo(campoEmail);
        TemaVisual.estilizarCampo(campoSenha);
        TemaVisual.estilizarCampo(campoConfirmacao);

        JPanel painel = new JPanel(
                new GridLayout(0, 1, 0, 8));

        painel.add(new JLabel("Nome do administrador"));
        painel.add(campoNome);

        painel.add(new JLabel("E-mail"));
        painel.add(campoEmail);

        painel.add(new JLabel("Senha"));
        painel.add(campoSenha);

        painel.add(new JLabel("Confirme a senha"));
        painel.add(campoConfirmacao);

        int resposta = JOptionPane.showConfirmDialog(
                null,
                painel,
                "SystemBank | Cadastro administrativo",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        char[] senha = campoSenha.getPassword();

        char[] confirmacao =
                campoConfirmacao.getPassword();

        campoSenha.setText("");
        campoConfirmacao.setText("");

        boolean senhaEncaminhada = false;

        try {
            if (resposta != JOptionPane.OK_OPTION) {
                return;
            }

            String nome = campoNome.getText().trim();

            String email = campoEmail.getText()
                    .trim()
                    .toLowerCase(Locale.ROOT);

            if (!validarDados(
                    nome, email, senha, confirmacao)) {

                return;
            }

            cadastrar(
                    repository,
                    protecaoSenha,
                    nome,
                    email,
                    senha
            );

            senhaEncaminhada = true;

        } finally {
            Arrays.fill(confirmacao, '\0');

            if (!senhaEncaminhada) {
                Arrays.fill(senha, '\0');
            }
        }
    }

    // Valida os dados antes do cadastro.
    private static boolean validarDados(
            String nome,
            String email,
            char[] senha,
            char[] confirmacao
    ) {
        if (nome.isBlank() || nome.length() > 100) {

            DialogoMensagem.aviso(
                    null,
                    "Nome inválido",
                    "Informe um nome com até 100 caracteres.");

            return false;
        }

        if (email.length() > 100
                || !email.matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            DialogoMensagem.aviso(
                    null,
                    "E-mail inválido",
                    "Informe um endereço de e-mail válido.");

            return false;
        }

        if (senha.length < 15 || senha.length > 128) {

            DialogoMensagem.aviso(
                    null,
                    "Senha inválida",
                    "A senha deve possuir entre "
                            + "15 e 128 caracteres.");

            return false;
        }

        if (!Arrays.equals(senha, confirmacao)) {

            DialogoMensagem.aviso(
                    null,
                    "Senhas diferentes",
                    "As senhas informadas não correspondem.");

            return false;
        }

        return true;
    }

    // Protege a senha e realiza o cadastro.
    private static void cadastrar(
            AdministradorRepository repository,
            ProtecaoSenha protecaoSenha,
            String nome,
            String email,
            char[] senha
    ) {
        SwingWorker<Void, Void> worker =
                new SwingWorker<Void, Void>() {

                    @Override
                    protected Void doInBackground() {

                        try {
                            String senhaHash =
                                    protecaoSenha.gerarHash(senha);

                            repository.inserirAdministrador(
                                    nome,
                                    email,
                                    senhaHash
                            );

                            return null;

                        } finally {
                            Arrays.fill(senha, '\0');
                        }
                    }

                    @Override
                    protected void done() {

                        try {
                            get();

                            DialogoMensagem.sucesso(
                                    null,
                                    "Cadastro concluído",
                                    "Administrador cadastrado "
                                            + "com sucesso!"
                            );

                        } catch (InterruptedException e) {

                            Thread.currentThread().interrupt();

                            DialogoErro.exibir(
                                    null,
                                    "confirmar o cadastro",
                                    new RuntimeException(e)
                            );

                        } catch (ExecutionException e) {

                            Throwable causa = e.getCause();

                            RuntimeException erro =
                                    causa instanceof RuntimeException
                                            ? (RuntimeException) causa
                                            : new RuntimeException(causa);

                            DialogoErro.exibir(
                                    null,
                                    "cadastrar o administrador",
                                    erro
                            );
                        }
                    }
                };

        worker.execute();
    }
}
