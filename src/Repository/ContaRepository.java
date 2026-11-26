package Repository;

import Model.Cliente;
import Model.Conta;

/** Define as operações comuns de persistência das contas bancárias. */
public interface ContaRepository {

    String inserirConta(Conta conta);

    String inserirDeposito(Conta conta);

    String sacarValor(Conta conta);

    Conta buscarConta(Cliente cliente);
}
