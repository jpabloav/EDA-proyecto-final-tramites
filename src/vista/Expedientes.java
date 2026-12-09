package vista;

import TDAPrioridad.*;
import java.awt.Color;
import java.io.File;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.UIManager;
import modelo.*;
import vista.*;


public class Expedientes extends javax.swing.JFrame {
    private ColaPrioridad<Expediente> colaExpedientes;
    private VistaAdmin vistaAdmin;
    private ExpedientesColaFrame expedientesColaFrame; 

    public Expedientes(ColaPrioridad<Expediente> colaExpedientes, VistaAdmin vistaAdmin) {
        this.colaExpedientes = colaExpedientes;
        this.vistaAdmin = vistaAdmin;
        initComponents();
        Estilo.aplicarVentana(this);
        Estilo.fijarLateral(jPanel2);
        configurarAyudas();
        Estilo.primario(jButton1); // Registrar
        String[] tipos = {"doc", "prioridad", "usuario", "dni", "telefono", "email", "asunto", "clip"};
        javax.swing.JLabel[] etiquetas = {jLabel2, jLabel3, jLabel5, jLabel4, jLabel8, jLabel9, jLabel6, jLabel7};
        for (int i = 0; i < tipos.length; i++) {
            etiquetas[i].setIcon(Estilo.icono(tipos[i], 24, Estilo.TEXTO));
            etiquetas[i].setIconTextGap(10);
        }
        //centrar
        setLocation(280, 50);
        this.setLocationRelativeTo(this);
    }

    private File archivoAdjunto;

    /** El ID lo genera el sistema: el usuario no puede repetirlo ni equivocarse al escribirlo. */
    private void asignarId() {
        int anio = java.time.Year.now().getValue();
        jTextField1.setText(vistaAdmin != null
                ? Expediente.generarId(anio, colaExpedientes, vistaAdmin.getPilaTerminados())
                : Expediente.generarId(anio, colaExpedientes));
    }

    public javax.swing.JButton getBotonRegistrar() {
        return jButton1;
    }

    public void enfocarPrimerCampo() {
        javax.swing.SwingUtilities.invokeLater(() -> cmbPrioridad.requestFocusInWindow());
    }

    /** Mensaje de resultado: no bloqueante (barra de estado) cuando esta dentro de la ventana principal. */
    private void aviso(String mensaje, boolean correcto) {
        if (vistaAdmin != null) {
            vistaAdmin.mostrarEstado(mensaje, correcto);
        } else {
            JOptionPane.showMessageDialog(ventana(), mensaje, correcto ? "Listo" : "Revisa los datos",
                    correcto ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
        }
    }

    private void limpiarErrores() {
        for (javax.swing.JComponent c : new javax.swing.JComponent[]{jTextField1, cmbPrioridad, jTextField3,
            jTextField4, jTextField7, jTextField8, jTextField5, btnAdjuntar}) {
            Estilo.limpiarError(c);
        }
    }

    /** Ayudas del formulario: textos guia, filtros de entrada y limpieza de errores al corregir. */
    private void configurarAyudas() {
        jTextField1.setEditable(false);
        jTextField1.setFocusable(false);
        jTextField1.setBackground(Estilo.BLOQUEADO);
        jTextField1.setToolTipText("Se genera automáticamente (correlativo por año)");
        asignarId();
        Estilo.placeholder(jTextField3, "Nombres y apellidos del interesado");
        Estilo.placeholder(jTextField4, "8 dígitos (RUC: 11)");
        Estilo.placeholder(jTextField7, "7 a 9 dígitos");
        Estilo.placeholder(jTextField8, "nombre@correo.com");
        Estilo.placeholder(jTextField5, "Resumen breve del trámite");
        Estilo.placeholder(jTextField6, "Opcional: adjunta un archivo");
        Estilo.soloDigitos(jTextField4, 11);
        Estilo.soloDigitos(jTextField7, 9);
        cmbPrioridad.setToolTipText("1 es la más urgente: se atiende primero");
        btnAdjuntar.setToolTipText("Elegir un archivo de tu PC como documento de referencia");
        for (javax.swing.JTextField f : new javax.swing.JTextField[]{jTextField1, jTextField3, jTextField4,
            jTextField7, jTextField8, jTextField5, jTextField6}) {
            f.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                public void insertUpdate(javax.swing.event.DocumentEvent e) { corregido(f); }
                public void removeUpdate(javax.swing.event.DocumentEvent e) { corregido(f); }
                public void changedUpdate(javax.swing.event.DocumentEvent e) { corregido(f); }
            });
        }
        cmbPrioridad.addActionListener(e -> Estilo.limpiarError(cmbPrioridad));
    }

    private void corregido(javax.swing.JTextField f) {
        Estilo.limpiarError(f);
        if (f == jTextField6) { // el boton Adjuntar representa a este campo
            Estilo.limpiarError(btnAdjuntar);
        }
    }

    /** Ventana que contiene el formulario (esta, o la principal si se muestra embebido). */
    private java.awt.Component ventana() {
        java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(jPanel1);
        return w != null ? w : this;
    }
    private Runnable alVolver;

    /** Si se define, "Volver" ejecuta esta accion en vez de cerrar la ventana (uso embebido en VistaAdmin). */
    public void setAlVolver(Runnable alVolver) {
        this.alVolver = alVolver;
    }

    /** Copia el archivo a la carpeta "adjuntos" y devuelve la ruta de la copia. */
    private String copiarAdjunto(String idExpediente, File origen) throws java.io.IOException {
        File carpeta = new File("adjuntos");
        if (!carpeta.exists() && !carpeta.mkdirs()) {
            throw new java.io.IOException("no se pudo crear la carpeta adjuntos");
        }
        String idSeguro = idExpediente.replaceAll("[^A-Za-z0-9_-]", "_");
        File destino = new File(carpeta, idSeguro + "_" + origen.getName());
        java.nio.file.Files.copy(origen.toPath(), destino.toPath(),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        return destino.getPath();
    }

    // Otros métodos y variables que ya tienes

    // Método para obtener la referencia de ExpedientesColaFrame
    public ExpedientesColaFrame getExpedientesColaFrame() {
        return expedientesColaFrame;
    }

    // Método para establecer la referencia de ExpedientesColaFrame
    public void setExpedientesColaFrame(ExpedientesColaFrame expedientesColaFrame) {
        this.expedientesColaFrame = expedientesColaFrame;
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jTextField1 = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        cmbPrioridad = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jTextField4 = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jTextField7 = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jTextField8 = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jTextField5 = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jTextField6 = new javax.swing.JTextField();
        btnAdjuntar = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        volver = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jButton3 = new javax.swing.JButton();
        jLabel10 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setPreferredSize(new java.awt.Dimension(800, 500));

        jButton1.setFont(new java.awt.Font("Helvetica Neue", 0, 18)); // NOI18N
        jButton1.setText("Registrar");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        cmbPrioridad.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Seleccione una prioridad", "1 - Urgente", "2 - Alta", "3 - Media", "4 - Baja", "5 - Minima" }));

        jTextField6.setEditable(false);

        btnAdjuntar.setText("Adjuntar");
        btnAdjuntar.setToolTipText("Adjuntar un archivo de tu PC");
        btnAdjuntar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAdjuntarActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Helvetica Neue", 0, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/identificador.png"))); // NOI18N
        jLabel2.setText("ID Expediente");

        jLabel3.setFont(new java.awt.Font("Helvetica Neue", 0, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/prioridad.png"))); // NOI18N
        jLabel3.setText("Prioridad del Expediente");

        jLabel5.setFont(new java.awt.Font("Helvetica Neue", 0, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 0, 0));
        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/user.png"))); // NOI18N
        jLabel5.setText("Nombre y apellido");

        jLabel4.setFont(new java.awt.Font("Helvetica Neue", 0, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 0));
        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/DNI.png"))); // NOI18N
        jLabel4.setText("DNI");

        jLabel8.setFont(new java.awt.Font("Helvetica Neue", 0, 18)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 0, 0));
        jLabel8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/telefono.png"))); // NOI18N
        jLabel8.setText("Telefono ");

        jLabel9.setFont(new java.awt.Font("Helvetica Neue", 0, 18)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(0, 0, 0));
        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/email.png"))); // NOI18N
        jLabel9.setText("Email");

        jLabel6.setFont(new java.awt.Font("Helvetica Neue", 0, 18)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 0, 0));
        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/asunto.png"))); // NOI18N
        jLabel6.setText("Asunto");

        jLabel7.setFont(new java.awt.Font("Helvetica Neue", 0, 18)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 0, 0));
        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/adjunto.png"))); // NOI18N
        jLabel7.setText("Documento de referencia");

        jPanel2.setBackground(new java.awt.Color(0, 0, 0));

        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel11.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Universidad_de_Lima_logo.png"))); // NOI18N

        volver.setForeground(new java.awt.Color(255, 255, 255));
        volver.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Volver.png"))); // NOI18N
        volver.setText("Volver");
        volver.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                volverMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                volverMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                volverMouseExited(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(volver, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, 149, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(44, 44, 44)
                .addComponent(jLabel11)
                .addGap(65, 65, 65)
                .addComponent(volver, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel1.setFont(new java.awt.Font("Helvetica Neue", 0, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Registrar Expediente");
        jLabel1.setToolTipText("");

        jButton3.setFont(new java.awt.Font("Helvetica Neue", 0, 18)); // NOI18N
        jButton3.setText("Limpiar");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(jLabel2)
                                    .addGap(127, 127, 127))
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel5)
                                        .addComponent(jLabel3)
                                        .addComponent(jLabel4)
                                        .addComponent(jLabel8)
                                        .addComponent(jLabel9)
                                        .addComponent(jLabel6))
                                    .addGap(45, 45, 45)))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel7)
                                .addGap(34, 34, 34)))
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnAdjuntar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(cmbPrioridad, javax.swing.GroupLayout.PREFERRED_SIZE, 338, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 338, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 338, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 338, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField7, javax.swing.GroupLayout.PREFERRED_SIZE, 338, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField8, javax.swing.GroupLayout.PREFERRED_SIZE, 338, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 338, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(45, 45, 45))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(43, 43, 43)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 546, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(46, 46, 46)
                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(58, 58, 58))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(31, 31, 31)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(cmbPrioridad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(jTextField7, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(jTextField8, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAdjuntar))
                .addGap(65, 65, 65)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(40, Short.MAX_VALUE))
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jLabel10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Universidad_de_Lima_logo.png"))); // NOI18N

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(50, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(50, Short.MAX_VALUE))
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(395, 395, 395)
                    .addComponent(jLabel10)
                    .addContainerGap(395, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(50, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(50, Short.MAX_VALUE))
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(245, 245, 245)
                    .addComponent(jLabel10)
                    .addContainerGap(245, Short.MAX_VALUE)))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        String id = jTextField1.getText().trim();
        // "3 - Media" -> "3"; la primera opcion es solo un texto guia
        String prioridad = cmbPrioridad.getSelectedIndex() == 0 ? ""
                : cmbPrioridad.getSelectedItem().toString().split(" ")[0];
        String nombre = jTextField3.getText().trim();
        String dni = jTextField4.getText().trim();
        String telefono = jTextField7.getText().trim();
        String email = jTextField8.getText().trim();
        String asunto = jTextField5.getText().trim();
        String documentoReferencia = jTextField6.getText().trim();

        // Se marcan en rojo TODOS los campos con error y se enfoca el primero
        javax.swing.JComponent[] campos = {jTextField1, cmbPrioridad, jTextField3, jTextField4, jTextField7,
            jTextField8, jTextField5, btnAdjuntar};
        String[] errores = {Validacion.id(id), Validacion.prioridad(prioridad), Validacion.nombre(nombre),
            Validacion.dni(dni), Validacion.telefono(telefono), Validacion.email(email),
            Validacion.asunto(asunto), Validacion.documento(documentoReferencia)};
        String primerError = null;
        for (int i = 0; i < campos.length; i++) {
            if (errores[i] != null) {
                Estilo.marcarError(campos[i], errores[i]);
                if (primerError == null) {
                    primerError = errores[i];
                    campos[i].requestFocusInWindow();
                }
            }
        }
        if (primerError != null) {
            aviso(primerError, false);
            return;
        }
        if (vistaAdmin.buscarExpediente(id) != null) {
            Estilo.marcarError(jTextField1, "Ya existe un expediente con ese ID.");
            jTextField1.requestFocusInWindow();
            aviso("El ID \"" + id + "\" ya existe. Ingresa un ID diferente.", false);
            return;
        }

        // Tipo de interesado: trabajador de la ULima o externo (persona / institucion)
        String[] tipos = {"Trabajador ULima", "Externo - Persona", "Externo - Institucion"};
        Object tipo = JOptionPane.showInputDialog(ventana(), "Tipo de interesado:", "Registro de expediente",
                JOptionPane.QUESTION_MESSAGE, null, tipos, tipos[1]);
        if (tipo == null) {
            return; // el usuario cancelo
        }
        boolean institucion = tipo.equals("Externo - Institucion");
        if (institucion != (dni.length() == 11)) {
            Estilo.marcarError(jTextField4, "El RUC (11 dígitos) corresponde solo a instituciones.");
            jTextField4.requestFocusInWindow();
            aviso(institucion ? "Una institución debe registrarse con RUC de 11 dígitos."
                    : "Un RUC de 11 dígitos solo corresponde a una institución.", false);
            return;
        }

        // Copia del archivo adjunto dentro de la carpeta "adjuntos"
        String rutaAdjunto = null;
        if (archivoAdjunto != null) {
            try {
                rutaAdjunto = copiarAdjunto(id, archivoAdjunto);
            } catch (java.io.IOException ex) {
                aviso("No se pudo copiar el archivo adjunto: " + ex.getMessage(), false);
                return;
            }
        }

        Expediente nuevoExpediente = new Expediente(id, Integer.parseInt(prioridad), nombre,
                (String) tipo, dni, asunto, documentoReferencia, telefono, email, new Date());
        nuevoExpediente.setDocumentoAdjunto(rutaAdjunto);
        // La cola ordena por prioridad; a igual prioridad, por orden de llegada
        colaExpedientes.encolar(nuevoExpediente, nuevoExpediente.getPrioridad());
        jButton3ActionPerformed(null); // limpiar formulario
        asignarId();
        aviso("Expediente " + id + " registrado correctamente (prioridad " + Estilo.nombrePrioridad(nuevoExpediente.getPrioridad()) + ").", true);
        cmbPrioridad.requestFocusInWindow();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void volverMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_volverMouseClicked
        if (alVolver != null) {
            alVolver.run(); // se muestra en la ventana principal: regresa al menu
        } else {
            this.dispose();
        }
    }//GEN-LAST:event_volverMouseClicked

    private void volverMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_volverMouseEntered
        // TODO add your handling code here:
        Estilo.hover(volver, true);
    }//GEN-LAST:event_volverMouseEntered

    private void volverMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_volverMouseExited
        // TODO add your handling code here:
        Estilo.hover(volver, false);
    }//GEN-LAST:event_volverMouseExited

    private void btnAdjuntarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdjuntarActionPerformed
        javax.swing.JFileChooser selector = new javax.swing.JFileChooser();
        selector.setDialogTitle("Adjuntar documento de referencia");
        if (selector.showOpenDialog(ventana()) == javax.swing.JFileChooser.APPROVE_OPTION) {
            archivoAdjunto = selector.getSelectedFile();
            jTextField6.setText(archivoAdjunto.getName());
        }
    }//GEN-LAST:event_btnAdjuntarActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
        asignarId();
        cmbPrioridad.setSelectedIndex(0);
        limpiarErrores();
        jTextField3.setText("");
        jTextField4.setText("");
        jTextField5.setText("");
        jTextField6.setText("");
        archivoAdjunto = null;
        jTextField7.setText("");
        jTextField8.setText("");
    }//GEN-LAST:event_jButton3ActionPerformed

    /**
     * @param args the command line arguments
     */


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdjuntar;
    private javax.swing.JComboBox<String> cmbPrioridad;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JTextField jTextField6;
    private javax.swing.JTextField jTextField7;
    private javax.swing.JTextField jTextField8;
    private javax.swing.JLabel volver;
    // End of variables declaration//GEN-END:variables
}
