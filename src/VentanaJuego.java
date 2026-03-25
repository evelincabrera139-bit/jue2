import java.awt.Color;
import javax.swing.JFrame;

public class VentanaJuego extends JFrame {
    public VentanaJuego(Color colorJugador, int anchoJugador, int altoJugador) {
        //Definicion de caracteristicas de la ventana
        setTitle("Proyecto Juego - Base Grafica");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        //Impide redimensionar la ventana manualmente
        setResizable(false);
        //Creación de objeto panel con el color y tamaño elegidos por consola
        PanelJuego panel = new PanelJuego(colorJugador, anchoJugador, altoJugador);
        //Agregamos el panel a la ventana
        add(panel);
        //Ajusta automaticamente el tamaño de la ventana al tamaño del panel
        pack();
        //Centra la ventana en la pantalla
        setLocationRelativeTo(null);
        //Hace visible la ventana
        setVisible(true);
        panel.requestFocus();
    }
}