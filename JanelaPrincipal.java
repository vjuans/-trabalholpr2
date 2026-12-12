import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;

/**
 * Janela principal: monta os painéis, o menu e liga tudo ao repositório.
 */
public class JanelaPrincipal extends JFrame {

    private final RepositorioJogos repositorio = new RepositorioJogos();
    private final PainelListagem painelListagem = new PainelListagem();
    private final PainelFormulario painelFormulario;

    private boolean avisouErroAoSalvar = false;

    public JanelaPrincipal() {
        super("Cadastro de Jogos");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        // O formulário avisa a janela quando um botão é clicado
        painelFormulario = new PainelFormulario(new PainelFormulario.Acoes() {
            public void adicionar() { adicionarJogo(); }
            public void atualizar() { atualizarJogo(); }
            public void excluir()   { excluirJogo(); }
            public void limpar()    { limparTudo(); }
        });

        // A listagem avisa a janela sobre seleção, duplo clique e tecla Delete
        painelListagem.setAoSelecionar(painelFormulario::preencher);
        painelListagem.setAoDuploClique(painelFormulario::focarTitulo);
        painelListagem.setAoPressionarDelete(this::excluirJogo);

        JPanel raiz = new JPanel(new BorderLayout(10, 10));
        raiz.setBorder(new EmptyBorder(10, 10, 10, 10));
        raiz.add(painelFormulario, BorderLayout.NORTH);
        raiz.add(painelListagem, BorderLayout.CENTER);
        setContentPane(raiz);
        setJMenuBar(criarMenu());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                sair();
            }
        });

        carregarJogos();
        painelListagem.atualizar(repositorio.getJogos());

        pack();
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);
    }

    private JMenuBar criarMenu() {
        JMenuBar barra = new JMenuBar();

        JMenu menuArquivo = new JMenu("Arquivo");
        JMenuItem itemImportar = new JMenuItem("Importar CSV...");
        JMenuItem itemExportar = new JMenuItem("Exportar CSV...");
        JMenuItem itemSair = new JMenuItem("Sair");
        itemImportar.addActionListener(e -> importarCsv());
        itemExportar.addActionListener(e -> exportarCsv());
        itemSair.addActionListener(e -> sair());
        menuArquivo.add(itemImportar);
        menuArquivo.add(itemExportar);
        menuArquivo.addSeparator();
        menuArquivo.add(itemSair);

        JMenu menuVer = new JMenu("Ver");
        JMenuItem itemEstatisticas = new JMenuItem("Estatísticas");
        JMenuItem itemRanking = new JMenuItem("Top 5 melhores notas");
        itemEstatisticas.addActionListener(e -> mostrarEstatisticas());
        itemRanking.addActionListener(e -> mostrarRanking());
        menuVer.add(itemEstatisticas);
        menuVer.add(itemRanking);

        barra.add(menuArquivo);
        barra.add(menuVer);
        return barra;
    }

    // ------------------------------------------------------------------
    //  Ações do cadastro
    // ------------------------------------------------------------------

    private void adicionarJogo() {
        Jogo novo = painelFormulario.lerJogo();
        if (novo == null) {
            return;
        }
        if (repositorio.existeDuplicado(novo, null)) {
            avisar("Este jogo já está cadastrado nessa plataforma.");
            return;
        }
        repositorio.adicionar(novo);
        limparTudo();
        atualizarTela();
    }

    private void atualizarJogo() {
        Jogo selecionado = painelListagem.getJogoSelecionado();
        if (selecionado == null) {
            avisar("Selecione um jogo na tabela para atualizar.");
            return;
        }
        Jogo novo = painelFormulario.lerJogo();
        if (novo == null) {
            return;
        }
        if (repositorio.existeDuplicado(novo, selecionado)) {
            avisar("Já existe outro jogo com esse título nessa plataforma.");
            return;
        }
        selecionado.copiarDe(novo);
        atualizarTela();
    }

    private void excluirJogo() {
        Jogo selecionado = painelListagem.getJogoSelecionado();
        if (selecionado == null) {
            avisar("Selecione um jogo na tabela para excluir.");
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(this,
            "Excluir \"" + selecionado.getTitulo() + "\"?",
            "Confirmar exclusão", JOptionPane.YES_NO_OPTION);
        if (resposta == JOptionPane.YES_OPTION) {
            repositorio.remover(selecionado);
            limparTudo();
            atualizarTela();
        }
    }

    private void limparTudo() {
        painelListagem.limparSelecao();
        painelFormulario.limpar();
    }

    /** Redesenha a tabela e salva as alterações no arquivo. */
    private void atualizarTela() {
        painelListagem.atualizar(repositorio.getJogos());
        salvarAutomaticamente();
    }

    // ------------------------------------------------------------------
    //  Menu: estatísticas, ranking e arquivos
    // ------------------------------------------------------------------

    private void mostrarEstatisticas() {
        if (repositorio.getJogos().isEmpty()) {
            avisar("Cadastre alguns jogos para ver as estatísticas.");
            return;
        }
        mostrarTexto("Estatísticas da biblioteca",
            Estatisticas.gerarResumo(repositorio.getJogos()), 340, 420);
    }

    private void mostrarRanking() {
        if (repositorio.getJogos().isEmpty()) {
            avisar("Cadastre alguns jogos para ver o ranking.");
            return;
        }
        mostrarTexto("Top 5 melhores notas",
            Estatisticas.gerarRanking(repositorio.getJogos(), 5), 420, 200);
    }

    private void mostrarTexto(String titulo, String conteudo, int largura, int altura) {
        JTextArea area = new JTextArea(conteudo);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setCaretPosition(0);

        JScrollPane rolagem = new JScrollPane(area);
        rolagem.setPreferredSize(new Dimension(largura, altura));
        JOptionPane.showMessageDialog(this, rolagem, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    private void exportarCsv() {
        JFileChooser seletor = new JFileChooser();
        seletor.setSelectedFile(new File("meus_jogos.csv"));
        if (seletor.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            repositorio.exportar(seletor.getSelectedFile());
            JOptionPane.showMessageDialog(this, "Exportado com sucesso!");
        } catch (IOException e) {
            avisar("Erro ao exportar: " + e.getMessage());
        }
    }

    private void importarCsv() {
        JFileChooser seletor = new JFileChooser();
        if (seletor.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            int adicionados = repositorio.importar(seletor.getSelectedFile());
            atualizarTela();
            JOptionPane.showMessageDialog(this, adicionados + " jogo(s) importado(s).");
        } catch (IOException e) {
            avisar("Erro ao importar: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    //  Persistência e utilidades
    // ------------------------------------------------------------------

    private void carregarJogos() {
        try {
            repositorio.carregar();
        } catch (IOException e) {
            avisar("Não foi possível ler o arquivo jogos.csv: " + e.getMessage());
            repositorio.carregarExemplos();
        }
    }

    private void salvarAutomaticamente() {
        try {
            repositorio.salvar();
        } catch (IOException e) {
            if (!avisouErroAoSalvar) {
                avisouErroAoSalvar = true;
                avisar("Não foi possível salvar automaticamente: " + e.getMessage());
            }
        }
    }

    private void avisar(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    private void sair() {
        salvarAutomaticamente();
        dispose();
        System.exit(0);
    }
}
