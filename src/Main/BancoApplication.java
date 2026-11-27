
package Main;

import Controller.AdministradorController;
import Controller.ClienteAdminController;
import Controller.ClienteController;
import Controller.ContaCorrenteController;
import Controller.ContaPoupancaController;
import Controller.TransacaoController;

import Infrastructure.Security.ProtecaoSenhaPBKDF2;

import ModelDAO.AdministradorDAO;
import ModelDAO.ClienteAdminDAO;
import ModelDAO.ContaDAOFactory;
import ModelDAO.ClienteDAO;
import ModelDAO.ExtratoDAO;
import ModelDAO.TransacaoDAO;

import Repository.AdministradorRepository;
import Repository.ClienteAdminRepository;
import Repository.ClienteRepository;
import Repository.ExtratoRepository;
import Repository.TransferenciaRepository;

import Security.ProtecaoSenha;

import Service.AdministradorService;
import Service.CadastroClienteService;
import Model.ContaCorrente;
import Model.ContaPoupanca;
import java.util.List;
import java.util.stream.Collectors;
import ModelDAO.ContaDAO;
import ModelDAO.ContaCorrenteDetalheDAO;
import ModelDAO.ContaPoupancaDetalheDAO;
import View.PanelConta;
import View.PanelPoupanca;
import View.RoteadorConta;
import Service.ChaveTransacaoService;
import Service.ClienteAdminService;
import Service.MovimentacaoContaService;
import Service.TransferenciaService;

import View.PanelLogin;
import View.TemaVisual;

import javax.swing.SwingUtilities;

/**
 * Ponto de composição da aplicação.
 * Responsável pela configuração das dependências
 * e inicialização da interface gráfica.
 */
public final class BancoApplication {

    private BancoApplication() {
    }

    /**
     * Inicializa a aplicação bancária.
     *
     * @param args argumentos de inicialização
     */
    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                BancoApplication::iniciar);
    }

    // Configura a aplicação e exibe o login.
    private static void iniciar() {

        TemaVisual.aplicar();

        // Repositórios do sistema bancário.
        ClienteRepository clienteRepository =
                new ClienteDAO();

        // Único registro de modalidades. Novos módulos não alteram os casos de uso.
        List<ModuloConta> modulos = List.of(
                new ModuloConta(new ContaCorrenteDetalheDAO(), ContaCorrente::new,
                        contexto -> (cliente, conta) -> PanelConta.exibir(cliente, (ContaCorrente) conta,
                                contexto.correntes(), contexto.transacoes())),
                new ModuloConta(new ContaPoupancaDetalheDAO(), ContaPoupanca::new,
                        contexto -> (cliente, conta) -> PanelPoupanca.exibir(cliente, (ContaPoupanca) conta,
                                contexto.poupancas())));
        ContaDAO contaRepository = ContaDAOFactory.criar(
                modulos.stream().map(ModuloConta::persistencia).toList());

        TransferenciaRepository transferenciaRepository =
                new TransacaoDAO();

        ExtratoRepository extratoRepository =
                new ExtratoDAO();

        // Repositórios administrativos.
        AdministradorRepository administradorRepository =
                new AdministradorDAO();

        ClienteAdminRepository clienteAdminRepository =
                new ClienteAdminDAO(contaRepository);

        // Proteção das senhas administrativas.
        ProtecaoSenha protecaoSenha =
                new ProtecaoSenhaPBKDF2();

        // Serviços bancários.
        MovimentacaoContaService movimentacaoContas =
                new MovimentacaoContaService(
                        contaRepository);

        TransferenciaService transferenciaService =
                new TransferenciaService(
                        transferenciaRepository);

        // Serviços administrativos.
        AdministradorService administradorService =
                new AdministradorService(
                        administradorRepository,
                        protecaoSenha
                );

        CadastroClienteService cadastroClienteService = new CadastroClienteService(
                clienteAdminRepository, modulos.stream().collect(Collectors.toUnmodifiableMap(
                        ModuloConta::tipoConta, ModuloConta::fabrica)));

        ClienteAdminService clienteAdminService =
                new ClienteAdminService(
                        clienteAdminRepository,
                        administradorService,
                        cadastroClienteService
                );

        // Controllers bancários.
        ClienteController clientes =
                new ClienteController(
                        clienteRepository, cadastroClienteService);

        ContaCorrenteController contasCorrentes =
                new ContaCorrenteController(
                        contaRepository,
                        movimentacaoContas,
                        new ChaveTransacaoService(contaRepository)
                );

        ContaPoupancaController contasPoupanca =
                new ContaPoupancaController(
                        contaRepository,
                        movimentacaoContas
                );

        TransacaoController transacoes =
                new TransacaoController(
                        transferenciaService,
                        extratoRepository
                );

        // Controllers administrativos.
        AdministradorController administradores =
                new AdministradorController(
                        administradorService);

        ClienteAdminController gerenciamentoClientes =
                new ClienteAdminController(
                        clienteAdminService);

        ContextoConta contexto = new ContextoConta(contaRepository, movimentacaoContas,
                contasCorrentes, contasPoupanca, transacoes);
        RoteadorConta roteador = new RoteadorConta(modulos.stream().collect(Collectors.toUnmodifiableMap(
                ModuloConta::tipoConta, modulo -> modulo.apresentacao().apply(contexto))));

        // Inicialização da interface gráfica.
        new PanelLogin(
                clientes,
                contaRepository,
                roteador,
                administradores,
                gerenciamentoClientes
        );
    }
}
