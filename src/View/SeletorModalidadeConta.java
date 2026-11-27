package View;

import Model.Conta;
import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Componente compartilhado de seleção de modalidades registradas na aplicação. */
public final class SeletorModalidadeConta extends JPanel {
    /** Opções disponíveis, associadas ao código de cada modalidade. */
    private final Map<Conta.TipoConta, JRadioButton> opcoes = new LinkedHashMap<>();

    /**
     * Cria as opções de seleção sem conhecer classes concretas de conta.
     * @param modalidades modalidades disponíveis para abertura
     * @throws IllegalArgumentException se não houver modalidades
     */
    public SeletorModalidadeConta(List<Conta.TipoConta> modalidades) {
        super(new GridLayout(0, 2, 12, 8));
        if (modalidades.isEmpty()) throw new IllegalArgumentException("Nenhuma modalidade disponível.");
        setOpaque(false);
        ButtonGroup grupo = new ButtonGroup();
        for (Conta.TipoConta tipo : modalidades) {
            JRadioButton radio = new JRadioButton("Conta " + tipo.rotulo().toLowerCase(java.util.Locale.ROOT));
            radio.setFont(TemaVisual.FONTE_PADRAO);
            radio.setForeground(TemaVisual.TEXTO);
            radio.setOpaque(true);
            radio.setBorderPainted(true);
            radio.setCursor(new Cursor(Cursor.HAND_CURSOR));
            grupo.add(radio);
            opcoes.put(tipo, radio);
            add(radio);
            radio.addItemListener(e -> atualizarEstilo(radio));
            atualizarEstilo(radio);
        }
        opcoes.values().iterator().next().setSelected(true);
    }

    private void atualizarEstilo(JRadioButton radio) {
        radio.setBackground(radio.isSelected() ? new Color(239, 246, 255) : TemaVisual.BRANCO);
        radio.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(radio.isSelected() ? TemaVisual.PRIMARIA : TemaVisual.BORDA),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
    }

    /**
     * Obtém a modalidade selecionada no formulário.
     * @return modalidade selecionada
     */
    public Conta.TipoConta selecionada() {
        return opcoes.entrySet().stream().filter(e -> e.getValue().isSelected())
                .map(Map.Entry::getKey).findFirst().orElseThrow();
    }

    /** {@inheritDoc} Desabilita também cada opção durante operações em segundo plano. */
    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (opcoes != null) opcoes.values().forEach(radio -> radio.setEnabled(enabled));
    }
}
