package Main;

import Controller.clienteController;
import Controller.contaCorrenteController;
import Controller.contaPoupancaController;
import Controller.transacaoController;
import ModelDAO.ContaDAOFactory;
import ModelDAO.clienteDAO;
import ModelDAO.extratoDAO;
import ModelDAO.transacaoDAO;
import Service.MovimentacaoContaService;
import Service.TransferenciaService;
import Repository.ClienteRepository;
import Repository.ContaCorrenteRepository;
import Repository.ExtratoRepository;
import Repository.TransferenciaRepository;
import View.panelLogin;

import javax.swing.SwingUtilities;

/**
 * Ponto de composição da aplicação: instancia os adaptadores externos,
 * injeta os contratos nos controllers e inicia a interface Swing.
 */
public final class BancoApplication {

    private BancoApplication() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(BancoApplication::iniciar);
    }

    private static void iniciar() {
        // Adaptadores de persistência (detalhes externos).
        ClienteRepository clienteRepository = new clienteDAO();
        ContaCorrenteRepository contaRepository = ContaDAOFactory.criar();
        TransferenciaRepository transferenciaRepository = new transacaoDAO();
        ExtratoRepository extratoRepository = new extratoDAO();

        // Controllers recebem contratos, não classes JDBC concretas.
        clienteController clientes = new clienteController(clienteRepository);
        MovimentacaoContaService movimentacaoContas = new MovimentacaoContaService(contaRepository);
        contaCorrenteController contasCorrentes = new contaCorrenteController(contaRepository, movimentacaoContas);
        contaPoupancaController contasPoupanca = new contaPoupancaController(contaRepository, movimentacaoContas);
        TransferenciaService transferenciaService = new TransferenciaService(transferenciaRepository);
        transacaoController transacoes = new transacaoController(transferenciaService, extratoRepository);

        // A camada de apresentação recebe somente os controllers de que precisa.
        new panelLogin(clientes, contasCorrentes, contasPoupanca, transacoes);
    }
}
