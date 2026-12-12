/**
 * Modelo: representa um jogo da biblioteca.
 */
public class Jogo {

    private String titulo;
    private String genero;
    private String plataforma;
    private String status;
    private double nota;
    private double horasJogadas;
    private boolean favorito;

    public Jogo(String titulo, String genero, String plataforma, String status,
                double nota, double horasJogadas, boolean favorito) {
        this.titulo = titulo;
        this.genero = genero;
        this.plataforma = plataforma;
        this.status = status;
        this.nota = nota;
        this.horasJogadas = horasJogadas;
        this.favorito = favorito;
    }

    /** Copia todos os dados de outro jogo para este (usado na atualização). */
    public void copiarDe(Jogo outro) {
        this.titulo = outro.titulo;
        this.genero = outro.genero;
        this.plataforma = outro.plataforma;
        this.status = outro.status;
        this.nota = outro.nota;
        this.horasJogadas = outro.horasJogadas;
        this.favorito = outro.favorito;
    }

    /** Dois jogos são considerados o mesmo se tiverem o mesmo título e a mesma plataforma. */
    public boolean mesmoJogoQue(Jogo outro) {
        return this.titulo.equalsIgnoreCase(outro.titulo)
                && this.plataforma.equals(outro.plataforma);
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    public String getPlataforma() { return plataforma; }
    public void setPlataforma(String plataforma) { this.plataforma = plataforma; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getNota() { return nota; }
    public void setNota(double nota) { this.nota = nota; }

    public double getHorasJogadas() { return horasJogadas; }
    public void setHorasJogadas(double horasJogadas) { this.horasJogadas = horasJogadas; }

    public boolean isFavorito() { return favorito; }
    public void setFavorito(boolean favorito) { this.favorito = favorito; }
}
