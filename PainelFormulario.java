import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;

/**
 * Painel com os campos de cadastro e os botões Adicionar / Atualizar / Excluir / Limpar.
 */
public class PainelFormulario extends JPanel {

    /** A janela principal implementa estas ações; o painel só avisa que o botão foi clicado. */
    public interface Acoes {
        void adicionar();
        void atualizar();
        void excluir();
        void limpar();
    }

    private final JTextField campoTitulo = new JTextField(18);
    private final JComboBox<String> comboGenero = new JComboBox<>(Opcoes.GENEROS);
    private final JComboBox<String> comboPlataforma = new JComboBox<>(Opcoes.PLATAFORMAS);
    private final JComboBox<String> comboStatus = new JComboBox<>(Opcoes.STATUS);
    private final JSpinner spinnerNota = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 10.0, 0.5));
    private final JSpinner spinnerHoras = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 99999.0, 0.5));
    private final JCheckBox checkFavorito = new JCheckBox("Favorito ★");

    public PainelFormulario(Acoes acoes) {
        setLayout(new GridBagLayout());
        setBorder(new TitledBorder("Dados do jogo"));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        // Linha 0: título e favorito
        colocar(g, 0, 0, new JLabel("Título:"));
        g.gridwidth = 3;
        g.weightx = 1;
        colocar(g, 1, 0, campoTitulo);
        g.gridwidth = 1;
        g.weightx = 0;
        colocar(g, 4, 0, checkFavorito);

        // Linha 1: gênero e plataforma
        colocar(g, 0, 1, new JLabel("Gênero:"));
        colocar(g, 1, 1, comboGenero);
        colocar(g, 2, 1, new JLabel("Plataforma:"));
        colocar(g, 3, 1, comboPlataforma);

        // Linha 2: status, nota e horas
        colocar(g, 0, 2, new JLabel("Status:"));
        colocar(g, 1, 2, comboStatus);
        colocar(g, 2, 2, new JLabel("Nota (0 a 10):"));
        colocar(g, 3, 2, spinnerNota);
        colocar(g, 4, 2, criarLinhaHoras());

        // Linha 3: botões
        g.gridwidth = 5;
        colocar(g, 0, 3, criarBotoes(acoes));

        // Enter no título adiciona o jogo
        campoTitulo.addActionListener(e -> acoes.adicionar());
    }

    private JPanel criarLinhaHoras() {
        JPanel linha = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        linha.add(new JLabel("Horas:"));
        linha.add(spinnerHoras);
        return linha;
    }

    private JPanel criarBotoes(Acoes acoes) {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));

        JButton botaoAdicionar = new JButton("Adicionar");
        JButton botaoAtualizar = new JButton("Atualizar selecionado");
        JButton botaoExcluir = new JButton("Excluir");
        JButton botaoLimpar = new JButton("Limpar");

        botaoAdicionar.addActionListener(e -> acoes.adicionar());
        botaoAtualizar.addActionListener(e -> acoes.atualizar());
        botaoExcluir.addActionListener(e -> acoes.excluir());
        botaoLimpar.addActionListener(e -> acoes.limpar());

        painel.add(botaoAdicionar);
        painel.add(botaoAtualizar);
        painel.add(botaoExcluir);
        painel.add(botaoLimpar);
        return painel;
    }

    private void colocar(GridBagConstraints g, int x, int y, Component componente) {
        g.gridx = x;
        g.gridy = y;
        add(componente, g);
    }

    /**
     * Lê os campos e devolve um Jogo, ou null se o título estiver vazio
     * (nesse caso já mostra o aviso ao usuário).
     */
    public Jogo lerJogo() {
        String titulo = campoTitulo.getText().trim().replace(ArquivoCsv.SEPARADOR, ",");
        if (titulo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe o título do jogo.",
                "Atenção", JOptionPane.WARNING_MESSAGE);
            campoTitulo.requestFocus();
            return null;
        }
        return new Jogo(
            titulo,
            (String) comboGenero.getSelectedItem(),
            (String) comboPlataforma.getSelectedItem(),
            (String) comboStatus.getSelectedItem(),
            ((Number) spinnerNota.getValue()).doubleValue(),
            ((Number) spinnerHoras.getValue()).doubleValue(),
            checkFavorito.isSelected());
    }

    public void preencher(Jogo jogo) {
        campoTitulo.setText(jogo.getTitulo());
        comboGenero.setSelectedItem(jogo.getGenero());
        comboPlataforma.setSelectedItem(jogo.getPlataforma());
        comboStatus.setSelectedItem(jogo.getStatus());
        spinnerNota.setValue(jogo.getNota());
        spinnerHoras.setValue(jogo.getHorasJogadas());
        checkFavorito.setSelected(jogo.isFavorito());
    }

    public void limpar() {
        campoTitulo.setText("");
        comboGenero.setSelectedIndex(0);
        comboPlataforma.setSelectedIndex(0);
        comboStatus.setSelectedIndex(0);
        spinnerNota.setValue(0.0);
        spinnerHoras.setValue(0.0);
        checkFavorito.setSelected(false);
        campoTitulo.requestFocus();
    }

    public void focarTitulo() {
        campoTitulo.requestFocus();
        campoTitulo.selectAll();
    }
}
