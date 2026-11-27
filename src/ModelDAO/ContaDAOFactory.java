package ModelDAO;

import Repository.ContaCorrenteRepository;

import java.util.List;

/** Centraliza a montagem da implementação de persistência das contas. */
public final class ContaDAOFactory {

    private ContaDAOFactory() {
    }

    /**
     * Monta o repositório de contas com as estratégias de persistência das modalidades suportadas.
     * @return repositório configurado para contas correntes e poupanças
     */
    public static ContaCorrenteRepository criar() {
        List<ContaDetalheDAO> persistencias = List.of(
                new ContaCorrenteDetalheDAO(),
                new ContaPoupancaDetalheDAO()
        );
        return new ContaDAO(persistencias);
    }
}
