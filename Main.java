import javax.swing.SwingUtilities;

/**
 * Ponto de entrada do programa.
 *
 * Compilar: javac *.java
 * Executar: java Main
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new JanelaPrincipal().setVisible(true));
    }
}
