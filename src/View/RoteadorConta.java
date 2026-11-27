package View;

import Model.Cliente;
import Model.Conta;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;

/** Encaminha a abertura da tela da conta à estratégia de apresentação registrada. */
public final class RoteadorConta {
    private final Map<Conta.TipoConta, BiConsumer<Cliente, Conta>> rotas;

    /**
     * Recebe as rotas fornecidas no ponto de composição.
     * @param rotas ações de abertura por modalidade
     */
    public RoteadorConta(Map<Conta.TipoConta, BiConsumer<Cliente, Conta>> rotas) {
        this.rotas = Map.copyOf(rotas);
    }

    /**
     * Abre a apresentação registrada para a conta.
     * @param cliente cliente autenticado
     * @param conta conta localizada
     * @throws IllegalArgumentException se não houver apresentação registrada
     */
    public void abrir(Cliente cliente, Conta conta) {
        Objects.requireNonNull(cliente);
        Objects.requireNonNull(conta);
        var rota = rotas.get(conta.getTipoConta());
        if (rota == null) throw new IllegalArgumentException("Tela não registrada para " + conta.getTipoConta());
        rota.accept(cliente, conta);
    }
}
