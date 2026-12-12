/**
 * Listas de opções usadas nos combos do formulário e dos filtros.
 */
public final class Opcoes {

    public static final String[] GENEROS = {
        "Ação", "Aventura", "RPG", "Estratégia", "Esporte", "Corrida",
        "Terror", "Puzzle", "Simulação", "Luta", "Tiro (FPS)", "Outro"
    };

    public static final String[] PLATAFORMAS = {
        "PC", "PlayStation", "Xbox", "Nintendo Switch", "Mobile", "Outra"
    };

    public static final String[] STATUS = {
        "Quero jogar", "Jogando", "Zerando", "Zerado", "Abandonado"
    };

    private Opcoes() {
        // classe utilitária: não deve ser instanciada
    }
}
