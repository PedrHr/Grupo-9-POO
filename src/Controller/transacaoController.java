package Controller;

import Model.Transacao;
import ModelDAO.extratoDAO;
import ModelDAO.transacaoDAO;
import Repository.ExtratoRepository;
import Repository.TransferenciaRepository;
import Service.TransferenciaService;

import java.util.List;
import java.util.Objects;

/** Encaminha as solicitações de transferência e extrato aos contratos específicos. */
public class transacaoController {

    private final TransferenciaService transferenciaService;
    private final ExtratoRepository extratoRepository;

    /** Monta as implementações padrão utilizadas pela aplicação. */
    public transacaoController() {
        this(new transacaoDAO(), new extratoDAO());
    }

    /** Recebe separadamente as dependências de transferência e de extrato. */
    public transacaoController(
            TransferenciaRepository transferenciaRepository,
            ExtratoRepository extratoRepository
    ) {
        this.transferenciaService = new TransferenciaService(transferenciaRepository);
        this.extratoRepository = Objects.requireNonNull(extratoRepository, "O repositório de extrato é obrigatório.");
    }

    public String adicionarTransacao(Transacao transacao) {
        return transferenciaService.realizarTransferencia(transacao);
    }

    public List<Transacao> buscarExtrato(int numeroConta) {
        return extratoRepository.buscarExtrato(numeroConta);
    }
}
