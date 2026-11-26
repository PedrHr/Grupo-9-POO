package Controller;

import Model.Transacao;
import ModelDAO.transacaoDAO;
import Service.TransferenciaService;

import java.util.List;

/** Encaminha as solicitações de transferência e extrato para os componentes responsáveis. */
public class transacaoController {

    private final transacaoDAO transacaoDAO;
    private final TransferenciaService transferenciaService;

    public transacaoController() {
        this(new transacaoDAO());
    }

    public transacaoController(transacaoDAO transacaoDAO) {
        this.transacaoDAO = transacaoDAO;
        this.transferenciaService = new TransferenciaService(transacaoDAO);
    }

    public String adicionarTransacao(Transacao transacao) {
        return transferenciaService.realizarTransferencia(transacao);
    }

    public List<Transacao> buscarExtrato(int numeroConta) {
        return transacaoDAO.buscarExtrato(numeroConta);
    }
}
