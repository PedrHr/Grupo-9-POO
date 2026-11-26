
package View;

/**
 * Centraliza as mensagens de validação
 * apresentadas nas interfaces do sistema.
 */
public final class MensagensValidacao {

    private MensagensValidacao() {
    }

    /**
     * @return mensagem para campos obrigatórios vazios
     */
    public static String camposVazios() {
        return "Preencha todos os campos obrigatórios.";
    }

    /**
     * @param campo nome do campo obrigatório
     * @return mensagem de preenchimento obrigatório
     */
    public static String campoObrigatorio(
            String campo
    ) {
        return "Preencha o campo " + campo + ".";
    }

    /**
     * @return mensagem para valores monetários inválidos
     */
    public static String valorInvalido() {
        return "Informe um valor positivo "
                + "com até duas casas decimais.";
    }

    /**
     * @return mensagem para credenciais incorretas
     */
    public static String credenciaisInvalidas() {
        return "E-mail ou senha incorretos.";
    }

    /**
     * @return mensagem para CPF com quantidade inválida de dígitos
     */
    public static String cpfInvalido() {
        return "O CPF deve conter 11 dígitos.";
    }

    /**
     * @return mensagem para chave de transação inválida
     */
    public static String chaveInvalida() {
        return "Informe uma chave de transação válida.";
    }

    /**
     * @return mensagem para dados bancários desatualizados
     */
    public static String dadosDesatualizados() {
        return "Atualize os dados antes de "
                + "realizar uma operação.";
    }
}
