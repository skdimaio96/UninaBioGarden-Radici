import it.unina.biogarden.gui.LoginFrame;
import javax.swing.SwingUtilities;

public class MainTest {
    public static void main(String[] args) {
        // Avvia l'interfaccia grafica
        SwingUtilities.invokeLater(() -> {
            new LoginFrame();
        });
    }
}