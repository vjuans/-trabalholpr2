import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Painel com a busca, os filtros e a tabela de jogos.
 */
public class PainelListagem extends JPanel {

    private static final int COL_FAVORITO = 0;
    private static final int COL_STATUS = 4;
    private static final int COL_NOTA = 5;
    private static final int COL_HORAS = 6;

    // Busca e filtros
    private final JTextField campoBusca = new JTextField(12);
    private final JComboBox<String> filtroGenero = new JComboBox<>();
    private final JComboBox<String> filtroPlataforma = new JComboBox<>();
    private final JComboBox<String> filtroStatus = new JComboBox<>();
    private final JSpinner filtroNotaMinima = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 10.0, 0.5));
    private final JCheckBox filtroSoFavoritos = new JCheckBox("Só favoritos");

    // Tabela
    private final DefaultTableModel modeloTabela = new DefaultTableModel(
        new String[]{"★", "Título", "Gênero", "Plataforma", "Status", "Nota", "Horas"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int coluna) {
            // Double permite ordenar as colunas numéricas como números
            return (coluna == COL_NOTA || coluna == COL_HORAS) ? Double.class : String.class;
        }
    };
    private final JTable tabela = new JTable(modeloTabela);
    private final JLabel rotuloResumo = new JLabel(" ");

    private final List<Jogo> jogosVisiveis = new ArrayList<>();   // jogos que passaram nos filtros
    private List<Jogo> jogosOrigem = new ArrayList<>();           // todos os jogos

    // Ações definidas pela janela principal
    private Consumer<Jogo> aoSelecionar;
    private Runnable aoDuploClique;
    private Runnable aoPressionarDelete;

    public PainelListagem() {
        setLayout(new BorderLayout(6, 6));
        setBorder(new TitledBorder("Biblioteca de jogos"));

        preencherFiltros();
        configurarTabela();

        add(criarBarraDeFiltros(), BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(rotuloResumo, BorderLayout.SOUTH);

        configurarEventos();
    }

    // ------------------------------------------------------------------
    //  Montagem da interface
    // ------------------------------------------------------------------

    private void preencherFiltros() {
        filtroGenero.addItem("Todos");
        for (String genero : Opcoes.GENEROS) {
            filtroGenero.addItem(genero);
        }
        filtroPlataforma.addItem("Todas");
        for (String plataforma : Opcoes.PLATAFORMAS) {
            filtroPlataforma.addItem(plataforma);
        }
        filtroStatus.addItem("Todos");
        for (String status : Opcoes.STATUS) {
            filtroStatus.addItem(status);
        }
    }

    private JPanel criarBarraDeFiltros() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        barra.add(new JLabel("Buscar:"));
        barra.add(campoBusca);
        barra.add(new JLabel("Gênero:"));
        barra.add(filtroGenero);
        barra.add(new JLabel("Plataforma:"));
        barra.add(filtroPlataforma);
        barra.add(new JLabel("Status:"));
        barra.add(filtroStatus);
        barra.add(new JLabel("Nota mín.:"));
        barra.add(filtroNotaMinima);
        barra.add(filtroSoFavoritos);

        JButton botaoLimparFiltros = new JButton("Limpar filtros");
        botaoLimparFiltros.addActionListener(e -> limparFiltros());
        barra.add(botaoLimparFiltros);
        return barra;
    }

    private void configurarTabela() {
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(24);
        tabela.setAutoCreateRowSorter(true);   // clique no cabeçalho para ordenar
        tabela.getColumnModel().getColumn(COL_FAVORITO).setMaxWidth(35);
        tabela.getColumnModel().getColumn(COL_NOTA).setMaxWidth(70);
        tabela.getColumnModel().getColumn(COL_HORAS).setMaxWidth(80);

        RenderizadorPorStatus renderizador = new RenderizadorPorStatus();
        tabela.setDefaultRenderer(String.class, renderizador);
        tabela.setDefaultRenderer(Double.class, renderizador);
    }

    private void configurarEventos() {
        // Busca em tempo real
        campoBusca.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { aplicarFiltros(); }
            public void removeUpdate(DocumentEvent e) { aplicarFiltros(); }
            public void changedUpdate(DocumentEvent e) { aplicarFiltros(); }
        });
        filtroGenero.addActionListener(e -> aplicarFiltros());
        filtroPlataforma.addActionListener(e -> aplicarFiltros());
        filtroStatus.addActionListener(e -> aplicarFiltros());
        filtroNotaMinima.addChangeListener(e -> aplicarFiltros());
        filtroSoFavoritos.addActionListener(e -> aplicarFiltros());

        // Selecionar uma linha avisa a janela principal
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            Jogo jogo = getJogoSelecionado();
            if (jogo != null && aoSelecionar != null) {
                aoSelecionar.accept(jogo);
            }
        });

        // Duplo clique
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && getJogoSelecionado() != null && aoDuploClique != null) {
                    aoDuploClique.run();
                }
            }
        });

        // Tecla Delete
        tabela.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke("DELETE"), "excluirJogo");
        tabela.getActionMap().put("excluirJogo", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (aoPressionarDelete != null) {
                    aoPressionarDelete.run();
                }
            }
        });
    }

    // ------------------------------------------------------------------
    //  Renderizador (cores por status)
    // ------------------------------------------------------------------

    private class RenderizadorPorStatus extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean selecionada,
                                                       boolean temFoco, int linha, int coluna) {
            Component componente = super.getTableCellRendererComponent(
                t, valor, selecionada, temFoco, linha, coluna);

            if (valor instanceof Double) {
                setText(String.format("%.1f", (Double) valor));
                setHorizontalAlignment(SwingConstants.RIGHT);
            } else {
                setHorizontalAlignment(coluna == COL_FAVORITO ? SwingConstants.CENTER : SwingConstants.LEFT);
            }

            if (!selecionada) {
                int linhaDoModelo = t.convertRowIndexToModel(linha);
                String status = (String) modeloTabela.getValueAt(linhaDoModelo, COL_STATUS);
                componente.setBackground(corDoStatus(status));
                componente.setForeground(Color.BLACK);
            }
            return componente;
        }
    }

    private Color corDoStatus(String status) {
        switch (status) {
            case "Jogando":    return new Color(255, 249, 196);   // amarelo claro
            case "Zerando":    return new Color(255, 224, 178);   // laranja claro
            case "Zerado":     return new Color(200, 230, 201);   // verde claro
            case "Abandonado": return new Color(255, 205, 210);   // vermelho claro
            default:           return Color.WHITE;                // Quero jogar
        }
    }

    // ------------------------------------------------------------------
    //  API usada pela janela principal
    // ------------------------------------------------------------------

    public void setAoSelecionar(Consumer<Jogo> aoSelecionar) {
        this.aoSelecionar = aoSelecionar;
    }

    public void setAoDuploClique(Runnable aoDuploClique) {
        this.aoDuploClique = aoDuploClique;
    }

    public void setAoPressionarDelete(Runnable aoPressionarDelete) {
        this.aoPressionarDelete = aoPressionarDelete;
    }

    /** Recebe a lista completa de jogos e redesenha a tabela aplicando os filtros atuais. */
    public void atualizar(List<Jogo> todosOsJogos) {
        this.jogosOrigem = todosOsJogos;
        aplicarFiltros();
    }

    public Jogo getJogoSelecionado() {
        int linhaVisual = tabela.getSelectedRow();
        if (linhaVisual < 0) {
            return null;
        }
        int linhaDoModelo = tabela.convertRowIndexToModel(linhaVisual);
        if (linhaDoModelo >= jogosVisiveis.size()) {
            return null;
        }
        return jogosVisiveis.get(linhaDoModelo);
    }

    public void limparSelecao() {
        tabela.clearSelection();
    }

    public void limparFiltros() {
        campoBusca.setText("");
        filtroGenero.setSelectedIndex(0);
        filtroPlataforma.setSelectedIndex(0);
        filtroStatus.setSelectedIndex(0);
        filtroNotaMinima.setValue(0.0);
        filtroSoFavoritos.setSelected(false);
    }

    // ------------------------------------------------------------------
    //  Filtros
    // ------------------------------------------------------------------

    private void aplicarFiltros() {
        String termo = campoBusca.getText().trim().toLowerCase();
        String generoEscolhido = (String) filtroGenero.getSelectedItem();
        String plataformaEscolhida = (String) filtroPlataforma.getSelectedItem();
        String statusEscolhido = (String) filtroStatus.getSelectedItem();
        double notaMinima = ((Number) filtroNotaMinima.getValue()).doubleValue();
        boolean apenasFavoritos = filtroSoFavoritos.isSelected();

        jogosVisiveis.clear();
        modeloTabela.setRowCount(0);
        double somaNotas = 0;
        double somaHoras = 0;

        for (Jogo jogo : jogosOrigem) {
            boolean passa = jogo.getTitulo().toLowerCase().contains(termo)
                && (generoEscolhido == null || generoEscolhido.equals("Todos") || generoEscolhido.equals(jogo.getGenero()))
                && (plataformaEscolhida == null || plataformaEscolhida.equals("Todas") || plataformaEscolhida.equals(jogo.getPlataforma()))
                && (statusEscolhido == null || statusEscolhido.equals("Todos") || statusEscolhido.equals(jogo.getStatus()))
                && jogo.getNota() >= notaMinima
                && (!apenasFavoritos || jogo.isFavorito());

            if (passa) {
                jogosVisiveis.add(jogo);
                somaNotas += jogo.getNota();
                somaHoras += jogo.getHorasJogadas();
                modeloTabela.addRow(new Object[]{
                    jogo.isFavorito() ? "★" : "",
                    jogo.getTitulo(), jogo.getGenero(), jogo.getPlataforma(), jogo.getStatus(),
                    jogo.getNota(), jogo.getHorasJogadas()
                });
            }
        }

        if (jogosVisiveis.isEmpty()) {
            rotuloResumo.setText("Nenhum jogo encontrado.");
        } else {
            rotuloResumo.setText(String.format(
                "%d jogo(s) exibido(s) de %d   |   Nota média: %.2f   |   Horas jogadas: %.1f h",
                jogosVisiveis.size(), jogosOrigem.size(),
                somaNotas / jogosVisiveis.size(), somaHoras));
        }
    }
}
