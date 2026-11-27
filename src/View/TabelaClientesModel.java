
package View;

import Model.ClienteResumo;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Modelo responsável por organizar os dados
 * apresentados na tabela administrativa de clientes.
 */
public final class TabelaClientesModel
        extends AbstractTableModel {
    /** Inicializa o modelo de tabela vazio. */
    public TabelaClientesModel() {
    }


    private static final long serialVersionUID = 1L;

    private static final String[] COLUNAS = {
            "ID",
            "Nome",
            "CPF",
            "Número da conta",
            "Tipo de conta"
    };

    private final transient List<ClienteResumo> clientes =
            new ArrayList<>();

    /**
     * Atualiza os clientes apresentados na tabela.
     *
     * @param novosClientes clientes que serão apresentados
     */
    public void atualizarClientes(
            List<ClienteResumo> novosClientes
    ) {
        List<ClienteResumo> copia = new ArrayList<>(
                Objects.requireNonNull(novosClientes));

        clientes.clear();

        clientes.addAll(copia);

        fireTableDataChanged();
    }

    /**
     * Recupera o cliente correspondente à linha informada.
     *
     * @param linha índice da linha no modelo
     * @return cliente correspondente ou null
     * caso a linha seja inválida
     */
    public ClienteResumo getCliente(int linha) {

        if (linha < 0 || linha >= clientes.size()) {
            return null;
        }

        return clientes.get(linha);
    }

    /**
     * @return quantidade de clientes apresentados
     */
    @Override
    public int getRowCount() {
        return clientes.size();
    }

    /**
     * @return quantidade de colunas da tabela
     */
    @Override
    public int getColumnCount() {
        return COLUNAS.length;
    }

    /**
     * Recupera o nome da coluna informada.
     *
     * @param coluna índice da coluna
     * @return nome da coluna
     */
    @Override
    public String getColumnName(int coluna) {
        return COLUNAS[coluna];
    }

    /**
     * Define o tipo dos dados de cada coluna.
     *
     * @param coluna índice da coluna
     * @return classe correspondente ao tipo do dado
     */
    @Override
    public Class<?> getColumnClass(int coluna) {

        return switch (coluna) {

            case 0, 3 -> Integer.class;

            default -> String.class;
        };
    }

    /**
     * Recupera o valor apresentado em determinada célula.
     *
     * @param linha índice da linha
     * @param coluna índice da coluna
     * @return valor correspondente à célula
     */
    @Override
    public Object getValueAt(
            int linha,
            int coluna
    ) {
        ClienteResumo cliente = clientes.get(linha);

        return switch (coluna) {

            case 0 -> cliente.getIdCliente();

            case 1 -> cliente.getNome();

            case 2 -> formatarCpf(cliente.getCpf());

            case 3 -> cliente.getNumeroConta();

            case 4 -> formatarTipoConta(
                    cliente.getTipoConta());

            default -> null;
        };
    }

    /**
     * Impede a edição direta das células da tabela.
     *
     * @param linha índice da linha
     * @param coluna índice da coluna
     * @return sempre false
     */
    @Override
    public boolean isCellEditable(
            int linha,
            int coluna
    ) {
        return false;
    }

    // Oculta parte do CPF para apresentação na tabela.
    private String formatarCpf(String cpf) {

        if (cpf == null) {
            return "Não informado";
        }

        String digitos = cpf.replaceAll("\\D", "");

        if (digitos.length() != 11) {
            return "CPF inválido";
        }

        return "***.***.***-"
                + digitos.substring(9);
    }

    // Formata a modalidade da conta para apresentação.
    private String formatarTipoConta(String tipoConta) {

        if (tipoConta == null
                || tipoConta.isBlank()) {

            return "Sem conta";
        }

        try {
            return Model.Conta.TipoConta.valueOf(tipoConta).rotulo();
        } catch (IllegalArgumentException e) {
            return "Não identificado";
        }
    }
}
