package Repository;

import Model.Cliente;
import Model.ClienteResumo;
import Model.Conta;

/** Porta de saída para a abertura atômica de uma conta vinculada a um cliente. */
public interface CadastroClienteRepository {
    /**
     * Persiste cliente e conta na mesma transação, sem cadastro parcial.
     * @param cliente cliente a cadastrar
     * @param conta conta vinculada ao mesmo cliente
     * @return resumo com os identificadores gerados
     * @throws RepositoryException se a persistência falhar ou o resultado for indeterminado
     */
    ClienteResumo cadastrarCliente(Cliente cliente, Conta conta);
}
