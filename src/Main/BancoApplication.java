package Main;

import Controller.ClienteController;
import Controller.ContaCorrenteController;
import Controller.ContaPoupancaController;
import Controller.TransacaoController;
import ModelDAO.ContaDAOFactory;
import ModelDAO.ClienteDAO;
import ModelDAO.ExtratoDAO;
import ModelDAO.TransacaoDAO;
import Service.MovimentacaoContaService;
import Service.TransferenciaService;
import Repository.ClienteRepository;
import Repository.ContaCorrenteRepository;
import Repository.ExtratoRepository;
import Repository.TransferenciaRepository;
import View.PanelLogin;
import View.TemaVisual;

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
        TemaVisual.aplicar();
        // Adaptadores de persistência (detalhes externos).
        ClienteRepository clienteRepository = new ClienteDAO();
        ContaCorrenteRepository contaRepository = ContaDAOFactory.criar();
        TransferenciaRepository transferenciaRepository = new TransacaoDAO();
        ExtratoRepository extratoRepository = new ExtratoDAO();

        // Controllers recebem contratos, não classes JDBC concretas.
        ClienteController clientes = new ClienteController(clienteRepository);
        MovimentacaoContaService movimentacaoContas = new MovimentacaoContaService(contaRepository);
        ContaCorrenteController contasCorrentes = new ContaCorrenteController(
                contaRepository, movimentacaoContas);
        ContaPoupancaController contasPoupanca = new ContaPoupancaController(
                contaRepository, movimentacaoContas);
        TransferenciaService transferenciaService = new TransferenciaService(transferenciaRepository);
        TransacaoController transacoes = new TransacaoController(
                transferenciaService,
                extratoRepository
        );

        // A camada de apresentação recebe somente os controllers de que precisa.
        new PanelLogin(clientes, contasCorrentes, contasPoupanca, transacoes);
    }
}
