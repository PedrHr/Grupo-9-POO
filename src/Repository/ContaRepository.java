package Repository;

import Model.Cliente;
import Model.Conta;

/** Define as operações comuns de cadastro, atualização e consulta de contas. */
public interface ContaRepository {

    /**
     * Cadastra uma conta e seus detalhes específicos.
     *
     * @param conta conta que será cadastrada
     * @throws NullPointerException se a conta for nula
     * @throws IllegalArgumentException se os identificadores forem inválidos ou não houver estratégia registrada
     * @throws RepositoryException se a persistência falhar
     */
    void inserirConta(Conta conta);

    /**
     * Persiste o estado atualizado de uma conta, incluindo seus detalhes específicos.
     *
     * @param conta conta atualizada
     * @throws NullPointerException se a conta for nula
     * @throws IllegalArgumentException se os identificadores forem inválidos ou não houver estratégia registrada
     * @throws RepositoryException se a atualização falhar
     */
    void atualizarConta(Conta conta);

    /**
     * Busca a conta associada ao cliente.
     *
     * @param cliente proprietário da conta
     * @return conta encontrada ou null quando o cliente ainda não possui conta
     * @throws NullPointerException se o cliente for nulo
     * @throws IllegalArgumentException se o cliente não tiver identificador válido
     * @throws RepositoryException se a consulta falhar ou os dados persistidos forem inconsistentes
     */
    Conta buscarConta(Cliente cliente);
}
