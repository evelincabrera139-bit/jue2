import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.Rectangle;

import javax.swing.JPanel;
import javax.swing.Timer;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class PanelJuego extends JPanel implements KeyListener, ActionListener {

    public static final int ANCHO = 640;
    public static final int ALTO  = 320;

    private static final int TOTAL_MONEDAS = 6;

    private Jugador jugador;
    private Jugador npc;
    private Moneda[] monedas;

    private Timer timer;
    private boolean arriba, abajo, izquierda, derecha;

    private boolean juegoTerminado = false;
    private long tiempoInicio;

    public PanelJuego(Color colorJugador, int anchoJugador, int altoJugador) {
        setPreferredSize(new Dimension(ANCHO, ALTO));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        jugador = new Jugador(100, (ALTO - altoJugador) / 2,
                anchoJugador, altoJugador, 5, colorJugador);

        npc = new Jugador(ANCHO - 100 - anchoJugador, (ALTO - altoJugador) / 2,
                anchoJugador, altoJugador, 0, new Color(255, 255, 0));

        monedas = new Moneda[TOTAL_MONEDAS];
        for (int i = 0; i < TOTAL_MONEDAS; i++) {
            monedas[i] = new Moneda(ANCHO, ALTO);
        }

        tiempoInicio = System.currentTimeMillis();

        timer = new Timer(16, this);
        timer.start();
    }

    public void actualizar() {
        if (juegoTerminado) return;

        if (arriba)    jugador.mover(0, -jugador.getVelocidad());
        if (abajo)     jugador.mover(0, jugador.getVelocidad());
        if (izquierda) jugador.mover(-jugador.getVelocidad(), 0);
        if (derecha)   jugador.mover(jugador.getVelocidad(), 0);

        if (jugador.getX() < 0) jugador.setX(0);
        if (jugador.getY() < 0) jugador.setY(0);
        if (jugador.getX() + jugador.getAncho() > ANCHO)
            jugador.setX(ANCHO - jugador.getAncho());
        if (jugador.getY() + jugador.getAlto() > ALTO)
            jugador.setY(ALTO - jugador.getAlto());

        Rectangle hitbox = new Rectangle(
                jugador.getX(), jugador.getY(),
                jugador.getAncho(), jugador.getAlto()
        );

        for (Moneda m : monedas) {
            if (!m.isCapturada() && hitbox.intersects(m.getBounds())) {
                m.setCapturada(true);
            }
        }

        int capturadas = contarCapturadas();

        if (capturadas >= TOTAL_MONEDAS) {
            juegoTerminado = true;
            timer.stop();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        dibujarCancha(g2);

        for (Moneda m : monedas) m.dibujar(g);

        jugador.dibujar(g);
        npc.dibujar(g);

        dibujarHUD(g2);

        if (juegoTerminado) dibujarVictoria(g2);
    }

    private void dibujarVictoria(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 200));
        g2.fillRect(0, 0, ANCHO, ALTO);

        int cx = ANCHO / 2;
        int cy = ALTO / 2;
        long segundos = (System.currentTimeMillis() - tiempoInicio) / 1000;

        int capturadas = contarCapturadas();

        g2.setFont(new Font("Arial", Font.BOLD, 52));
        g2.setColor(new Color(255, 215, 0));
        dibujarCentrado(g2, "¡VICTORIA!", cx, cy - 40);

        g2.setFont(new Font("Arial", Font.PLAIN, 20));
        g2.setColor(Color.WHITE);
        dibujarCentrado(g2, "Monedas: " + capturadas + " / " + TOTAL_MONEDAS, cx, cy + 5);

        // Colisiones en pantalla final
        g2.setColor(new Color(255, 100, 100));
        dibujarCentrado(g2, "Colisiones: " + capturadas, cx, cy + 32);

        g2.setColor(Color.WHITE);
        dibujarCentrado(g2, "Tiempo: " + segundos + " segundos", cx, cy + 60);

        g2.setFont(new Font("Arial", Font.ITALIC, 15));
        g2.setColor(new Color(180, 180, 180));
        dibujarCentrado(g2, "Presiona R para reiniciar", cx, cy + 90);
    }

    private void dibujarCentrado(Graphics2D g2, String texto, int cx, int cy) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(texto, cx - fm.stringWidth(texto) / 2, cy);
    }

    private void dibujarCancha(Graphics2D g2) {
        Stroke original = g2.getStroke();

        g2.setColor(new Color(34, 139, 34));
        g2.fillRect(0, 0, ANCHO, ALTO);

        g2.setColor(new Color(28, 120, 28));
        for (int i = 0; i < ANCHO; i += 80)
            g2.fillRect(i, 0, 40, ALTO);

        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(3f));
        g2.drawRect(20, 20, ANCHO - 40, ALTO - 40);

        g2.setStroke(original);
    }

    private void dibujarHUD(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 140));
        g2.fillRoundRect(10, 6, 260, 95, 8, 8);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        g2.drawString("Mover: W A S D o flechas", 18, 22);

        g2.setColor(new Color(255, 220, 80));
        g2.setFont(new Font("Arial", Font.BOLD, 13));
        g2.drawString("Jugador X: " + jugador.getX() + " Y: " + jugador.getY(), 18, 40);

        int capturadas = contarCapturadas();

        g2.setColor(new Color(255, 215, 0));
        g2.drawString("Monedas: " + capturadas + " / " + TOTAL_MONEDAS, 18, 60);

        // contador de colisiones
        g2.setColor(new Color(255, 100, 100));
        g2.drawString("Colisiones: " + capturadas, 18, 78);
    }

    private int contarCapturadas() {
        int c = 0;
        for (Moneda m : monedas)
            if (m.isCapturada()) c++;
        return c;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int cod = e.getKeyCode();

        if (cod == KeyEvent.VK_W || cod == KeyEvent.VK_UP) arriba = true;
        if (cod == KeyEvent.VK_S || cod == KeyEvent.VK_DOWN) abajo = true;
        if (cod == KeyEvent.VK_A || cod == KeyEvent.VK_LEFT) izquierda = true;
        if (cod == KeyEvent.VK_D || cod == KeyEvent.VK_RIGHT) derecha = true;

        if (cod == KeyEvent.VK_R && juegoTerminado) reiniciar();
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int cod = e.getKeyCode();

        if (cod == KeyEvent.VK_W || cod == KeyEvent.VK_UP) arriba = false;
        if (cod == KeyEvent.VK_S || cod == KeyEvent.VK_DOWN) abajo = false;
        if (cod == KeyEvent.VK_A || cod == KeyEvent.VK_LEFT) izquierda = false;
        if (cod == KeyEvent.VK_D || cod == KeyEvent.VK_RIGHT) derecha = false;
    }

    @Override public void keyTyped(KeyEvent e) {}

    private void reiniciar() {
        jugador.setX(100);
        jugador.setY((ALTO - jugador.getAlto()) / 2);

        monedas = new Moneda[TOTAL_MONEDAS];
        for (int i = 0; i < TOTAL_MONEDAS; i++) {
            monedas[i] = new Moneda(ANCHO, ALTO);
        }

        juegoTerminado = false;
        tiempoInicio = System.currentTimeMillis();
        timer.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        actualizar();
        repaint();
    }
}