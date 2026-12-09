package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;
import javax.swing.text.PlainDocument;

/**
 * Tema visual de la aplicacion, tomado de la pantalla de login: barra lateral
 * gris oscuro con texto blanco, contenido sobre fondo blanco, controles gris
 * y fuente Segoe UI. Ademas concentra los componentes de usabilidad:
 * marcas de error, textos guia, filtros de entrada, estados vacios y colores
 * de prioridad. Se aplica con Estilo.aplicarVentana(...) al final del
 * constructor de cada ventana.
 */
public final class Estilo {
    public static final Color LATERAL = new Color(51, 51, 51);
    public static final Color CONTROL = new Color(102, 102, 102);
    public static final Color MENU = new Color(72, 72, 72);
    public static final Color MENU_HOVER = new Color(98, 98, 98);
    public static final Color BARRA = new Color(30, 30, 30);
    public static final Color HOVER = new Color(135, 135, 135);
    public static final Color BORDE = new Color(160, 160, 160);
    public static final Color ACENTO = new Color(247, 127, 40); // naranja ULima
    public static final Color TEXTO = new Color(34, 34, 34);
    public static final Color TEXTO_SUAVE = new Color(120, 120, 120);
    public static final Color BLOQUEADO = new Color(236, 236, 236);
    public static final Color REJILLA = new Color(225, 225, 225);
    public static final Color CEBRA = new Color(247, 247, 249);
    public static final Color COLOR_ERROR = new Color(192, 40, 40);
    public static final Color COLOR_EXITO = new Color(30, 125, 65);
    public static final String FUENTE = "Segoe UI";

    private Estilo() {
    }

    // ------------------------------------------------------------ ventanas

    public static void aplicarVentana(JFrame f) {
        aplicar(f.getContentPane(), false);
        JMenuBar barra = f.getJMenuBar();
        if (barra != null) {
            estilizarMenus(barra);
        }
        f.setIconImages(imagenesLogo());
    }

    /**
     * Imagen de alta resolucion que se dibuja al tamano pedido en el momento de pintar,
     * asi aprovecha la resolucion real de la pantalla (no se pixela con escala 125%/150%).
     * cubrir=true recorta para llenar el area; false la ajusta completa dentro del area.
     */
    public static final class ImagenHD implements javax.swing.Icon {
        private final BufferedImage img;
        private final int ancho, alto;
        private final boolean cubrir;

        public ImagenHD(String recurso, int ancho, int alto, boolean cubrir) {
            BufferedImage leida;
            try {
                leida = javax.imageio.ImageIO.read(Estilo.class.getResource(recurso));
            } catch (Exception e) {
                leida = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
            }
            // reduccion por mitades hasta ~2x el tamano final: evita bordes dentados
            while (leida.getWidth() / 2 >= ancho * 2 && leida.getHeight() / 2 >= alto * 2) {
                BufferedImage mitad = new BufferedImage(leida.getWidth() / 2, leida.getHeight() / 2, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = mitad.createGraphics();
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.drawImage(leida, 0, 0, mitad.getWidth(), mitad.getHeight(), null);
                g.dispose();
                leida = mitad;
            }
            this.img = leida;
            this.ancho = ancho;
            this.alto = alto;
            this.cubrir = cubrir;
        }

        public int getIconWidth() {
            return ancho;
        }

        public int getIconHeight() {
            return alto;
        }

        public void paintIcon(Component c, Graphics g0, int x, int y) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            double iw = img.getWidth(), ih = img.getHeight();
            if (cubrir) {
                double f = Math.max(ancho / iw, alto / ih);
                double sw = ancho / f, sh = alto / f, sx = (iw - sw) / 2, sy = (ih - sh) / 2;
                g.drawImage(img, x, y, x + ancho, y + alto, (int) sx, (int) sy, (int) (sx + sw), (int) (sy + sh), null);
            } else {
                double f = Math.min(ancho / iw, alto / ih);
                int dw = (int) Math.round(iw * f), dh = (int) Math.round(ih * f);
                g.drawImage(img, x + (ancho - dw) / 2, y + (alto - dh) / 2, dw, dh, null);
            }
            g.dispose();
        }
    }

    /** Estrella del logo de la ULima. */
    public static javax.swing.Icon logo(int tam) {
        return new ImagenHD("/icon/ulima_estrella.png", tam, tam, false);
    }

    public static java.util.List<java.awt.Image> imagenesLogo() {
        java.util.List<java.awt.Image> lista = new java.util.ArrayList<>();
        for (int n : new int[]{16, 20, 24, 32, 48, 64, 128}) {
            BufferedImage img = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            new ImagenHD("/icon/ulima_estrella.png", n, n, false).paintIcon(null, g, 0, 0);
            g.dispose();
            lista.add(img);
        }
        return lista;
    }

    public static void aplicar(Component c) {
        aplicar(c, false);
    }

    private static void estilizarMenus(JMenuBar barra) {
        barra.setBackground(LATERAL);
        barra.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, CONTROL));
        for (int i = 0; i < barra.getMenuCount(); i++) {
            JMenu m = barra.getMenu(i);
            m.setForeground(Color.WHITE);
            m.setFont(fuente(m.getFont(), 14));
            m.getPopupMenu().setBackground(LATERAL);
            for (int j = 0; j < m.getItemCount(); j++) {
                JMenuItem it = m.getItem(j);
                if (it != null) {
                    it.setBackground(LATERAL);
                    it.setForeground(Color.WHITE);
                    it.setFont(fuente(it.getFont(), 14));
                }
            }
        }
    }

    /** lateral = true dentro de una barra lateral oscura; false sobre el contenido blanco. */
    private static void aplicar(Component c, boolean lateral) {
        Color texto = lateral ? Color.WHITE : TEXTO;
        if (c instanceof JTableHeader h) {
            estilizarCabecera(h);
            return;
        }
        if (c instanceof JTable t) {
            estilizarTabla(t);
        } else if (c instanceof JScrollPane sp) {
            sp.setBackground(Color.WHITE);
            sp.setBorder(BorderFactory.createLineBorder(REJILLA));
            if (sp.getViewport().getView() instanceof JTable t) {
                JViewport vp = new JViewport() {
                    @Override
                    protected void paintChildren(Graphics g) {
                        super.paintChildren(g);
                        if (t.getRowCount() == 0) {
                            pintarVacio((Graphics2D) g, t, getWidth(), getHeight());
                        }
                    }
                };
                vp.setBackground(Color.WHITE);
                vp.setView(t);
                sp.setViewport(vp);
            } else {
                sp.getViewport().setBackground(Color.WHITE);
            }
        } else if (c instanceof JTextComponent tc) {
            tc.setBackground(tc.isEditable() ? Color.WHITE : BLOQUEADO);
            tc.setForeground(TEXTO);
            tc.setCaretColor(TEXTO);
            tc.setFont(fuente(tc.getFont(), 14));
            if (tc instanceof JTextField tf) {
                tf.setBorder(bordeCampo(BORDE));
                if (tf.getClientProperty("estiloFoco") == null) {
                    tf.putClientProperty("estiloFoco", Boolean.TRUE);
                    tf.addFocusListener(new java.awt.event.FocusAdapter() {
                        @Override
                        public void focusGained(java.awt.event.FocusEvent e) {
                            if (tf.getClientProperty("error") == null) {
                                tf.setBorder(bordeCampo(ACENTO));
                            }
                        }

                        @Override
                        public void focusLost(java.awt.event.FocusEvent e) {
                            if (tf.getClientProperty("error") == null) {
                                tf.setBorder(bordeCampo(BORDE));
                            }
                        }
                    });
                }
            }
        } else if (c instanceof javax.swing.AbstractButton b && !(c instanceof javax.swing.JMenuItem)
                && !(c instanceof javax.swing.JCheckBox)) {
            estilizarBoton(b);
        } else if (c instanceof JComboBox<?> cb) {
            estilizarCombo(cb);
        } else if (c instanceof JLabel l) {
            estilizarEtiqueta(l, lateral, texto);
        } else if (c instanceof JPanel p) {
            boolean oscuro = Color.BLACK.equals(p.getBackground()) || LATERAL.equals(p.getBackground());
            lateral = oscuro;
            p.setOpaque(true);
            p.setBackground(oscuro ? LATERAL : Color.WHITE);
            if (p.isPreferredSizeSet()) { // mas espacio para el contenido y para los botones del menu lateral
                java.awt.Dimension d = p.getPreferredSize();
                p.setPreferredSize(new java.awt.Dimension(d.width + 90, d.height + 60));
            }
            if (p.getBorder() instanceof TitledBorder tb) {
                tb.setTitleColor(oscuro ? Color.WHITE : TEXTO);
                tb.setTitleFont(fuente(tb.getTitleFont() == null ? p.getFont() : tb.getTitleFont(), 14));
            }
        }
        if (c instanceof Container cont) {
            for (Component hijo : cont.getComponents()) {
                aplicar(hijo, lateral);
            }
        }
    }

    /** Ancho unico de la barra lateral en todas las pantallas. */
    public static final int ANCHO_LATERAL = 260;

    /** Recorta y escala una imagen para cubrir exactamente ancho x alto (sin deformarla). */
    public static ImageIcon cubrir(javax.swing.Icon ic, int ancho, int alto) {
        BufferedImage origen = new BufferedImage(ic.getIconWidth(), ic.getIconHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = origen.createGraphics();
        ic.paintIcon(null, g, 0, 0);
        g.dispose();
        double f = Math.max((double) ancho / origen.getWidth(), (double) alto / origen.getHeight());
        int w = (int) Math.ceil(origen.getWidth() * f), h = (int) Math.ceil(origen.getHeight() * f);
        BufferedImage esc = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        g = esc.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(origen, (ancho - w) / 2, (alto - h) / 2, w, h, null);
        g.dispose();
        return new ImageIcon(esc);
    }

    public static void fijarLateral(JPanel lateral) {
        if (lateral.getLayout() instanceof javax.swing.GroupLayout) {
            reordenarLateral(lateral);
        }
        lateral.setPreferredSize(new java.awt.Dimension(ANCHO_LATERAL, lateral.getPreferredSize().height));
    }

    /**
     * Misma disposicion en todas las barras laterales: logo arriba, opciones bajo "MENU"
     * y "Volver" abajo, separado (igual que "Log Out" en la pantalla principal).
     */
    private static void reordenarLateral(JPanel lateral) {
        JLabel logo = null, volver = null;
        java.util.List<JLabel> opciones = new java.util.ArrayList<>();
        for (Component c : lateral.getComponents()) {
            if (c instanceof JLabel l) {
                if (esClicable(l)) {
                    if (l.getText() != null && l.getText().toLowerCase().contains("volver")) {
                        volver = l;
                    } else {
                        opciones.add(l);
                    }
                } else if (l.getIcon() != null && logo == null) {
                    logo = l;
                }
            }
        }
        lateral.removeAll();
        lateral.setLayout(new javax.swing.BoxLayout(lateral, javax.swing.BoxLayout.Y_AXIS));
        lateral.add(javax.swing.Box.createVerticalStrut(34));
        if (logo != null) {
            logo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            logo.setAlignmentX(0.5f);
            lateral.add(logo);
        }
        lateral.add(javax.swing.Box.createVerticalStrut(40));
        if (!opciones.isEmpty()) {
            lateral.add(textoLateral("MENÚ", Font.BOLD, 11));
            lateral.add(javax.swing.Box.createVerticalStrut(6));
            for (JLabel op : opciones) {
                lateral.add(botonLateral(op));
                lateral.add(javax.swing.Box.createVerticalStrut(6));
            }
        }
        lateral.add(javax.swing.Box.createVerticalGlue());
        if (volver != null) {
            javax.swing.JSeparator sep = new javax.swing.JSeparator();
            sep.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 1));
            sep.setForeground(new Color(75, 75, 75));
            sep.setBackground(new Color(75, 75, 75));
            lateral.add(sep);
            lateral.add(javax.swing.Box.createVerticalStrut(12));
            lateral.add(botonLateral(volver));
            lateral.add(javax.swing.Box.createVerticalStrut(18));
        }
    }

    private static JLabel botonLateral(JLabel boton) {
        boton.setAlignmentX(0.5f);
        boton.setPreferredSize(new java.awt.Dimension(ANCHO_LATERAL, 46));
        boton.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 46));
        return boton;
    }

    private static JLabel textoLateral(String texto, int estilo, int tam) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font(FUENTE, estilo, tam));
        l.setForeground(new Color(150, 150, 150));
        l.setAlignmentX(0.5f);
        l.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 20));
        l.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 16));
        return l;
    }

    /** Icono dibujado con vectores: se ve nitido con cualquier escala de pantalla. */
    public static final class IconoVec implements javax.swing.Icon {
        private final String tipo;
        private final int tam;
        private final Color color;

        public IconoVec(String tipo, int tam, Color color) {
            this.tipo = tipo;
            this.tam = tam;
            this.color = color;
        }

        public int getIconWidth() {
            return tam;
        }

        public int getIconHeight() {
            return tam;
        }

        public void paintIcon(Component c, Graphics g0, int x, int y) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g.translate(x, y);
            g.scale(tam / 24.0, tam / 24.0);
            g.setColor(color);
            g.setStroke(new java.awt.BasicStroke(1.9f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
            java.awt.geom.Path2D.Double p = new java.awt.geom.Path2D.Double();
            switch (tipo) {
                case "doc" -> {
                    g.drawRoundRect(5, 3, 14, 18, 3, 3);
                    g.drawLine(8, 9, 16, 9);
                    g.drawLine(8, 13, 16, 13);
                    g.drawLine(8, 17, 13, 17);
                }
                case "nuevo" -> {
                    g.drawRoundRect(5, 3, 14, 18, 3, 3);
                    g.drawLine(12, 8, 12, 16);
                    g.drawLine(8, 12, 16, 12);
                }
                case "check" -> {
                    g.drawOval(3, 3, 18, 18);
                    g.drawPolyline(new int[]{8, 11, 17}, new int[]{12, 15, 9}, 3);
                }
                case "volver" -> {
                    g.drawLine(5, 12, 19, 12);
                    g.drawPolyline(new int[]{11, 5, 11}, new int[]{6, 12, 18}, 3);
                }
                case "salir" -> {
                    g.drawPolyline(new int[]{10, 4, 4, 10}, new int[]{4, 4, 20, 20}, 4);
                    g.drawLine(9, 12, 20, 12);
                    g.drawPolyline(new int[]{16, 20, 16}, new int[]{8, 12, 16}, 3);
                }
                case "lista" -> {
                    for (int yy : new int[]{6, 12, 18}) {
                        g.fillOval(3, yy - 1, 3, 3);
                        g.drawLine(9, yy, 21, yy);
                    }
                }
                case "prioridad" -> {
                    p.moveTo(12, 2.5);
                    p.lineTo(21.5, 12);
                    p.lineTo(12, 21.5);
                    p.lineTo(2.5, 12);
                    p.closePath();
                    g.draw(p);
                    g.drawLine(12, 7, 12, 13);
                    g.fillOval(11, 15, 2, 2);
                }
                case "usuario" -> {
                    g.drawOval(8, 3, 8, 8);
                    p.moveTo(4.5, 21);
                    p.curveTo(4.5, 12, 19.5, 12, 19.5, 21);
                    g.draw(p);
                }
                case "dni" -> {
                    g.drawRoundRect(2, 5, 20, 14, 3, 3);
                    g.drawOval(5, 8, 5, 5);
                    g.drawLine(5, 16, 10, 16);
                    g.drawLine(13, 10, 19, 10);
                    g.drawLine(13, 14, 19, 14);
                }
                case "telefono" -> {
                    g.drawRoundRect(7, 2, 10, 20, 3, 3);
                    g.drawLine(10, 18, 14, 18);
                }
                case "email" -> {
                    g.drawRoundRect(2, 5, 20, 14, 3, 3);
                    g.drawPolyline(new int[]{3, 12, 21}, new int[]{7, 13, 7}, 3);
                }
                case "asunto" -> {
                    g.drawLine(6, 5, 18, 5);
                    g.drawLine(12, 5, 12, 19);
                    g.drawLine(9, 19, 15, 19);
                }
                case "clip" -> {
                    p.moveTo(16, 7);
                    p.lineTo(16, 16);
                    p.curveTo(16, 20.5, 8, 20.5, 8, 16);
                    p.lineTo(8, 6);
                    p.curveTo(8, 2.5, 13, 2.5, 13, 6);
                    p.lineTo(13, 15);
                    p.curveTo(13, 17, 11, 17, 11, 15);
                    p.lineTo(11, 8);
                    g.draw(p);
                }
                default -> {
                }
            }
            g.dispose();
        }
    }

    public static javax.swing.Icon icono(String tipo, int tam, Color color) {
        return new IconoVec(tipo, tam, color);
    }

    private static javax.swing.Icon iconoVectorial(String texto) {
        String t = texto == null ? "" : texto.toLowerCase();
        String tipo = t.contains("registrar") ? "nuevo" : t.contains("terminad") ? "check" : t.contains("volver") ? "volver"
                : t.contains("log out") || t.contains("cerrar") ? "salir" : t.contains("ver exp") || t.contains("en curso") ? "lista" : null;
        return tipo == null ? null : new IconoVec(tipo, 22, Color.WHITE);
    }

    /** Una etiqueta es clicable si tiene un MouseListener propio (el del tooltip no cuenta). */
    private static boolean esClicable(JLabel l) {
        for (java.awt.event.MouseListener m : l.getMouseListeners()) {
            if (!m.getClass().getName().contains("ToolTipManager")) {
                return true;
            }
        }
        return false;
    }

    private static Border bordeCampo(Color color) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color), BorderFactory.createEmptyBorder(3, 6, 3, 6));
    }

    private static void estilizarEtiqueta(JLabel l, boolean lateral, Color texto) {
        if (l.getIcon() instanceof ImageIcon ic && ic.getDescription() != null
                && ic.getDescription().contains("Universidad_de_Lima_logo")) {
            l.setIcon(lateral // en la barra oscura: logo completo con el nombre en blanco
                    ? new ImagenHD("/icon/ulima_logo_blanco.png", 160, 140, false)
                    : logo(Math.min(ic.getIconWidth(), ic.getIconHeight()) - 6));
        }
        l.setForeground(texto);
        int tam = l.getFont().getSize();
        Font f = fuente(l.getFont(), tam);
        String t = l.getText();
        boolean titulo = !lateral && t != null && !esClicable(l)
                && (tam >= 22 || (t.length() > 6 && t.equals(t.toUpperCase()) && t.chars().anyMatch(Character::isLetter)));
        if (titulo) { // "EXPEDIENTES EN CURSO" -> "Expedientes en curso", mas grande y en negrita
            if (t.equals(t.toUpperCase())) {
                l.setText(t.charAt(0) + t.substring(1).toLowerCase());
            }
            f = fuente(f, Math.max(tam, 22)).deriveFont(Font.BOLD);
            l.setForeground(LATERAL);
        }
        l.setFont(f);
        if (lateral && l.getIcon() instanceof ImageIcon ic) {
            javax.swing.Icon limpio = esClicable(l) ? iconoVectorial(l.getText()) : null;
            l.setIcon(limpio != null ? limpio : claroSiEsOscuro(ic));
        }
        if (lateral && esClicable(l)) { // etiqueta clicable: boton del menu lateral
            estilizarBotonMenu(l);
        }
    }

    // ------------------------------------------------------------ botones

    private static final Color BORDE_SUAVE = new Color(205, 205, 205);
    private static final Color ACENTO_OSCURO = new Color(222, 104, 22);

    /** Botones planos: blancos con borde suave (secundarios) o naranjas (accion principal). */
    private static void estilizarBoton(javax.swing.AbstractButton b) {
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setFont(fuente(b.getFont(), 14).deriveFont(Font.BOLD));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        pintarBoton(b, false);
        if (b.getClientProperty("estiloBoton") == null) {
            b.putClientProperty("estiloBoton", Boolean.TRUE);
            b.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    pintarBoton(b, true);
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    pintarBoton(b, false);
                }
            });
        }
    }

    private static void pintarBoton(javax.swing.AbstractButton b, boolean encima) {
        if (b.getClientProperty("error") != null) {
            return; // el borde rojo de error tiene prioridad
        }
        boolean primario = Boolean.TRUE.equals(b.getClientProperty("primario"));
        Color fondo = primario ? (encima ? ACENTO_OSCURO : ACENTO) : (encima ? new Color(246, 246, 246) : Color.WHITE);
        Color borde = primario ? fondo : (encima ? ACENTO : BORDE_SUAVE);
        b.setBackground(fondo);
        b.setForeground(primario ? Color.WHITE : TEXTO);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(borde),
                BorderFactory.createEmptyBorder(7, 16, 7, 16)));
    }

    /** Marca la accion principal de una pantalla (boton naranja). */
    public static void primario(javax.swing.AbstractButton b) {
        b.putClientProperty("primario", Boolean.TRUE);
        estilizarBoton(b);
    }

    // ------------------------------------------------------------ menu lateral

    /** Etiquetas clicables (menu lateral) con el mismo aspecto de los botones del login. */
    private static void estilizarBotonMenu(JLabel l) {
        Color margen = l.getParent() != null ? l.getParent().getBackground() : LATERAL;
        l.setOpaque(true);
        l.setBackground(MENU);
        l.setFont(fuente(l.getFont(), 15).deriveFont(Font.PLAIN));
        l.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        l.setIconTextGap(14);
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        l.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 16, 3, 16, margen), // espacio a los lados, del color del panel
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 3, 0, 0, MENU), // se pinta de naranja al estar activo
                        BorderFactory.createEmptyBorder(8, 14, 8, 10))));
    }

    /** Resalta o restaura un boton del menu (se llama desde los eventos de raton). */
    public static void hover(JLabel l, boolean encima) {
        l.setOpaque(true);
        boolean activo = Boolean.TRUE.equals(l.getClientProperty("activo"));
        l.setBackground(activo ? ACENTO : (encima ? MENU_HOVER : MENU));
        l.setForeground(Color.WHITE);
    }

    /** Marca el boton de la seccion actual (naranja) para que el usuario sepa donde esta. */
    public static void activo(JLabel l, boolean activo) {
        l.putClientProperty("activo", activo);
        hover(l, false);
    }

    // ------------------------------------------------------------ combos

    @SuppressWarnings("unchecked")
    private static void estilizarCombo(JComboBox<?> original) {
        JComboBox<Object> cb = (JComboBox<Object>) original;
        cb.setBackground(Color.WHITE);
        cb.setForeground(TEXTO);
        cb.setFont(fuente(cb.getFont(), 14));
        cb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cb.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton flecha = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g0) {
                        Graphics2D g = (Graphics2D) g0.create();
                        g.setColor(Color.WHITE);
                        g.fillRect(0, 0, getWidth(), getHeight());
                        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g.setColor(TEXTO_SUAVE);
                        g.setStroke(new java.awt.BasicStroke(1.8f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                        int cx = getWidth() / 2, cy = getHeight() / 2;
                        g.drawPolyline(new int[]{cx - 5, cx, cx + 5}, new int[]{cy - 2, cy + 3, cy - 2}, 3);
                        g.dispose();
                    }
                };
                flecha.setBorder(BorderFactory.createEmptyBorder());
                flecha.setFocusable(false);
                flecha.setPreferredSize(new java.awt.Dimension(30, 30));
                return flecha;
            }
        });
        cb.setBorder(BorderFactory.createLineBorder(BORDE_SUAVE));
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean seleccionado, boolean foco) {
                super.getListCellRendererComponent(list, value, index, seleccionado, foco);
                boolean resaltar = seleccionado && index >= 0; // el valor mostrado en el combo no se resalta
                setBackground(resaltar ? ACENTO : Color.WHITE);
                setForeground(resaltar ? Color.WHITE : TEXTO);
                setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
                return this;
            }
        });
    }

    // ------------------------------------------------------------ tablas

    public static String nombrePrioridad(int p) {
        return switch (p) {
            case 1 -> "1 - Urgente";
            case 2 -> "2 - Alta";
            case 3 -> "3 - Media";
            case 4 -> "4 - Baja";
            case 5 -> "5 - Minima";
            default -> String.valueOf(p);
        };
    }

    public static Color colorPrioridad(int p) {
        return switch (p) {
            case 1 -> new Color(192, 40, 40);
            case 2 -> new Color(224, 100, 20);
            case 3 -> new Color(176, 130, 0);
            case 4 -> new Color(40, 125, 70);
            default -> new Color(110, 110, 110);
        };
    }

    private static void estilizarTabla(JTable t) {
        t.setBackground(Color.WHITE);
        t.setForeground(TEXTO);
        t.setGridColor(REJILLA);
        t.setShowVerticalLines(false);
        t.setSelectionBackground(SELECCION);
        t.setSelectionForeground(TEXTO);
        t.setFont(fuente(t.getFont(), 14));
        t.setRowHeight(30);
        t.setIntercellSpacing(new java.awt.Dimension(0, 1));
        for (int i = 0; i < t.getColumnCount(); i++) {
            String nombre = String.valueOf(t.getColumnName(i));
            int ancho = nombre.startsWith("Fecha") ? 140 : nombre.equals("Prioridad") ? 120
                    : nombre.equals("Expediente ID") ? 110 : nombre.startsWith("Depend") ? 200 : 0;
            if (ancho > 0) {
                t.getColumnModel().getColumn(i).setPreferredWidth(ancho);
            }
        }
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean sel,
                    boolean foco, int fila, int col) {
                super.getTableCellRendererComponent(tabla, valor, sel, false, fila, col);
                String columna = tabla.getColumnName(col);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(LEFT);
                Font base = fuente(tabla.getFont(), 14);
                setFont(base);
                setBackground(sel ? SELECCION : (fila % 2 == 0 ? Color.WHITE : CEBRA));
                setForeground(TEXTO);
                if (sel && col == 0) { // barra naranja a la izquierda de la fila seleccionada
                    setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, ACENTO),
                            BorderFactory.createEmptyBorder(0, 7, 0, 10)));
                }
                if (valor instanceof Integer p && "Prioridad".equals(columna)) {
                    setText(nombrePrioridad(p));
                    setFont(base.deriveFont(Font.BOLD));
                    setForeground(colorPrioridad(p));
                } else if ("Sin dependencia".equals(valor)) {
                    setFont(base.deriveFont(Font.ITALIC));
                    setForeground(COLOR_ERROR);
                }
                return this;
            }
        });
    }

    private static final Color SELECCION = new Color(255, 237, 222); // naranja muy claro

    /** Cabecera clara: texto gris en mayusculas pequenas y linea inferior, como en las tarjetas. */
    private static void estilizarCabecera(JTableHeader h) {
        h.setReorderingAllowed(false);
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean sel,
                    boolean foco, int fila, int col) {
                super.getTableCellRendererComponent(tabla, valor, false, false, fila, col);
                setText(valor == null ? "" : valor.toString());
                setFont(new Font(FUENTE, Font.BOLD, 13));
                setForeground(TEXTO_SUAVE);
                setBackground(new Color(250, 250, 250));
                setHorizontalAlignment(LEFT);
                setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, REJILLA),
                        BorderFactory.createEmptyBorder(8, 10, 6, 10)));
                return this;
            }
        });
    }

    private static void pintarVacio(Graphics2D g, JTable t, int ancho, int alto) {
        Object msg = t.getClientProperty("mensajeVacio");
        String texto = msg == null ? "No hay registros para mostrar." : msg.toString();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(fuente(null, 15).deriveFont(Font.ITALIC));
        g.setColor(TEXTO_SUAVE);
        int w = g.getFontMetrics().stringWidth(texto);
        int y = Math.max(t.getTableHeader() != null ? 20 : 0, 0) + 70;
        g.drawString(texto, Math.max(10, (ancho - w) / 2), Math.min(alto - 10, y));
    }

    // ------------------------------------------------------------ formularios

    /** Texto guia gris dentro de un campo vacio (reconocer en vez de recordar). */
    public static void placeholder(JTextField campo, String texto) {
        JLabel hint = new JLabel(texto);
        hint.setFont(fuente(campo.getFont(), 13).deriveFont(Font.ITALIC));
        hint.setForeground(new Color(150, 150, 150));
        hint.setBorder(BorderFactory.createEmptyBorder(0, 7, 0, 0));
        campo.setLayout(new BorderLayout());
        campo.add(hint, BorderLayout.WEST);
        Runnable actualizar = () -> hint.setVisible(campo.getText().isEmpty());
        campo.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { actualizar.run(); }
            public void removeUpdate(DocumentEvent e) { actualizar.run(); }
            public void changedUpdate(DocumentEvent e) { actualizar.run(); }
        });
        actualizar.run();
    }

    /** Solo permite digitos y un maximo de caracteres (prevencion de errores). */
    public static void soloDigitos(JTextField campo, int maximo) {
        ((PlainDocument) campo.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int off, String s, AttributeSet a) throws BadLocationException {
                replace(fb, off, 0, s, a);
            }

            @Override
            public void replace(FilterBypass fb, int off, int len, String s, AttributeSet a) throws BadLocationException {
                if (s == null) {
                    super.replace(fb, off, len, s, a);
                    return;
                }
                String limpio = s.replaceAll("[^0-9]", "");
                int libre = maximo - (fb.getDocument().getLength() - len);
                if (libre <= 0 || limpio.isEmpty() && !s.isEmpty()) {
                    return;
                }
                super.replace(fb, off, len, limpio.length() > libre ? limpio.substring(0, libre) : limpio, a);
            }
        });
    }

    /** Marca un campo como erroneo (borde rojo y mensaje) hasta que el usuario lo corrija. */
    public static void marcarError(JComponent campo, String mensaje) {
        campo.putClientProperty("error", Boolean.TRUE);
        campo.setBorder(campo instanceof JTextField ? bordeCampo(COLOR_ERROR) : BorderFactory.createLineBorder(COLOR_ERROR, 2));
        campo.setToolTipText(mensaje);
    }

    public static void limpiarError(JComponent campo) {
        campo.putClientProperty("error", null);
        campo.setToolTipText(null);
        if (campo instanceof JTextField) {
            campo.setBorder(bordeCampo(BORDE));
        } else if (campo instanceof javax.swing.AbstractButton b) {
            pintarBoton(b, false);
        } else {
            campo.setBorder(BorderFactory.createLineBorder(BORDE_SUAVE));
        }
    }

    // ------------------------------------------------------------ utilidades

    private static Font fuente(Font base, float tam) {
        return new Font(FUENTE, base == null ? Font.PLAIN : base.getStyle(), Math.round(tam));
    }

    /** Los iconos pequeños negros (icons8) se vuelven blancos para verse sobre la barra oscura. */
    private static ImageIcon claroSiEsOscuro(ImageIcon icono) {
        int w = icono.getIconWidth(), h = icono.getIconHeight();
        if (w <= 0 || h <= 0 || w > 64 || h > 64) {
            return icono;
        }
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        icono.paintIcon(null, g, 0, 0);
        g.dispose();
        long suma = 0;
        int n = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int p = img.getRGB(x, y);
                if ((p >>> 24) > 128) {
                    suma += (((p >> 16) & 255) + ((p >> 8) & 255) + (p & 255)) / 3;
                    n++;
                }
            }
        }
        if (n == 0 || suma / n > 80) {
            return icono; // ya es claro o de color (logo)
        }
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int a = img.getRGB(x, y) >>> 24;
                img.setRGB(x, y, (a << 24) | 0xFFFFFF);
            }
        }
        return new ImageIcon(img);
    }
}
