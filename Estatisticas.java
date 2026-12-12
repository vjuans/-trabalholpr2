import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Gera os textos de estatísticas e de ranking da biblioteca.
 */
public final class Estatisticas {

    private Estatisticas() {
    }

    public static String gerarResumo(List<Jogo> jogos) {
        double somaNotas = 0;
        double somaHoras = 0;
        int favoritos = 0;

        Map<String, Integer> porStatus = new LinkedHashMap<>();
        for (String status : Opcoes.STATUS) {
            porStatus.put(status, 0);
        }
        Map<String, Integer> porGenero = new TreeMap<>();
        Map<String, Integer> porPlataforma = new TreeMap<>();

        for (Jogo jogo : jogos) {
            somaNotas += jogo.getNota();
            somaHoras += jogo.getHorasJogadas();
            if (jogo.isFavorito()) {
                favoritos++;
            }
            porStatus.merge(jogo.getStatus(), 1, Integer::sum);
            porGenero.merge(jogo.getGenero(), 1, Integer::sum);
            porPlataforma.merge(jogo.getPlataforma(), 1, Integer::sum);
        }

        StringBuilder texto = new StringBuilder();
        texto.append(String.format("Total de jogos: %d%n", jogos.size()));
        texto.append(String.format("Nota média: %.2f%n", somaNotas / jogos.size()));
        texto.append(String.format("Horas jogadas (total): %.1f h%n", somaHoras));
        texto.append(String.format("Favoritos: %d%n", favoritos));

        texto.append(String.format("%nPor status:%n"));
        porStatus.forEach((nome, qtd) -> texto.append(String.format("  %-16s %d%n", nome, qtd)));

        texto.append(String.format("%nPor gênero:%n"));
        porGenero.forEach((nome, qtd) -> texto.append(String.format("  %-16s %d%n", nome, qtd)));

        texto.append(String.format("%nPor plataforma:%n"));
        porPlataforma.forEach((nome, qtd) -> texto.append(String.format("  %-16s %d%n", nome, qtd)));

        return texto.toString();
    }

    /** Retorna os jogos com as maiores notas (até o limite informado). */
    public static String gerarRanking(List<Jogo> jogos, int limite) {
        List<Jogo> ordenados = new ArrayList<>(jogos);
        ordenados.sort(Comparator.comparingDouble(Jogo::getNota).reversed());

        StringBuilder texto = new StringBuilder();
        int quantidade = Math.min(limite, ordenados.size());
        for (int i = 0; i < quantidade; i++) {
            Jogo jogo = ordenados.get(i);
            texto.append(String.format("%d. %s (%s) - nota %.1f%n",
                i + 1, jogo.getTitulo(), jogo.getPlataforma(), jogo.getNota()));
        }
        return texto.toString();
    }
}
