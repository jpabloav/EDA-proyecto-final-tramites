package vista;

import TDA.*;
import TDAPrioridad.*;
import java.awt.Color;
import javax.swing.UIManager;
import modelo.*;

public class VistaAdmin extends javax.swing.JFrame {
    private Administrador administrador;
    private ColaPrioridad<Expediente> colaExpedientes;
    private ExpedientesColaFrame expedientesColaFrame;
    private Lista<String> listaDependencias;
    private Pila<Expediente> pilaTerminados ;

    public VistaAdmin(Administrador administrador, ColaPrioridad<Expediente> colaExpedientes, 
        Lista<String> listaDependencias, Pila<Expediente> pilaTerminados) {
        this.administrador = administrador;
        this.colaExpedientes = colaExpedientes;
        this.listaDependencias = listaDependencias;
        this.pilaTerminados = pilaTerminados;
        initComponents();
        setTitle("Sistema de Trámite Documentario - Universidad de Lima");

        // dependencias iniciales (solo si la lista esta vacia o no las tiene)
        String[] iniciales = {Expediente.SIN_DEPENDENCIA, "Dependencia 1", "Dependencia 2", "Dependencia 3"};
        for (String dep : iniciales) {
            if (!listaDependencias.buscar(dep)) {
                listaDependencias.agregar(dep);
            }
        }

        jLabel2.setToolTipText("Registrar un nuevo expediente (Ctrl+N)");
        jLabel5.setToolTipText("Ver los expedientes en curso (Ctrl+E)");
        jLabel3.setToolTipText("Cerrar sesión (Ctrl+Q)");
        jLabel1.setText("Sistema de Gestión de Trámite Documentario en la ULima.");

        crearMenu();
        reorganizarLateral();
        Estilo.aplicarVentana(this);   // primero el tema; la pantalla de inicio se construye despues con su propio estilo
        Estilo.fijarLateral(lateral);
        tituloMenu.setFont(new java.awt.Font(Estilo.FUENTE, java.awt.Font.BOLD, 11));
        tituloMenu.setForeground(new java.awt.Color(150, 150, 150));
        usuarioLateral.setFont(new java.awt.Font(Estilo.FUENTE, java.awt.Font.PLAIN, 12));
        usuarioLateral.setForeground(new java.awt.Color(170, 170, 170));  // despues del tema, para que mida igual que en las demas pantallas
        construirInicio();
        construirMarco();

        setMinimumSize(new java.awt.Dimension(1000, 640));
        pack();
        // tamaño comodo, pero nunca mayor que el area util de la pantalla (sin tapar la barra de tareas)
        java.awt.Rectangle pantalla = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        java.awt.Dimension d = getSize();
        setSize(Math.min(Math.max(d.width, 1080), pantalla.width), Math.min(Math.max(d.height, 700), pantalla.height));
        setLocationRelativeTo(null);
        actualizarResumen();

        // Resumen en vivo y alertas automaticas
        temporizadorResumen = new javax.swing.Timer(3000, e -> actualizarResumen());
        temporizadorResumen.start();
        temporizadorAlertas = new javax.swing.Timer(30000, e -> revisarAlertas());
        temporizadorAlertas.setInitialDelay(1500);
        temporizadorAlertas.start();
    }

    private AlertasFrame alertasFrame;
    private javax.swing.Timer temporizadorAlertas;
    private javax.swing.Timer temporizadorResumen;
    private javax.swing.Timer temporizadorEstado;
    private int alertasConocidas = 0;

    public Pila<Expediente> getPilaTerminados() {
        return pilaTerminados;
    }

    /** Busca un expediente por ID tanto en la cola como entre los terminados. */
    public Expediente buscarExpediente(String id) {
        Expediente e = colaExpedientes.buscar(x -> x.getId().equals(id));
        if (e != null) {
            return e;
        }
        for (Expediente t : pilaTerminados) {
            if (t.getId().equals(id)) {
                return t;
            }
        }
        return null;
    }

    private java.awt.Container menuPrincipal;     // pantalla de inicio (contenido original)
    private javax.swing.JPanel centro;               // zona donde se muestra la pantalla actual
    private javax.swing.JLabel lblEstado = new javax.swing.JLabel(" ");
    private javax.swing.JLabel lblInfo = new javax.swing.JLabel(" ");
    private javax.swing.JLabel numEnCurso = new javax.swing.JLabel("0");
    private javax.swing.JLabel numSinAtender = new javax.swing.JLabel("0");
    private javax.swing.JLabel numFinalizados = new javax.swing.JLabel("0");
    private javax.swing.JMenu menuExtra;
    private javax.swing.JPanel lateral;
    private final javax.swing.JLabel tituloMenu = new javax.swing.JLabel("MENÚ");
    private final javax.swing.JLabel usuarioLateral = new javax.swing.JLabel();

    private static javax.swing.JComponent botonLateral(javax.swing.JLabel boton) {
        boton.setAlignmentX(0.5f);
        boton.setPreferredSize(new java.awt.Dimension(Estilo.ANCHO_LATERAL, 46));
        boton.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 46));
        return boton;
    }

    private static javax.swing.JComponent seccion(javax.swing.JLabel l) {
        l.setAlignmentX(0.5f);
        l.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 20));
        l.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 16));
        return l;
    }

    private static final java.awt.Color VERDE_CLARO = new java.awt.Color(150, 225, 170);
    private static final java.awt.Color ROJO_CLARO = new java.awt.Color(255, 150, 150);

    // ------------------------------------------------------------ construccion de la pantalla

    /** Barra de estado inferior y zona central intercambiable. */
    private void construirMarco() {
        menuPrincipal = jPanel2;
        centro = new javax.swing.JPanel(new java.awt.BorderLayout());
        centro.setBackground(java.awt.Color.WHITE);
        centro.add(menuPrincipal, java.awt.BorderLayout.CENTER);

        lblEstado.setForeground(java.awt.Color.WHITE);
        lblEstado.setFont(new java.awt.Font(Estilo.FUENTE, java.awt.Font.BOLD, 13));
        lblInfo.setForeground(new java.awt.Color(200, 200, 200));
        lblInfo.setFont(new java.awt.Font(Estilo.FUENTE, java.awt.Font.PLAIN, 13));
        javax.swing.JPanel barra = new javax.swing.JPanel(new java.awt.BorderLayout());
        barra.setBackground(Estilo.BARRA);
        barra.setBorder(javax.swing.BorderFactory.createEmptyBorder(7, 16, 7, 16));
        barra.add(lblEstado, java.awt.BorderLayout.CENTER);
        barra.add(lblInfo, java.awt.BorderLayout.EAST);

        javax.swing.JPanel raiz = new javax.swing.JPanel(new java.awt.BorderLayout());
        raiz.add(centro, java.awt.BorderLayout.CENTER);
        raiz.add(barra, java.awt.BorderLayout.SOUTH);
        setContentPane(raiz);
    }

    /** Barra lateral con el mismo ancho y disposicion que las demas pantallas; el contenido ocupa el resto. */
    private void reorganizarLateral() {
        lateral = new javax.swing.JPanel();
        lateral.setBackground(java.awt.Color.BLACK); // Estilo lo convierte al gris del tema
        lateral.setLayout(new javax.swing.BoxLayout(lateral, javax.swing.BoxLayout.Y_AXIS));
        lateral.add(javax.swing.Box.createVerticalStrut(34));
        jLabel4.setAlignmentX(0.5f);
        lateral.add(jLabel4);
        lateral.add(javax.swing.Box.createVerticalStrut(40));
        lateral.add(seccion(tituloMenu));
        lateral.add(javax.swing.Box.createVerticalStrut(6));
        for (javax.swing.JLabel boton : new javax.swing.JLabel[]{jLabel2, jLabel5}) {
            lateral.add(botonLateral(boton));
            lateral.add(javax.swing.Box.createVerticalStrut(6));
        }
        lateral.add(javax.swing.Box.createVerticalGlue());
        // sesion separada abajo: quien esta conectado y la salida
        javax.swing.JSeparator sep = new javax.swing.JSeparator();
        sep.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(new java.awt.Color(75, 75, 75));
        sep.setBackground(new java.awt.Color(75, 75, 75));
        lateral.add(sep);
        lateral.add(javax.swing.Box.createVerticalStrut(12));
        usuarioLateral.setText("Sesión: " + administrador.getUsuario());
        lateral.add(seccion(usuarioLateral));
        lateral.add(javax.swing.Box.createVerticalStrut(6));
        lateral.add(botonLateral(jLabel3));
        lateral.add(javax.swing.Box.createVerticalStrut(18));

        jPanel2.removeAll();
        jPanel2.setBackground(java.awt.Color.WHITE);
        jPanel2.setPreferredSize(null);
        jPanel2.setLayout(new java.awt.BorderLayout());
        jPanel2.add(lateral, java.awt.BorderLayout.WEST);
        jPanel2.add(jPanel1, java.awt.BorderLayout.CENTER);
    }

    /** Panel que contiene la barra lateral y el contenido de una pantalla (se muestra sin los margenes blancos). */
    private static java.awt.Container raizDe(java.awt.Container c) {
        for (java.awt.Component h : c.getComponents()) {
            if (h instanceof javax.swing.JPanel && Estilo.LATERAL.equals(h.getBackground())) {
                return c;
            }
        }
        for (java.awt.Component h : c.getComponents()) {
            if (h instanceof java.awt.Container k) {
                java.awt.Container r = raizDe(k);
                if (r != null) {
                    return r;
                }
            }
        }
        return null;
    }

    /** Pantalla de inicio: bienvenida y tarjetas con el resumen (visibilidad del estado del sistema). */
    private void construirInicio() {
        jPanel1.removeAll();
        jPanel1.setLayout(new java.awt.BorderLayout());
        jPanel1.setPreferredSize(new java.awt.Dimension(820, 600));
        jLabel7.setIcon(new Estilo.ImagenHD("/icon/campus_banner.jpg", 820, 210, true));
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jPanel1.add(jLabel7, java.awt.BorderLayout.NORTH);

        javax.swing.JLabel bienvenida = new javax.swing.JLabel("Bienvenido, " + administrador.getUsuario());
        bienvenida.setFont(new java.awt.Font(Estilo.FUENTE, java.awt.Font.BOLD, 28));
        bienvenida.setForeground(Estilo.LATERAL);
        javax.swing.JLabel sub = new javax.swing.JLabel("Sistema de Gestión de Trámite Documentario · Universidad de Lima");
        sub.setFont(new java.awt.Font(Estilo.FUENTE, java.awt.Font.PLAIN, 15));
        sub.setForeground(Estilo.TEXTO_SUAVE);
        javax.swing.JPanel titulos = new javax.swing.JPanel();
        titulos.setLayout(new javax.swing.BoxLayout(titulos, javax.swing.BoxLayout.Y_AXIS));
        titulos.setOpaque(false);
        titulos.add(bienvenida);
        titulos.add(javax.swing.Box.createVerticalStrut(4));
        titulos.add(sub);

        javax.swing.JPanel tarjetas = new javax.swing.JPanel(new java.awt.GridLayout(1, 3, 18, 0));
        tarjetas.setOpaque(false);
        tarjetas.add(tarjeta("En curso", "Expedientes en atención", numEnCurso, new java.awt.Color(40, 90, 150), this::mostrarCola));
        tarjetas.add(tarjeta("Sin atender", "Requieren atención ahora", numSinAtender, Estilo.COLOR_ERROR, this::mostrarAlertas));
        tarjetas.add(tarjeta("Finalizados", "Trámites concluidos", numFinalizados, Estilo.COLOR_EXITO, this::mostrarTerminados));

        javax.swing.JLabel ayuda = new javax.swing.JLabel(
                "Atajos:  Ctrl+N registrar  ·  Ctrl+E en curso  ·  Ctrl+T terminados  ·  Ctrl+L alertas  ·  Ctrl+B seguimiento");
        ayuda.setFont(new java.awt.Font(Estilo.FUENTE, java.awt.Font.ITALIC, 13));
        ayuda.setForeground(Estilo.TEXTO_SUAVE);

        javax.swing.JPanel cuerpo = new javax.swing.JPanel(new java.awt.BorderLayout(0, 22));
        cuerpo.setBackground(java.awt.Color.WHITE);
        cuerpo.setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 36, 20, 36));
        cuerpo.add(titulos, java.awt.BorderLayout.NORTH);
        javax.swing.JPanel zonaTarjetas = new javax.swing.JPanel(new java.awt.BorderLayout());
        zonaTarjetas.setOpaque(false);
        zonaTarjetas.add(tarjetas, java.awt.BorderLayout.NORTH);
        cuerpo.add(zonaTarjetas, java.awt.BorderLayout.CENTER);
        cuerpo.add(ayuda, java.awt.BorderLayout.SOUTH);
        jPanel1.add(cuerpo, java.awt.BorderLayout.CENTER);
        jPanel1.setBackground(java.awt.Color.WHITE);
    }

    private javax.swing.JPanel tarjeta(String titulo, String descripcion, javax.swing.JLabel numero,
            java.awt.Color color, Runnable alClic) {
        numero.setFont(new java.awt.Font(Estilo.FUENTE, java.awt.Font.BOLD, 46));
        numero.setForeground(color);
        javax.swing.JLabel t = new javax.swing.JLabel(titulo);
        t.setFont(new java.awt.Font(Estilo.FUENTE, java.awt.Font.BOLD, 16));
        t.setForeground(Estilo.TEXTO);
        javax.swing.JLabel d = new javax.swing.JLabel(descripcion + " ");
        d.setFont(new java.awt.Font(Estilo.FUENTE, java.awt.Font.PLAIN, 13));
        d.setForeground(Estilo.TEXTO_SUAVE);
        javax.swing.JLabel ver = new javax.swing.JLabel("Ver →");
        ver.setFont(new java.awt.Font(Estilo.FUENTE, java.awt.Font.BOLD, 13));
        ver.setForeground(color);

        javax.swing.JPanel p = new javax.swing.JPanel();
        p.setLayout(new javax.swing.BoxLayout(p, javax.swing.BoxLayout.Y_AXIS));
        p.setBackground(java.awt.Color.WHITE);
        p.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(Estilo.REJILLA),
                javax.swing.BorderFactory.createEmptyBorder(16, 18, 14, 18)));
        for (java.awt.Component c : new java.awt.Component[]{t, numero, d, javax.swing.Box.createVerticalStrut(8), ver}) {
            ((javax.swing.JComponent) c).setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            p.add(c);
        }
        p.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        p.setToolTipText("Clic para abrir: " + titulo.toLowerCase());
        p.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                alClic.run();
            }

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                p.setBackground(new java.awt.Color(248, 248, 250));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                p.setBackground(java.awt.Color.WHITE);
            }
        });
        return p;
    }

    private void actualizarResumen() {
        int enCurso = colaExpedientes.longitud();
        int sin = AlertasFrame.contarPendientes(colaExpedientes);
        int fin = pilaTerminados.longitud();
        numEnCurso.setText(String.valueOf(enCurso));
        numSinAtender.setText(String.valueOf(sin));
        numFinalizados.setText(String.valueOf(fin));
        lblInfo.setText(administrador.getUsuario() + "   |   " + enCurso + " en curso   ·   " + sin
                + " sin atender   ·   " + fin + " finalizados");
    }

    // ------------------------------------------------------------ mensajes de estado

    /** Mensaje no bloqueante en la barra inferior (se borra solo). */
    public void mostrarEstado(String mensaje, boolean correcto) {
        lblEstado.setForeground(correcto ? VERDE_CLARO : ROJO_CLARO);
        lblEstado.setText("●  " + mensaje);
        if (temporizadorEstado != null) {
            temporizadorEstado.stop();
        }
        temporizadorEstado = new javax.swing.Timer(6000, e -> lblEstado.setText(" "));
        temporizadorEstado.setRepeats(false);
        temporizadorEstado.start();
        actualizarResumen();
    }

    // ------------------------------------------------------------ navegacion

    /** Muestra el contenido de otra ventana dentro de esta misma (sin abrir una nueva). */
    private void mostrar(javax.swing.JFrame origen) {
        quitarMenuExtra();
        javax.swing.JMenuBar barraOrigen = origen.getJMenuBar();
        if (barraOrigen != null && barraOrigen.getMenuCount() > 0) {
            menuExtra = barraOrigen.getMenu(0); // p. ej. "Seguimiento"
            getJMenuBar().add(menuExtra);
        }
        java.awt.Container raiz = raizDe(origen.getContentPane());
        mostrarContenido(raiz != null ? raiz : origen.getContentPane());
    }

    private void mostrarContenido(java.awt.Container contenido) {
        lblEstado.setText(" "); // el mensaje anterior ya no aplica a la nueva pantalla
        centro.removeAll();
        centro.add(contenido, java.awt.BorderLayout.CENTER);
        // la ventana solo crece (nunca se encoge) para que no "salte" al navegar
        java.awt.Dimension necesario = getPreferredSize();
        java.awt.Dimension actual = getSize();
        java.awt.Rectangle pantalla = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        if (necesario.width > actual.width || necesario.height > actual.height) {
            setSize(Math.min(Math.max(actual.width, necesario.width), pantalla.width),
                    Math.min(Math.max(actual.height, necesario.height), pantalla.height));
            setLocationRelativeTo(null);
        }
        centro.revalidate();
        centro.repaint();
        getJMenuBar().revalidate();
        getJMenuBar().repaint();
    }

    private void quitarMenuExtra() {
        if (menuExtra != null) {
            getJMenuBar().remove(menuExtra);
            menuExtra = null;
        }
    }

    private void seccionActiva(boolean registrar, boolean ver) {
        Estilo.activo(jLabel2, registrar);
        Estilo.activo(jLabel5, ver);
    }

    public void mostrarMenu() {
        quitarMenuExtra();
        seccionActiva(false, false);
        actualizarResumen();
        mostrarContenido(menuPrincipal);
    }

    public void mostrarRegistro() {
        seccionActiva(true, false);
        Expedientes registro = new Expedientes(colaExpedientes, this);
        registro.setAlVolver(this::mostrarMenu);
        mostrar(registro);
        getRootPane().setDefaultButton(registro.getBotonRegistrar()); // Enter = Registrar
        registro.enfocarPrimerCampo();
    }

    public void mostrarCola() {
        seccionActiva(false, true);
        getRootPane().setDefaultButton(null);
        ExpedientesColaFrame cola = new ExpedientesColaFrame(colaExpedientes, pilaTerminados, listaDependencias);
        cola.setHost(this);
        mostrar(cola);
    }

    public void mostrarTerminados() {
        seccionActiva(false, true);
        getRootPane().setDefaultButton(null);
        ExpedientesTerminados term = new ExpedientesTerminados(colaExpedientes, pilaTerminados, listaDependencias);
        term.setHost(this);
        mostrar(term);
    }

    private javax.swing.JMenuItem item(String texto, int tecla, Runnable accion) {
        javax.swing.JMenuItem it = new javax.swing.JMenuItem(texto);
        it.setAccelerator(javax.swing.KeyStroke.getKeyStroke(tecla,
                java.awt.Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        it.addActionListener(e -> accion.run());
        return it;
    }

    private void crearMenu() {
        javax.swing.JMenuBar barra = new javax.swing.JMenuBar();
        javax.swing.JMenu menu = new javax.swing.JMenu("Gestión");
        menu.setMnemonic(java.awt.event.KeyEvent.VK_G);

        menu.add(item("Inicio", java.awt.event.KeyEvent.VK_H, this::mostrarMenu));
        menu.add(item("Registrar expediente", java.awt.event.KeyEvent.VK_N, this::mostrarRegistro));
        menu.add(item("Expedientes en curso", java.awt.event.KeyEvent.VK_E, this::mostrarCola));
        menu.add(item("Expedientes terminados", java.awt.event.KeyEvent.VK_T, this::mostrarTerminados));
        menu.addSeparator();
        menu.add(item("Alertas (expedientes sin atender)", java.awt.event.KeyEvent.VK_L, this::mostrarAlertas));
        menu.add(item("Dependencias", java.awt.event.KeyEvent.VK_D,
                () -> new DependenciasFrame(colaExpedientes, pilaTerminados, listaDependencias).setVisible(true)));
        menu.add(item("Seguimiento por ID...", java.awt.event.KeyEvent.VK_B, this::buscarSeguimiento));
        menu.addSeparator();
        menu.add(item("Cerrar sesión", java.awt.event.KeyEvent.VK_Q, this::cerrarSesionYVolver));
        barra.add(menu);
        setJMenuBar(barra);
    }

    private void buscarSeguimiento() {
        String id = javax.swing.JOptionPane.showInputDialog(this, "ID del expediente:", "Seguimiento por ID",
                javax.swing.JOptionPane.QUESTION_MESSAGE);
        if (id == null || id.trim().isEmpty()) {
            return;
        }
        Expediente e = buscarExpediente(id.trim());
        if (e == null) {
            mostrarEstado("No existe un expediente con el ID \"" + id.trim() + "\".", false);
        } else {
            new SeguimientoFrame(e).setVisible(true);
        }
    }

    private void mostrarAlertas() {
        if (alertasFrame == null || !alertasFrame.isDisplayable()) {
            alertasFrame = new AlertasFrame(colaExpedientes);
        }
        alertasFrame.actualizar();
        alertasFrame.setVisible(true);
        alertasFrame.toFront();
    }

    /** Abre la lista de alertas al iniciar y cada vez que aparecen expedientes sin atender nuevos. */
    private void revisarAlertas() {
        int pendientes = AlertasFrame.contarPendientes(colaExpedientes);
        boolean abierta = alertasFrame != null && alertasFrame.isDisplayable() && alertasFrame.isVisible();
        if (pendientes > alertasConocidas && !abierta) {
            mostrarAlertas();
        }
        alertasConocidas = pendientes;
    }

    private void cerrarSesion() {
        Sistema.guardar();
        temporizadorAlertas.stop();
        temporizadorResumen.stop();
        if (temporizadorEstado != null) {
            temporizadorEstado.stop();
        }
        if (alertasFrame != null) {
            alertasFrame.dispose();
        }
    }

    private void cerrarSesionYVolver() {
        cerrarSesion();
        new LoginFrame().setVisible(true);
        this.dispose();
    }

    public ExpedientesColaFrame getExpedientesColaFrame() {
        return expedientesColaFrame;
    }

    public void setExpedientesColaFrame(ExpedientesColaFrame expedientesColaFrame) {
        this.expedientesColaFrame = expedientesColaFrame;
    }

    private void agregarExpediente(Expediente nuevoExpediente) {
        colaExpedientes.encolar(nuevoExpediente, nuevoExpediente.getPrioridad());
        if (expedientesColaFrame != null && expedientesColaFrame.isVisible()) {
            expedientesColaFrame.actualizarTabla();
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel6 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();

        jLabel6.setText("jLabel6");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel2.setBackground(new java.awt.Color(0, 0, 0));
        jPanel2.setPreferredSize(new java.awt.Dimension(800, 500));

        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/icons8-ojo-24.png"))); // NOI18N
        jLabel5.setText("Ver Expedientes");
        jLabel5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel5MouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLabel5MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jLabel5MouseExited(evt);
            }
        });

        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/log_out.png"))); // NOI18N
        jLabel3.setText("Log Out");
        jLabel3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel3MouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLabel3MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jLabel3MouseExited(evt);
            }
        });

        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Universidad_de_Lima_logo.png"))); // NOI18N

        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/icons8-docs-24.png"))); // NOI18N
        jLabel2.setText("Registrar Expediente");
        jLabel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel2MouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLabel2MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jLabel2MouseExited(evt);
            }
        });

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setBackground(new java.awt.Color(0, 0, 0));
        jLabel1.setFont(new java.awt.Font("Helvetica Neue", 0, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setText("Sistema de Gestión de Tramite Documentario en la ULima.");

        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/horizontal-img_1538_escudo.jpg"))); // NOI18N

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, 603, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(55, 55, 55)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 489, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(246, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel4)
                .addGap(93, 93, 93)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(50, Short.MAX_VALUE)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(49, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(50, Short.MAX_VALUE)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(68, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jLabel3MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel3MouseClicked
        // TODO add your handling code here:
        cerrarSesionYVolver();
    }//GEN-LAST:event_jLabel3MouseClicked

    private void jLabel3MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel3MouseEntered
        // TODO add your handling code here:
        Estilo.hover(jLabel3, true);
    }//GEN-LAST:event_jLabel3MouseEntered

    private void jLabel3MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel3MouseExited
        // TODO add your handling code here:
        Estilo.hover(jLabel3, false);
    }//GEN-LAST:event_jLabel3MouseExited

    private void jLabel5MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel5MouseClicked
        // TODO add your handling code here:
        mostrarCola();
    }//GEN-LAST:event_jLabel5MouseClicked

    private void jLabel5MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel5MouseEntered
        // TODO add your handling code here:
        Estilo.hover(jLabel5, true);
    }//GEN-LAST:event_jLabel5MouseEntered

    private void jLabel5MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel5MouseExited
        // TODO add your handling code here:
        Estilo.hover(jLabel5, false);
    }//GEN-LAST:event_jLabel5MouseExited

    private void jLabel2MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MouseExited
        // TODO add your handling code here:
        Estilo.hover(jLabel2, false);
    }//GEN-LAST:event_jLabel2MouseExited

    private void jLabel2MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MouseEntered
        // TODO add your handling code here:
        Estilo.hover(jLabel2, true);
    }//GEN-LAST:event_jLabel2MouseEntered

    private void jLabel2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MouseClicked
        // TODO add your handling code here:
        mostrarRegistro();
    }//GEN-LAST:event_jLabel2MouseClicked

    /**
     * @param args the command line arguments
     */
    
    public static void main(String args[]) {
        try {
            UIManager.setLookAndFeel("com.sun.java.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            e.printStackTrace();
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                Administrador admin = new Administrador();
                // Colas y listas
                ColaPrioridad<Expediente> colaExpedientes = new ColaPrioridad<>();
                Lista<String> listaDependencias = new Lista<>();
                Pila<Expediente> pilaTerminados = new Pila<>();
                VistaAdmin vistaAdmin = new VistaAdmin(admin, colaExpedientes, listaDependencias, pilaTerminados);
                vistaAdmin.setVisible(true);
                

                ExpedientesColaFrame expedientesColaFrame = new ExpedientesColaFrame(colaExpedientes, pilaTerminados, listaDependencias);
                vistaAdmin.setExpedientesColaFrame(expedientesColaFrame);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    // End of variables declaration//GEN-END:variables
}
