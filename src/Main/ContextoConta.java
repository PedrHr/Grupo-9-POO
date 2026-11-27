package Main;

import Controller.ContaCorrenteController;
import Controller.ContaPoupancaController;
import Controller.TransacaoController;
import Repository.ContaRepository;
import Service.MovimentacaoContaService;

/**
 * Dependências disponíveis às estratégias de apresentação registradas na composição.
 * @param repositorio repositório genérico
 * @param movimentacoes serviço genérico de movimentações
 * @param correntes controller de correntes
 * @param poupancas controller de poupanças
 * @param transacoes controller de transferências
 */
public record ContextoConta(ContaRepository repositorio, MovimentacaoContaService movimentacoes,
        ContaCorrenteController correntes, ContaPoupancaController poupancas, TransacaoController transacoes) {
    /**
     * Agrupa as dependências das telas bancárias.
     * @param repositorio repositório genérico de contas
     * @param movimentacoes serviço de movimentação genérico
     * @param correntes controller específico de contas correntes
     * @param poupancas controller específico de contas poupanças
     * @param transacoes controller de transferências
     */
    public ContextoConta {}
}
