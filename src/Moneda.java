import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.Random;

public class Moneda {

    private int x, y;
    private int ancho, alto;
    private Color color;
    private boolean capturada;

    public Moneda(int panelAncho, int panelAlto) {
        this.ancho     = 20;
        this.alto      = 20;
        this.color     = new Color(255, 215, 0);
        this.capturada = false;

        Random rand = new Random();
        this.x = 30 + rand.nextInt(Math.max(1, panelAncho - ancho - 60));
        this.y = 30 + rand.nextInt(Math.max(1, panelAlto  - alto  - 60));
    }

    public void dibujar(Graphics g) {
        if (!capturada) {
            g.setColor(color);
            g.fillOval(x, y, ancho, alto);
            g.setColor(new Color(200, 160, 0));
            g.drawOval(x, y, ancho, alto);
            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.BOLD, 11));
            g.drawString("$", x + 5, y + 14);
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, ancho, alto);
    }

    public boolean isCapturada()                { return capturada; }
    public void    setCapturada(boolean estado) { this.capturada = estado; }
    
}