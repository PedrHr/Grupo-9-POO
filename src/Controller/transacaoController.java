package Controller;

import Model.Transacao;
import Repository.ExtratoRepository;
import Service.TransferenciaService;

import java.util.List;
import java.util.Objects;

/** Recebe solicitações da apresentação e as encaminha aos casos de uso e portas. */
public class transacaoController {

    private final TransferenciaService transferenciaService;
    private final ExtratoRepository extratoRepository;

    public transacaoController(
            TransferenciaService transferenciaService,
            ExtratoRepository extratoRepository
    ) {
        this.transferenciaService = Objects.requireNonNull(transferenciaService,
                "O caso de uso de transferência é obrigatório.");
        this.extratoRepository = Objects.requireNonNull(extratoRepository,
                "O repositório de extrato é obrigatório.");
    }

    public String adicionarTransacao(Transacao transacao) {
        return transferenciaService.realizarTransferencia(transacao);
    }

    public List<Transacao> buscarExtrato(int numeroConta) {
        return extratoRepository.buscarExtrato(numeroConta);
    }
}
