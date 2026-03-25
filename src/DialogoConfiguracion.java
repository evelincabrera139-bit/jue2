import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * Diálogo modal que permite al usuario configurar visualmente
 * el color (via sliders RGB) y el tamaño del jugador principal
 * antes de que se abra la ventana del juego.
 */
public class DialogoConfiguracion extends JDialog {

    // Resultado que se leerá desde Main después de cerrar el diálogo
    private Color  colorElegido  = new Color(255, 140, 0); // naranja por defecto
    private int    anchoElegido  = 40;
    private int    altoElegido   = 40;
    private boolean confirmado   = false;

    // Componentes de color
    private JSlider sliderR, sliderG, sliderB;
    private JLabel  lblR, lblG, lblB;
    private JPanel  panelPreviewColor;

    // Componentes de tamaño
    private JSlider sliderAncho, sliderAlto;
    private JLabel  lblAncho, lblAlto;
    private JPanel  panelPreviewTamano;

    public DialogoConfiguracion() {
        // Modal sin owner visible aún
        super((Frame) null, "Configuracion del Jugador", true);
        setResizable(false);
        construirUI();
        pack();
        setLocationRelativeTo(null);
    }

    // ── Construcción de la interfaz ───────────────────────────────────
    private void construirUI() {
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(14, 16, 10, 16));

        add(crearPanelTitulo(),   BorderLayout.NORTH);
        add(crearPanelCentral(),  BorderLayout.CENTER);
        add(crearPanelBotones(),  BorderLayout.SOUTH);

        actualizarPreviewColor();
        actualizarPreviewTamano();
    }

    private JLabel crearPanelTitulo() {
        JLabel titulo = new JLabel("*Personaliza tu jugador*", SwingConstants.CENTER);
        titulo.setFont(new Font("ARIAL BLACK", Font.ITALIC, 16));
        titulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        return titulo;
    }

    private JPanel crearPanelCentral() {
        JPanel central = new JPanel(new GridLayout(1, 2, 16, 0));
        central.add(crearSeccionColor());
        central.add(crearSeccionTamano());
        return central;
    }

    // ── Sección COLOR ─────────────────────────────────────────────────
    private JPanel crearSeccionColor() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Color del jugador"));

        // Presets de color
        JPanel presets = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 4));
        presets.add(new JLabel("Presets:"));
        String[][] colores = {
            {"Naranja",    "255,140,0"},
            {"Cian",       "0,255,255"},
            {"Rojo",       "220,30,30"},
            {"Amarillo",   "255,220,0"},
            {"Verde lima", "0,230,80"},
            {"Violeta",    "160,32,240"}
        };
        for (String[] c : colores) {
            String[] rgb = c[1].split(",");
            Color col = new Color(Integer.parseInt(rgb[0]), Integer.parseInt(rgb[1]), Integer.parseInt(rgb[2]));
            JButton btn = new JButton(c[0]);
            btn.setBackground(col);
            btn.setForeground(luminancia(col) > 140 ? Color.BLACK : Color.WHITE);
            btn.setFocusPainted(false);
            btn.setMargin(new Insets(2, 6, 2, 6));
            btn.addActionListener(e -> {
                sliderR.setValue(col.getRed());
                sliderG.setValue(col.getGreen());
                sliderB.setValue(col.getBlue());
                actualizarPreviewColor();
            });
            presets.add(btn);
        }

        // Sliders RGB
        JPanel sliders = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 4, 3, 4);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        sliderR = crearSlider(0, 255, 255, new Color(200, 50, 50));
        sliderG = crearSlider(0, 255, 140, new Color(50, 180, 50));
        sliderB = crearSlider(0, 255,   0, new Color(50, 100, 220));
        lblR = new JLabel("R: 255"); lblR.setPreferredSize(new Dimension(50, 16));
        lblG = new JLabel("G: 140"); lblG.setPreferredSize(new Dimension(50, 16));
        lblB = new JLabel("B:   0"); lblB.setPreferredSize(new Dimension(50, 16));

        agregarFilaSlider(sliders, gbc, 0, new JLabel("R"), sliderR, lblR);
        agregarFilaSlider(sliders, gbc, 1, new JLabel("G"), sliderG, lblG);
        agregarFilaSlider(sliders, gbc, 2, new JLabel("B"), sliderB, lblB);

        ChangeListener cambioColor = e -> actualizarPreviewColor();
        sliderR.addChangeListener(cambioColor);
        sliderG.addChangeListener(cambioColor);
        sliderB.addChangeListener(cambioColor);

        // Preview cuadro de color
        panelPreviewColor = new JPanel();
        panelPreviewColor.setPreferredSize(new Dimension(0, 36));
        panelPreviewColor.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        panel.add(presets,           BorderLayout.NORTH);
        panel.add(sliders,           BorderLayout.CENTER);
        panel.add(panelPreviewColor, BorderLayout.SOUTH);
        return panel;
    }

    // ── Sección TAMAÑO ────────────────────────────────────────────────
    private JPanel crearSeccionTamano() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Tamano del jugador"));

        // Presets de tamaño
        JPanel presets = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 4));
        presets.add(new JLabel("Presets:"));
        int[][] tams = {{20,20},{30,30},{40,40},{55,55}};
        String[] nombres = {"Pequeño","Mediano","Grande","Gigante"};
        for (int i = 0; i < tams.length; i++) {
            final int w = tams[i][0], h = tams[i][1];
            JButton btn = new JButton(nombres[i]);
            btn.setMargin(new Insets(2, 6, 2, 6));
            btn.addActionListener(e -> {
                sliderAncho.setValue(w);
                sliderAlto.setValue(h);
                actualizarPreviewTamano();
            });
            presets.add(btn);
        }

        // Sliders ancho / alto
        JPanel sliders = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 4, 3, 4);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        sliderAncho = crearSlider(10, 120, 40, new Color(80, 130, 200));
        sliderAlto  = crearSlider(10, 120, 40, new Color(80, 130, 200));
        lblAncho = new JLabel("Ancho: 40"); lblAncho.setPreferredSize(new Dimension(72, 16));
        lblAlto  = new JLabel("Alto:  40"); lblAlto .setPreferredSize(new Dimension(72, 16));

        agregarFilaSlider(sliders, gbc, 0, new JLabel("Ancho"), sliderAncho, lblAncho);
        agregarFilaSlider(sliders, gbc, 1, new JLabel("Alto"),  sliderAlto,  lblAlto);

        ChangeListener cambioTam = e -> actualizarPreviewTamano();
        sliderAncho.addChangeListener(cambioTam);
        sliderAlto .addChangeListener(cambioTam);

        // Preview silueta del jugador
       panelPreviewTamano = new JPanel() {
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        // Creamos un degradado de verde oscuro a verde claro (efecto césped/suelo)
        GradientPaint gp = new GradientPaint(0, 0, new Color(20, 100, 20), 
                                            0, getHeight(), new Color(60, 160, 60));
        g2.setPaint(gp);
        g2.fillRect(0, 0, getWidth(), getHeight());
        
        dibujarSilueta(g2);
    }
};
        panelPreviewTamano.setBackground(new Color(34, 139, 34));
        panelPreviewTamano.setPreferredSize(new Dimension(0, 130));
        panelPreviewTamano.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        panel.add(presets,             BorderLayout.NORTH);
        panel.add(sliders,             BorderLayout.CENTER);
        panel.add(panelPreviewTamano,  BorderLayout.SOUTH);
        return panel;
    }

    // ── Botones ───────────────────────────────────────────────────────
    private JPanel crearPanelBotones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnCancelar = new JButton("Cancelar");
        JButton btnIniciar  = new JButton("Iniciar juego");
        btnIniciar.setFont(new Font("Arial", Font.BOLD, 13));

        btnCancelar.addActionListener(e -> {
            confirmado = false;
            dispose();
        });
        btnIniciar.addActionListener(e -> {
            colorElegido = new Color(sliderR.getValue(), sliderG.getValue(), sliderB.getValue());
            anchoElegido = sliderAncho.getValue();
            altoElegido  = sliderAlto.getValue();
            confirmado   = true;
            dispose();
        });

        panel.add(btnCancelar);
        panel.add(btnIniciar);
        return panel;
    }

    // ── Helpers de construcción ───────────────────────────────────────
    private JSlider crearSlider(int min, int max, int val, Color color) {
        JSlider s = new JSlider(min, max, val);
        s.setForeground(color);
        s.setPreferredSize(new Dimension(160, 24));
        return s;
    }

    private void agregarFilaSlider(JPanel p, GridBagConstraints gbc,
                                   int fila, JLabel etiqueta,
                                   JSlider slider, JLabel valorLbl) {
        gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0;
        p.add(etiqueta, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        p.add(slider, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        p.add(valorLbl, gbc);
    }

    // ── Actualización de previews ─────────────────────────────────────
    private void actualizarPreviewColor() {
        int r = sliderR.getValue(), g = sliderG.getValue(), b = sliderB.getValue();
        lblR.setText("R: " + r);
        lblG.setText("G: " + g);
        lblB.setText("B: " + b);
        Color c = new Color(r, g, b);
        panelPreviewColor.setBackground(c);
        panelPreviewColor.setToolTipText("RGB(" + r + ", " + g + ", " + b + ")");
        if (panelPreviewTamano != null) panelPreviewTamano.repaint();
    }

    private void actualizarPreviewTamano() {
        int w = sliderAncho.getValue(), h = sliderAlto.getValue();
        lblAncho.setText("Ancho: " + w);
        lblAlto .setText("Alto:  " + h);
        panelPreviewTamano.repaint();
    }

    /** Dibuja una pequeña silueta del jugador con el color y tamaño actuales */
    private void dibujarSilueta(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int pw = panelPreviewTamano.getWidth();
        int ph = panelPreviewTamano.getHeight();

        int w = sliderAncho.getValue();
        int h = sliderAlto.getValue();

        // Escalar para que quepa siempre en el panel de preview
        int maxDim = Math.max(w, h);
        float escala = Math.min((pw - 20) / (float) maxDim, (ph - 20) / (float) maxDim);
        int dw = Math.round(w * escala);
        int dh = Math.round(h * escala);
        int dx = (pw - dw) / 2;
        int dy = (ph - dh) / 2;

        Color colorActual = new Color(sliderR.getValue(), sliderG.getValue(), sliderB.getValue());

        // Cuerpo
        g2.setColor(colorActual);
        g2.fillRect(dx, dy, dw, dh);
        // Borde blanco
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRect(dx, dy, dw, dh);
        // Marca frontal negra
        g2.setColor(Color.BLACK);
        int mx = dx + dw / 4;
        int my = dy + Math.max(2, (int)(dh * 0.15));
        int mw = dw / 4;
        int mh = Math.max(2, dh / 8);
        g2.fillRect(mx, my, mw, mh);

        // Etiqueta de dimensiones
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.PLAIN, 10));
        String dim = w + " x " + h + " px";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(dim, (pw - fm.stringWidth(dim)) / 2, ph - 4);
    }

    /** Luminancia relativa para decidir si el texto del botón preset es negro o blanco */
    private int luminancia(Color c) {
        return (int)(0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue());
    }

    // ── Getters de resultado ──────────────────────────────────────────
    public Color  getColorElegido()  { return colorElegido;  }
    public int    getAnchoElegido()  { return anchoElegido;  }
    public int    getAltoElegido()   { return altoElegido;   }
    public boolean isConfirmado()    { return confirmado;    }
}
