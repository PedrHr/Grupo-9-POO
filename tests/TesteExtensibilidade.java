import Main.ModuloConta;
import Model.*;
import ModelDAO.*;
import Repository.*;
import Service.*;
import View.RoteadorConta;
import View.SeletorModalidadeConta;
import javax.swing.*;
import java.awt.Component;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/** Exercita uma terceira modalidade sem alterar as classes de domínio ou os casos de uso existentes. */
public final class TesteExtensibilidade {
    private static int verificacoes;
    private static final Conta.TipoConta DIGITAL = new Conta.TipoConta("DIGITAL_TESTE");
    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) throw new AssertionError(descricao);
        verificacoes++;
    }
    private static void falha(Class<? extends Throwable> tipo, Runnable acao) {
        try { acao.run(); } catch (Throwable e) {
            verificar(tipo.isInstance(e), "Exceção inesperada: " + e); return;
        }
        throw new AssertionError("Exceção esperada: " + tipo);
    }

    // Modalidade exclusivamente de demonstração: depósitos válidos acrescentam um bônus de 10%.
    static final class ContaDigital extends Conta {
        private int depositos;
        ContaDigital(Cliente cliente) { this(0, cliente); }
        ContaDigital(double saldo, Cliente cliente) { super(saldo, DIGITAL, cliente); }
        @Override protected boolean efetuarDeposito(double valor) {
            double credito = valor * 1.1;
            if (!Double.isFinite(credito) || !Double.isFinite(getSaldoAtual() + credito)) return false;
            aumentarSaldo(credito);
            depositos++;
            return true;
        }
        @Override protected Object capturarEstadoEspecifico() { return depositos; }
        @Override protected void restaurarEstadoEspecifico(Object estado) { depositos = (Integer) estado; }
    }

    // Estratégia de teste: registra chamadas e simula os detalhes armazenados.
    static final class DetalheDigital implements ContaDetalheDAO {
        int insercoes, atualizacoes, consultas, exclusoes, depositos;
        boolean falharAtualizacao;
        public Conta.TipoConta tipoConta() { return DIGITAL; }
        public Class<? extends Conta> classeConta() { return ContaDigital.class; }
        public void inserir(Connection c, Conta conta) { insercoes++; depositos = ((ContaDigital) conta).depositos; }
        public void atualizar(Connection c, Conta conta) throws SQLException {
            if (falharAtualizacao) throw new SQLException("Falha de teste");
            atualizacoes++; depositos = ((ContaDigital) conta).depositos;
        }
        public Conta buscar(Connection c, int numero, double saldo, Cliente cliente) {
            consultas++;
            ContaDigital conta = new ContaDigital(saldo, cliente);
            conta.setNumeroConta(numero); conta.depositos = depositos;
            return conta;
        }
        public void excluir(Connection c, int numero) { exclusoes++; }
    }

    // Driver JDBC simulado: verifica o encaminhamento de parâmetros e a ordem dos comandos,
    // não substitui um teste de integração contra o MySQL real.
    static final class BancoSimulado implements Driver {
        String tipo;
        double saldo;
        boolean existeCliente, existeConta, possuiTransacoes;
        int commits, rollbacks;
        final List<String> comandos = new ArrayList<>();
        final String url = "jdbc:systembank-teste:ocp";
        @SuppressWarnings("unchecked")
        private static <T> T proxy(Class<T> classe, java.lang.reflect.InvocationHandler h) {
            return (T) Proxy.newProxyInstance(classe.getClassLoader(), new Class<?>[]{classe}, h);
        }
        public Connection connect(String u, Properties props) {
            if (!acceptsURL(u)) return null;
            return proxy(Connection.class, (obj, m, a) -> switch (m.getName()) {
                case "prepareStatement" -> preparar((String) a[0]);
                case "setAutoCommit", "close" -> null;
                case "commit" -> { commits++; yield null; }
                case "rollback" -> { rollbacks++; yield null; }
                default -> throw new AssertionError("Connection: " + m.getName());
            });
        }
        private PreparedStatement preparar(String original) {
            String sql = original.toUpperCase(Locale.ROOT);
            Map<Integer,Object> valores = new HashMap<>();
            return proxy(PreparedStatement.class, (obj, m, a) -> {
                String nome = m.getName();
                if (nome.startsWith("set")) { valores.put((Integer) a[0], a[1]); return null; }
                return switch (nome) {
                    case "close" -> null;
                    case "getGeneratedKeys" -> resultado(Map.of("1", sql.startsWith("INSERT INTO CLIENTE") ? 1 : 42));
                    case "executeUpdate" -> {
                        comandos.add(sql);
                        if (sql.startsWith("INSERT INTO CLIENTE")) existeCliente = true;
                        else if (sql.startsWith("INSERT INTO CONTA")) {
                            existeConta = true; tipo = (String) valores.get(2); saldo = (Double) valores.get(1);
                        } else if (sql.startsWith("UPDATE CONTA SET SALDOATUAL")) saldo = (Double) valores.get(1);
                        else if (sql.startsWith("DELETE FROM CONTA WHERE")) existeConta = false;
                        else if (sql.startsWith("DELETE FROM CLIENTE")) existeCliente = false;
                        else throw new AssertionError(sql);
                        yield 1;
                    }
                    case "executeQuery" -> {
                        comandos.add(sql);
                        if (sql.startsWith("SELECT IDCLIENTE FROM CLIENTE")) yield resultado(existeCliente ? Map.of("IDCLIENTE",1) : null);
                        if (sql.startsWith("SELECT IDTRANSACAO")) yield resultado(possuiTransacoes ? Map.of("IDTRANSACAO",1) : null);
                        if (sql.startsWith("SELECT NUMEROCONTA")) yield resultado(existeConta ? Map.of("NUMEROCONTA",42,"SALDOATUAL",saldo,"TIPO",tipo) : null);
                        throw new AssertionError(sql);
                    }
                    default -> throw new AssertionError("PreparedStatement: " + nome);
                };
            });
        }
        private ResultSet resultado(Map<String,Object> linha) {
            boolean[] lido = {false};
            return proxy(ResultSet.class, (obj,m,a) -> {
                if (m.getName().equals("next")) { boolean tem = linha != null && !lido[0]; lido[0] = true; return tem; }
                if (m.getName().equals("close")) return null;
                Object valor = linha.get(String.valueOf(a[0]).toUpperCase(Locale.ROOT));
                return switch(m.getName()) {
                    case "getInt" -> ((Number) valor).intValue();
                    case "getDouble" -> ((Number) valor).doubleValue();
                    case "getString" -> (String) valor;
                    case "getBigDecimal" -> BigDecimal.valueOf(((Number) valor).doubleValue());
                    default -> throw new AssertionError("ResultSet: " + m.getName());
                };
            });
        }
        public boolean acceptsURL(String u) { return url.equals(u); }
        public DriverPropertyInfo[] getPropertyInfo(String u, Properties p) { return new DriverPropertyInfo[0]; }
        public int getMajorVersion() { return 1; }
        public int getMinorVersion() { return 0; }
        public boolean jdbcCompliant() { return false; }
        public Logger getParentLogger() { return Logger.getGlobal(); }
    }

    public static void main(String[] args) throws Exception {
        verificar(DIGITAL.equals(Conta.TipoConta.valueOf("DIGITAL_TESTE")), "Identificador aberto comparável por valor");
        falha(IllegalArgumentException.class, () -> new Conta.TipoConta("inválido"));
        DetalheDigital detalhe = new DetalheDigital();
        List<ModuloConta> modulos = List.of(
                new ModuloConta(new ContaCorrenteDetalheDAO(), ContaCorrente::new, ctx -> (cl,c) -> {}),
                new ModuloConta(new ContaPoupancaDetalheDAO(), ContaPoupanca::new, ctx -> (cl,c) -> {}),
                new ModuloConta(detalhe, ContaDigital::new, ctx -> (cl,c) -> verificar(c instanceof ContaDigital, "Rota da terceira modalidade")));
        ContaDAO dao = ContaDAOFactory.criar(modulos.stream().map(ModuloConta::persistencia).toList());
        falha(IllegalArgumentException.class, () -> new ContaDAO(List.of(detalhe, new DetalheDigital())));
        ClienteAdminDAO admin = new ClienteAdminDAO(dao);
        CadastroClienteService cadastro = new CadastroClienteService(admin, modulos.stream().collect(Collectors.toUnmodifiableMap(ModuloConta::tipoConta, ModuloConta::fabrica)));
        verificar(cadastro.modalidadesDisponiveis().size() == 3, "Terceira modalidade no cadastro");
        SwingUtilities.invokeAndWait(() -> {
            SeletorModalidadeConta seletor = new SeletorModalidadeConta(cadastro.modalidadesDisponiveis());
            verificar(seletor.getComponentCount() == 3, "Formulário cria três opções sem alteração de tela");
            for (Component c : seletor.getComponents()) if (c instanceof JRadioButton r && r.getText().contains("digital")) r.doClick();
            verificar(seletor.selecionada().equals(DIGITAL), "Seleção dinâmica");
            seletor.setEnabled(false);
            verificar(Arrays.stream(seletor.getComponents()).noneMatch(Component::isEnabled), "Opções bloqueadas durante cadastro");
        });
        BancoSimulado banco = new BancoSimulado();
        DriverManager.registerDriver(banco);
        String anterior = System.getProperty("db.url");
        System.setProperty("db.url", banco.url);
        try {
            ClienteResumo resumo = cadastro.cadastrarCliente("Ana Silva", "12345678901", "Rua A", "ana@example.com", "teste", DIGITAL);
            verificar(resumo.getTipoConta().equals(DIGITAL.name()) && detalhe.insercoes == 1, "Cadastro usa estratégia nova");
            verificar(banco.tipo.equals(DIGITAL.name()) && banco.commits == 1, "Código persistido e transação confirmada");
            Cliente titular = new Cliente("Ana Silva", "12345678901", "Rua A", "ana@example.com", "teste");
            titular.setIdCliente(resumo.getIdCliente());
            Conta conta = dao.buscarConta(titular);
            verificar(conta instanceof ContaDigital && detalhe.consultas == 1, "Consulta reconstrói nova subclasse");
            RoteadorConta roteador = new RoteadorConta(modulos.stream().collect(Collectors.toUnmodifiableMap(ModuloConta::tipoConta, m -> m.apresentacao().apply(null))));
            roteador.abrir(titular, conta);
            MovimentacaoContaService movimentacoes = new MovimentacaoContaService(dao);
            verificar(movimentacoes.depositar(conta, 100).equals(Conta.MENSAGEM_DEPOSITO_SUCESSO), "Depósito usa regra polimórfica");
            verificar(Math.abs(conta.getSaldoAtual()-110) < 0.000001 && detalhe.atualizacoes == 1, "Bônus e atualização específica");
            verificar(movimentacoes.depositar(conta, -1).equals(Conta.MENSAGEM_DEPOSITO_INVALIDO) && detalhe.atualizacoes == 1, "Template rejeita valor sem acessar DAO");
            detalhe.falharAtualizacao = true;
            falha(RepositoryException.class, () -> movimentacoes.depositar(conta, 10));
            verificar(Math.abs(conta.getSaldoAtual()-110) < 0.000001 && ((ContaDigital)conta).depositos == 1, "Falha de persistência restaura saldo e atributo específico");
            detalhe.falharAtualizacao = false;
            banco.saldo = conta.getSaldoAtual(); // o JDBC simulado não implementa rollback de dados
            verificar(admin.excluirCliente(1) == ResultadoExclusaoCliente.POSSUI_SALDO && detalhe.exclusoes == 0, "Saldo impede exclusão de nova modalidade");
            verificar(movimentacoes.sacar(conta, conta.getSaldoAtual()).equals(Conta.MENSAGEM_SAQUE_SUCESSO), "Saque herdado funciona");
            banco.possuiTransacoes = true;
            verificar(admin.excluirCliente(1) == ResultadoExclusaoCliente.POSSUI_TRANSACOES && detalhe.exclusoes == 0, "Histórico impede exclusão");
            banco.possuiTransacoes = false;
            verificar(admin.excluirCliente(1) == ResultadoExclusaoCliente.EXCLUIDO && detalhe.exclusoes == 1, "Exclusão delegada à nova estratégia");
            verificar(!banco.existeConta && !banco.existeCliente, "Registro comum e cliente excluídos");
            verificar(banco.rollbacks >= 3, "Tentativas rejeitadas e falha acionam rollback");
            falha(IllegalArgumentException.class, () -> cadastro.cadastrarCliente("Ana Silva", "12345678901", "Rua A", "ana@example.com", "teste", new Conta.TipoConta("NAO_REGISTRADA")));
            falha(IllegalArgumentException.class, () -> new RoteadorConta(Map.of()).abrir(titular, conta));
            CadastroClienteService fabricaErrada = new CadastroClienteService(admin, Map.of(DIGITAL, ContaCorrente::new));
            falha(IllegalStateException.class, () -> fabricaErrada.cadastrarCliente("Ana Silva", "12345678901", "Rua A", "ana@example.com", "teste", DIGITAL));
            verificar(PoliticaExclusaoConta.avaliar(BigDecimal.ZERO, false) == ResultadoExclusaoCliente.EXCLUIDO, "Política isolada do SQL");
        } finally {
            DriverManager.deregisterDriver(banco);
            if (anterior == null) System.clearProperty("db.url"); else System.setProperty("db.url", anterior);
        }
        System.out.println("OK: " + verificacoes + " verificações de extensibilidade (JDBC simulado).");
    }
}
