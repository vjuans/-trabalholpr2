import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Guarda a lista de jogos em memória e cuida da persistência em arquivo.
 */
public class RepositorioJogos {

    private static final File ARQUIVO_PADRAO = new File("jogos.csv");

    private final List<Jogo> jogos = new ArrayList<>();

    /** Visão somente leitura da lista (alterações devem passar pelos métodos abaixo). */
    public List<Jogo> getJogos() {
        return Collections.unmodifiableList(jogos);
    }

    public void adicionar(Jogo jogo) {
        jogos.add(jogo);
    }

    public void remover(Jogo jogo) {
        jogos.remove(jogo);
    }

    /**
     * Verifica se já existe um jogo igual (mesmo título e plataforma).
     * O parâmetro "ignorar" serve para não comparar o jogo com ele mesmo ao atualizar.
     */
    public boolean existeDuplicado(Jogo candidato, Jogo ignorar) {
        for (Jogo jogo : jogos) {
            if (jogo != ignorar && jogo.mesmoJogoQue(candidato)) {
                return true;
            }
        }
        return false;
    }

    /** Carrega o arquivo padrão; se ele não existir, carrega jogos de exemplo. */
    public void carregar() throws IOException {
        if (!ARQUIVO_PADRAO.exists()) {
            carregarExemplos();
            return;
        }
        jogos.addAll(ArquivoCsv.ler(ARQUIVO_PADRAO));
    }

    public void carregarExemplos() {
        jogos.add(new Jogo("The Witcher 3", "RPG", "PC", "Zerado", 10, 150, true));
        jogos.add(new Jogo("Hollow Knight", "Aventura", "Nintendo Switch", "Jogando", 9.5, 32, true));
        jogos.add(new Jogo("Forza Horizon 5", "Corrida", "Xbox", "Zerando", 8.5, 40, false));
        jogos.add(new Jogo("Resident Evil 4", "Terror", "PlayStation", "Quero jogar", 0, 0, false));
    }

    public void salvar() throws IOException {
        ArquivoCsv.gravar(ARQUIVO_PADRAO, jogos);
    }

    public void exportar(File destino) throws IOException {
        ArquivoCsv.gravar(destino, jogos);
    }

    /** Importa jogos de um arquivo, ignorando duplicados. Retorna quantos foram adicionados. */
    public int importar(File origem) throws IOException {
        int adicionados = 0;
        for (Jogo jogo : ArquivoCsv.ler(origem)) {
            if (!existeDuplicado(jogo, null)) {
                jogos.add(jogo);
                adicionados++;
            }
        }
        return adicionados;
    }
}
