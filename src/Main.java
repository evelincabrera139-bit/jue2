import java.awt.Color;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        // Usar el look & feel del sistema operativo para que el diálogo se vea nativo
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Si falla, Swing usará su look & feel por defecto, sin problema
        }

        // Mostrar el diálogo de configuración en el hilo de eventos de Swing
        SwingUtilities.invokeLater(() -> {
            DialogoConfiguracion dialogo = new DialogoConfiguracion();
            dialogo.setVisible(true); // Bloquea hasta que el usuario confirme o cancele

            if (dialogo.isConfirmado()) {
                Color color = dialogo.getColorElegido();
                int   ancho = dialogo.getAnchoElegido();
                int   alto  = dialogo.getAltoElegido();
                // Abrir la ventana del juego con los valores elegidos
                new VentanaJuego(color, ancho, alto);
            } else {
                // El usuario canceló: cerrar sin abrir el juego
                System.exit(0);
            }
        });
    }
}