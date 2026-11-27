package Main;

import Model.Cliente;
import Model.Conta;
import ModelDAO.ContaDetalheDAO;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Agrupa os pontos de extensão de uma modalidade para registro no ponto de composição.
 * @param persistencia estratégia de persistência
 * @param fabrica função de criação da conta
 * @param apresentacao configuração da rota visual
 */
public record ModuloConta(ContaDetalheDAO persistencia, Function<Cliente, Conta> fabrica,
        Function<ContextoConta, BiConsumer<Cliente, Conta>> apresentacao) {
    /**
     * Cria um módulo de abertura, persistência e apresentação.
     * @param persistencia estratégia de persistência
     * @param fabrica função de criação de uma conta nova
     * @param apresentacao função que configura a abertura da tela a partir das dependências
     */
    public ModuloConta {
        Objects.requireNonNull(persistencia);
        Objects.requireNonNull(fabrica);
        Objects.requireNonNull(apresentacao);
    }

    /**
     * Identificador da modalidade, derivado da estratégia de persistência.
     * @return identificador estável
     */
    public Conta.TipoConta tipoConta() { return persistencia.tipoConta(); }
}
