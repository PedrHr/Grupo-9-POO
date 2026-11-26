
package Security;

/**
 * Define o contrato para proteção e verificação
 * de senhas utilizadas pelo sistema.
 */
public interface ProtecaoSenha {

    /**
     * Gera uma representação protegida da senha.
     *
     * @param senha senha original
     * @return hash contendo os parâmetros necessários
     * para a verificação da senha
     * @throws IllegalArgumentException caso a senha seja inválida
     */
    String gerarHash(char[] senha);

    /**
     * Verifica se uma senha corresponde ao hash armazenado.
     *
     * @param senha senha informada pelo usuário
     * @param hashArmazenado hash recuperado do banco de dados
     * @return true se a senha corresponder ao hash
     */
    boolean verificarSenha(
            char[] senha,
            String hashArmazenado
    );
}
