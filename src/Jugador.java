import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;  // ← AGREGAR este import

public class Jugador {
    private int x;
    private int y;
    private int ancho;
    private int alto;
    private int velocidad;
    private Color colorCuerpo;

    // ── NUEVO: contador de monedas capturadas ────────────────────
    private int monedasCapturadas = 0;

    // Constructor principal con color personalizado
    public Jugador(int x, int y, int ancho, int alto, int velocidad, Color colorCuerpo) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
        this.velocidad = velocidad;
        this.colorCuerpo = colorCuerpo;
    }

    // Constructor de compatibilidad
    public Jugador(int x, int y, int ancho, int alto, int velocidad) {
        this(x, y, ancho, alto, velocidad, Color.CYAN);
    }

    // Mover al jugador (igual que antes)
    public void mover(int dx, int dy) {
        x += dx;
        y += dy;
    }

    // ── NUEVO: hitbox para detectar colisiones ───────────────────
    public Rectangle getBounds() {
        return new Rectangle(x, y, ancho, alto);
    }

    // Dibujar (igual que antes, sin cambios)
    public void dibujar(Graphics g) {
        g.setColor(colorCuerpo);
        g.fillRect(x, y, ancho, alto);
        g.setColor(Color.WHITE);
        g.drawRect(x, y, ancho, alto);
        g.setColor(Color.BLACK);
        int marcaX     = x + ancho / 4;
        int marcaY     = y + (int)(alto * 0.15);
        int marcaAncho = ancho / 4;
        int marcaAlto  = Math.max(4, alto / 8);
        g.fillRect(marcaX, marcaY, marcaAncho, marcaAlto);
    }

    // Getters y setters originales (todos intactos)
    public int getX()                          { return x; }
    public void setX(int x)                   { this.x = x; }
    public int getY()                          { return y; }
    public void setY(int y)                   { this.y = y; }
    public int getAncho()                      { return ancho; }
    public void setAncho(int ancho)           { this.ancho = ancho; }
    public int getAlto()                       { return alto; }
    public void setAlto(int alto)             { this.alto = alto; }
    public int getVelocidad()                  { return velocidad; }
    public void setVelocidad(int velocidad)   { this.velocidad = velocidad; }
    public Color getColorCuerpo()              { return colorCuerpo; }
    public void setColorCuerpo(Color c)       { this.colorCuerpo = c; }

    // ── NUEVO: getter del contador ───────────────────────────────
    public int getMonedasCapturadas()          { return monedasCapturadas; }
    public void resetMonedas()                 { monedasCapturadas = 0; }
}