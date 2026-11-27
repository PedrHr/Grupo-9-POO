
package View;

/**
 * Centraliza as mensagens de validação
 * apresentadas nas interfaces do sistema.
 */
public final class MensagensValidacao {

    private MensagensValidacao() {
    }

    /**
     * Retorna mensagem para campos obrigatórios vazios.
     *
     * @return mensagem para campos obrigatórios vazios
     */
    public static String camposVazios() {
        return "Preencha todos os campos obrigatórios.";
    }

    /**
     * Produz a mensagem de validação para o campo indicado.
     *
     * @param campo nome do campo obrigatório
     * @return mensagem de preenchimento obrigatório
     */
    public static String campoObrigatorio(
            String campo
    ) {
        return "Preencha o campo " + campo + ".";
    }

    /**
     * Retorna mensagem para valores monetários inválidos.
     *
     * @return mensagem para valores monetários inválidos
     */
    public static String valorInvalido() {
        return "Informe um valor positivo "
                + "com até duas casas decimais.";
    }

    /**
     * Retorna mensagem para credenciais incorretas.
     *
     * @return mensagem para credenciais incorretas
     */
    public static String credenciaisInvalidas() {
        return "E-mail ou senha incorretos.";
    }

    /**
     * Retorna mensagem para CPF com quantidade inválida de dígitos.
     *
     * @return mensagem para CPF com quantidade inválida de dígitos
     */
    public static String cpfInvalido() {
        return "O CPF deve conter 11 dígitos.";
    }

    /**
     * Retorna mensagem para chave de transação inválida.
     *
     * @return mensagem para chave de transação inválida
     */
    public static String chaveInvalida() {
        return "Informe uma chave de transação válida.";
    }

    /**
     * Retorna mensagem para dados bancários desatualizados.
     *
     * @return mensagem para dados bancários desatualizados
     */
    public static String dadosDesatualizados() {
        return "Atualize os dados antes de "
                + "realizar uma operação.";
    }
}
