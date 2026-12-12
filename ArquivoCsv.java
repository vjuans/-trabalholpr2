import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Leitura e gravação de jogos em arquivo CSV (separado por ponto e vírgula).
 */
public final class ArquivoCsv {

    public static final String SEPARADOR = ";";

    private static final String CABECALHO = "titulo;genero;plataforma;status;nota;horas;favorito";

    private ArquivoCsv() {
    }

    public static void gravar(File arquivo, List<Jogo> jogos) throws IOException {
        List<String> linhas = new ArrayList<>();
        linhas.add(CABECALHO);

        for (Jogo jogo : jogos) {
            linhas.add(String.join(SEPARADOR,
                jogo.getTitulo(),
                jogo.getGenero(),
                jogo.getPlataforma(),
                jogo.getStatus(),
                String.valueOf(jogo.getNota()),
                String.valueOf(jogo.getHorasJogadas()),
                String.valueOf(jogo.isFavorito())));
        }
        Files.write(arquivo.toPath(), linhas, StandardCharsets.UTF_8);
    }

    public static List<Jogo> ler(File arquivo) throws IOException {
        List<Jogo> jogos = new ArrayList<>();
        List<String> linhas = Files.readAllLines(arquivo.toPath(), StandardCharsets.UTF_8);

        for (int i = 1; i < linhas.size(); i++) {            // i = 1 pula o cabeçalho
            String[] campos = linhas.get(i).split(SEPARADOR, -1);
            if (campos.length < 7) {
                continue;
            }
            try {
                jogos.add(new Jogo(
                    campos[0], campos[1], campos[2], campos[3],
                    Double.parseDouble(campos[4]),
                    Double.parseDouble(campos[5]),
                    Boolean.parseBoolean(campos[6])));
            } catch (NumberFormatException e) {
                // linha com número inválido: ignora
            }
        }
        return jogos;
    }
}
