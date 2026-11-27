package Controller;

import Model.Transacao;
import Repository.ExtratoRepository;
import Service.TransferenciaService;

import java.util.List;
import java.util.Objects;

/** Recebe solicitações da apresentação e as encaminha aos casos de uso e portas. */
public class TransacaoController {

    private final TransferenciaService transferenciaService;
    private final ExtratoRepository extratoRepository;

    /**
     * Inicializa o controller de transações com o serviço de transferências e a consulta de extrato.
     * @param transferenciaService caso de uso de transferência
     * @param extratoRepository repositório de consulta ao histórico
     * @throws NullPointerException se um argumento obrigatório for nulo
     */
    public TransacaoController(
            TransferenciaService transferenciaService,
            ExtratoRepository extratoRepository
    ) {
        this.transferenciaService = Objects.requireNonNull(transferenciaService,
                "O caso de uso de transferência é obrigatório.");
        this.extratoRepository = Objects.requireNonNull(extratoRepository,
                "O repositório de extrato é obrigatório.");
    }

    /**
     * Encaminha os dados ao caso de uso de transferência.
     * @param transacao dados da transferência
     * @return mensagem que informa o resultado da transferência
     * @throws Repository.RepositoryException se ocorrer falha de persistência
     */
    public String adicionarTransacao(Transacao transacao) {
        return transferenciaService.realizarTransferencia(transacao);
    }

    /**
     * Consulta as transferências associadas ao número de conta informado.
     * @param numeroConta número da conta
     * @return lista de transferências, vazia quando não houver registros
     * @throws Repository.RepositoryException se ocorrer falha de persistência
     */
    public List<Transacao> buscarExtrato(int numeroConta) {
        return extratoRepository.buscarExtrato(numeroConta);
    }
}
