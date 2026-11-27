
package Infrastructure.Security;

import Security.ProtecaoSenha;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

/**
 * Implementa a proteção de senhas utilizando
 * PBKDF2 com HMAC-SHA256 e salt aleatório.
 */
public final class ProtecaoSenhaPBKDF2
        implements ProtecaoSenha {
    /** Inicializa a implementação de protecao senha pbkdf2. */
    public ProtecaoSenhaPBKDF2() {
    }


    private static final String ALGORITMO =
            "PBKDF2WithHmacSHA256";

    private static final int ITERACOES = 600_000;

    private static final int MAX_ITERACOES = 2_000_000;

    private static final int TAMANHO_SALT = 16;

    private static final int TAMANHO_HASH = 256;

    private final SecureRandom geradorAleatorio =
            new SecureRandom();

    /**
     * Gera um hash protegido com salt aleatório.
     *
     * @param senha senha original
     * @return hash contendo iterações, salt e chave derivada
     * @throws IllegalArgumentException caso a senha seja inválida
     * @throws IllegalStateException caso o algoritmo falhe
     */
    @Override
    public String gerarHash(char[] senha) {

        validarSenha(senha);

        byte[] salt = gerarSalt();

        byte[] hash = calcularHash(
                senha,
                salt,
                ITERACOES
        );

        try {
            return ITERACOES
                    + "$"
                    + codificar(salt)
                    + "$"
                    + codificar(hash);

        } finally {
            Arrays.fill(hash, (byte) 0);
        }
    }

    /**
     * Verifica se a senha corresponde ao hash armazenado.
     *
     * @param senha senha informada pelo usuário
     * @param hashArmazenado hash recuperado do banco
     * @return true se a senha estiver correta
     * @throws IllegalStateException caso o algoritmo falhe
     */
    @Override
    public boolean verificarSenha(
            char[] senha,
            String hashArmazenado
    ) {
        if (senha == null || senha.length == 0
                || hashArmazenado == null
                || hashArmazenado.isBlank()) {

            return false;
        }

        String[] partes = hashArmazenado.split("\\$", -1);

        if (partes.length != 3) {
            return false;
        }

        try {
            int iteracoes = Integer.parseInt(partes[0]);

            if (iteracoes < ITERACOES
                    || iteracoes > MAX_ITERACOES) {

                return false;
            }

            byte[] salt = decodificar(partes[1]);

            byte[] hashOriginal = decodificar(partes[2]);

            if (salt.length != TAMANHO_SALT
                    || hashOriginal.length != TAMANHO_HASH / 8) {

                return false;
            }

            byte[] hashCalculado = calcularHash(
                    senha,
                    salt,
                    iteracoes
            );

            try {
                return MessageDigest.isEqual(
                        hashOriginal,
                        hashCalculado
                );

            } finally {
                Arrays.fill(hashCalculado, (byte) 0);
            }

        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    // Verifica se uma senha foi informada.
    private void validarSenha(char[] senha) {
        if (senha == null || senha.length == 0) {
            throw new IllegalArgumentException(
                    "A senha é obrigatória.");
        }
    }

    // Gera um salt aleatório para cada senha.
    private byte[] gerarSalt() {
        byte[] salt = new byte[TAMANHO_SALT];

        geradorAleatorio.nextBytes(salt);

        return salt;
    }

    // Executa o algoritmo de derivação da chave.
    private byte[] calcularHash(
            char[] senha,
            byte[] salt,
            int iteracoes
    ) {
        PBEKeySpec especificacao = new PBEKeySpec(
                senha,
                salt,
                iteracoes,
                TAMANHO_HASH
        );

        try {
            SecretKeyFactory fabrica =
                    SecretKeyFactory.getInstance(ALGORITMO);

            return fabrica.generateSecret(
                    especificacao).getEncoded();

        } catch (GeneralSecurityException ex) {

            throw new IllegalStateException(
                    "Não foi possível proteger a senha.",
                    ex
            );

        } finally {
            especificacao.clearPassword();
        }
    }

    // Converte os bytes para um texto armazenável.
    private String codificar(byte[] dados) {
        return Base64.getEncoder()
                .encodeToString(dados);
    }

    // Recupera os bytes a partir do texto armazenado.
    private byte[] decodificar(String dados) {
        return Base64.getDecoder()
                .decode(dados);
    }
}

