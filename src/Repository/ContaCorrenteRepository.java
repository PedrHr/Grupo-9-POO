package Repository;

import Model.contaCorrente;

/** Estende o contrato de contas com operações exclusivas da conta corrente. */
public interface ContaCorrenteRepository extends ContaRepository {

    String adicionarChaveTransacao(contaCorrente conta);
}
