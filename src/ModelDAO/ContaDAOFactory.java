package ModelDAO;

import java.util.List;

/** Centraliza o registro das estratégias de persistência de cada tipo de conta. */
public final class ContaDAOFactory {

    private ContaDAOFactory() {
    }

    public static contaDAO criar() {
        List<ContaDetalheDAO> persistencias = List.of(
                new ContaCorrenteDetalheDAO(),
                new ContaPoupancaDetalheDAO()
        );
        return new contaDAO(persistencias);
    }
}
