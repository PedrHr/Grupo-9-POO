package ModelDAO;

import java.util.List;

/** Centraliza a montagem da implementação de persistência das contas. */
public final class ContaDAOFactory {

    private ContaDAOFactory() {
    }

    /**
     * Monta o repositório de contas com as estratégias de persistência das modalidades suportadas.
     * @param persistencias estratégias registradas no ponto de composição
     * @return repositório configurado para as modalidades fornecidas
     */
    public static ContaDAO criar(List<ContaDetalheDAO> persistencias) {
        return new ContaDAO(persistencias);
    }
}
