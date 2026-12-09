package vista;

import TDA.*;
import TDAPrioridad.*;
import java.awt.Color;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import modelo.*;

public class ExpedientesColaFrame extends javax.swing.JFrame {

    private ColaPrioridad<Expediente> colaExpedientes;
    private VistaAdmin vistaAdmin;
    private ExpedientesColaFrame expedientesColaFrame;
    private Pila<Expediente> pilaTerminados;
    private Lista<String> listaDependencias;

    public ExpedientesColaFrame(ColaPrioridad<Expediente> colaExpedientes, 
            Pila<Expediente> pilaTerminados, Lista<String> listaDependencias) {
        initComponents();
        
        //centrar
        setLocation(280, 50);
        this.setLocationRelativeTo(this);
        
        //panel oculto
        datosExp.setVisible(false);
        
        //dependencia ocultas
        cambiarDep.setVisible(false);
        textDep.setVisible(false);
        listoButtom.setVisible(false);
        
        this.colaExpedientes = colaExpedientes;
        this.pilaTerminados = pilaTerminados;
        this.listaDependencias = listaDependencias;
        
        actualizarTabla(); // Actualizar la tabla al crear el frame

        // Menu de seguimiento del expediente seleccionado
        javax.swing.JMenuBar barra = new javax.swing.JMenuBar();
        javax.swing.JMenu menu = new javax.swing.JMenu("Seguimiento");
        javax.swing.JMenuItem item = new javax.swing.JMenuItem("Ver historial del expediente seleccionado");
        item.addActionListener(e -> abrirSeguimiento());
        menu.add(item);
        barra.add(menu);
        setJMenuBar(barra);
        Estilo.aplicarVentana(this);
        Estilo.fijarLateral(jPanel4);
        jToggleButton1.setText("Derivar");
        jButton2.setText("Finalizar trámite");
        Estilo.primario(jButton2);
        jButton1.setToolTipText("Ver los datos completos del expediente seleccionado");
        jToggleButton1.setToolTipText("Derivar el expediente a otra dependencia");
        jButton2.setToolTipText("Marcar el trámite como finalizado");
        configurarTabla("No hay expedientes en curso. Usa «Registrar Expediente» para crear el primero.");
        pack();
    }

    private Expediente filaSeleccionadaComoExpediente() {
        final String id = (String) jTable1.getValueAt(jTable1.getSelectedRow(), 0);
        return colaExpedientes.buscar(x -> x.getId().equals(id));
    }

    private VistaAdmin host;
    /** Mensaje de resultado no bloqueante (barra de estado) cuando se muestra dentro de la ventana principal. */
    private void aviso(String mensaje, boolean correcto) {
        if (host != null) {
            host.mostrarEstado(mensaje, correcto);
        } else {
            JOptionPane.showMessageDialog(ventana(), mensaje, correcto ? "Listo" : "Aviso",
                    correcto ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
        }
    }

    private void seleccionarFila(String id) {
        for (int i = 0; i < jTable1.getRowCount(); i++) {
            if (id.equals(jTable1.getValueAt(i, 0))) {
                jTable1.setRowSelectionInterval(i, i);
                return;
            }
        }
    }

    private void configurarTabla(String mensajeVacio) {
        jTable1.putClientProperty("mensajeVacio", mensajeVacio);
        jTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && jTable1.getSelectedRow() != -1) {
                jButton1ActionPerformed(null); // mostrar los detalles al seleccionar una fila
            }
        });
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && jTable1.getSelectedRow() != -1) {
                    new SeguimientoFrame(filaSeleccionadaComoExpediente()).setVisible(true);
                }
            }
        });
    }


    /** Si se define, la ventana se muestra dentro de VistaAdmin y la navegacion no abre ventanas nuevas. */
    public void setHost(VistaAdmin host) {
        this.host = host;
    }

    private java.awt.Component ventana() {
        java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(jTable1);
        return w != null ? w : this;
    }

    private Expediente expedienteSeleccionado() {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) {
            aviso("Selecciona un expediente de la tabla primero.", false);
            return null;
        }
        final String id = (String) jTable1.getValueAt(fila, 0);
        return colaExpedientes.buscar(x -> x.getId().equals(id));
    }

    private void abrirSeguimiento() {
        Expediente exp = expedienteSeleccionado();
        if (exp != null) {
            new SeguimientoFrame(exp).setVisible(true);
        }
    }

    /** Deriva el expediente seleccionado a una dependencia elegida de la lista (nunca a "Sin dependencia"). */
    private void derivarSeleccionado() {
        Expediente exp = expedienteSeleccionado();
        if (exp == null) {
            return;
        }
        java.util.ArrayList<String> opciones = new java.util.ArrayList<>();
        for (int i = 1; i <= listaDependencias.longitud(); i++) {
            String dep = listaDependencias.iesimo(i);
            if (!Expediente.SIN_DEPENDENCIA.equals(dep)) {
                opciones.add(dep);
            }
        }
        if (opciones.isEmpty()) {
            JOptionPane.showMessageDialog(ventana(), "No hay dependencias. Crealas en Gestion > Dependencias.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Object destino = JOptionPane.showInputDialog(ventana(), "Derivar el expediente " + exp.getId() + " a:",
                "Cambiar dependencia", JOptionPane.QUESTION_MESSAGE, null, opciones.toArray(),
                opciones.get(0));
        if (destino == null || destino.equals(exp.getDependencia())) {
            return;
        }
        String obs = JOptionPane.showInputDialog(ventana(), "Observacion de la derivacion (opcional):");
        if (obs == null) {
            return;
        }
        exp.derivarA((String) destino, obs.trim().isEmpty() ? "Sin observaciones" : obs.trim());
        actualizarTabla();
        seleccionarFila(exp.getId());
        aviso("Expediente " + exp.getId() + " derivado a " + destino + ".", true);
    }

    private String listarDependencias() {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= listaDependencias.longitud(); i++) {
            sb.append(i > 1 ? ", " : "").append(listaDependencias.iesimo(i));
        }
        return sb.toString();
    }

    private String dependenciaValida(String texto) {
        for (int i = 1; i <= listaDependencias.longitud(); i++) {
            String dep = listaDependencias.iesimo(i);
            if (dep.equalsIgnoreCase(texto.trim())) {
                return dep;
            }
        }
        return null;
    }
  
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jSpinner1 = new javax.swing.JSpinner();
        jLabel2 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jComboBox1 = new javax.swing.JComboBox<>();
        datosExp = new javax.swing.JPanel();
        jlabelID = new javax.swing.JLabel();
        jLabelPrioridad = new javax.swing.JLabel();
        jLabelNombres = new javax.swing.JLabel();
        jLabelDNI = new javax.swing.JLabel();
        jLabelTelefono = new javax.swing.JLabel();
        jLabelEmail = new javax.swing.JLabel();
        jLabelAsunto = new javax.swing.JLabel();
        jLabelDocRef = new javax.swing.JLabel();
        jLabelDependencia = new javax.swing.JLabel();
        jToggleButton1 = new javax.swing.JToggleButton();
        textDep = new javax.swing.JTextField();
        cambiarDep = new javax.swing.JLabel();
        listoButtom = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        volver = new javax.swing.JLabel();
        expTerminados = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();

        jLabel2.setText("jLabel2");

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setPreferredSize(new java.awt.Dimension(800, 500));

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Expediente ID", "Prioridad", "Fecha de inicio", "Dependencia"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Prioridad", "ID", "Fecha", "Dependencia" }));
        jComboBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox1ActionPerformed(evt);
            }
        });

        jlabelID.setText("Identificador");

        jLabelPrioridad.setText("Prioridad");

        jLabelNombres.setText("Nombre y Apellido:");

        jLabelDNI.setText("DNI");

        jLabelTelefono.setText("Telefono");

        jLabelEmail.setText("Email");

        jLabelAsunto.setText("Asunto");

        jLabelDocRef.setText("Documento referencial");

        jLabelDependencia.setText("Dependencia");

        jToggleButton1.setText("Editar");
        jToggleButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton1ActionPerformed(evt);
            }
        });

        textDep.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                textDepActionPerformed(evt);
            }
        });

        cambiarDep.setText("Dependencia:");

        listoButtom.setText("Listo");
        listoButtom.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                listoButtomActionPerformed(evt);
            }
        });

        jButton2.setBackground(new java.awt.Color(255, 0, 0));
        jButton2.setText("Finalizar tramite");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout datosExpLayout = new javax.swing.GroupLayout(datosExp);
        datosExp.setLayout(datosExpLayout);
        datosExpLayout.setHorizontalGroup(
            datosExpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(datosExpLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(datosExpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(datosExpLayout.createSequentialGroup()
                        .addGroup(datosExpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(textDep, javax.swing.GroupLayout.PREFERRED_SIZE, 409, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cambiarDep, javax.swing.GroupLayout.PREFERRED_SIZE, 225, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 29, Short.MAX_VALUE)
                        .addGroup(datosExpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jToggleButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(listoButtom, javax.swing.GroupLayout.DEFAULT_SIZE, 115, Short.MAX_VALUE)))
                    .addGroup(datosExpLayout.createSequentialGroup()
                        .addGroup(datosExpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, datosExpLayout.createSequentialGroup()
                                .addGroup(datosExpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabelPrioridad, javax.swing.GroupLayout.PREFERRED_SIZE, 238, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jlabelID, javax.swing.GroupLayout.PREFERRED_SIZE, 238, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, datosExpLayout.createSequentialGroup()
                                .addGroup(datosExpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabelDNI, javax.swing.GroupLayout.PREFERRED_SIZE, 225, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabelNombres, javax.swing.GroupLayout.PREFERRED_SIZE, 225, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(31, 31, 31)))
                        .addGroup(datosExpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabelEmail, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabelAsunto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabelDocRef, javax.swing.GroupLayout.DEFAULT_SIZE, 297, Short.MAX_VALUE)
                            .addGroup(datosExpLayout.createSequentialGroup()
                                .addComponent(jLabelTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jButton2))))
                    .addComponent(jLabelDependencia, javax.swing.GroupLayout.PREFERRED_SIZE, 297, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(20, Short.MAX_VALUE))
        );
        datosExpLayout.setVerticalGroup(
            datosExpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(datosExpLayout.createSequentialGroup()
                .addGap(13, 13, 13)
                .addGroup(datosExpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jlabelID)
                    .addComponent(jLabelTelefono)
                    .addComponent(jButton2))
                .addGap(0, 0, 0)
                .addGroup(datosExpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabelPrioridad)
                    .addComponent(jLabelEmail))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(datosExpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabelNombres)
                    .addComponent(jLabelAsunto, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(datosExpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabelDNI)
                    .addComponent(jLabelDocRef))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabelDependencia)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(datosExpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(datosExpLayout.createSequentialGroup()
                        .addComponent(jToggleButton1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(listoButtom)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, datosExpLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 15, Short.MAX_VALUE)
                        .addComponent(cambiarDep)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(textDep, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20, 20, 20))))
        );

        jButton1.setText("Ver detalles");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jPanel4.setBackground(new java.awt.Color(0, 0, 0));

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

        expTerminados.setForeground(new java.awt.Color(255, 255, 255));
        expTerminados.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/terminados.png"))); // NOI18N
        expTerminados.setText("Expedientes Terminados");
        expTerminados.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                expTerminadosMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                expTerminadosMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                expTerminadosMouseExited(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, 159, Short.MAX_VALUE)
                .addContainerGap())
            .addComponent(expTerminados, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(volver, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(44, 44, 44)
                .addComponent(jLabel11)
                .addGap(61, 61, 61)
                .addComponent(expTerminados, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(volver, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setText("EXPEDIENTES EN CURSO");

        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setText("Ordenar por:");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 16, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(datosExp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 760, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(24, 24, 24))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jButton1)
                        .addGap(39, 39, 39))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(44, 44, 44))))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel1)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(datosExp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(22, 23, Short.MAX_VALUE))
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(50, Short.MAX_VALUE)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(50, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(50, Short.MAX_VALUE)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 492, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(50, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        int selectedRow = jTable1.getSelectedRow();
        if (selectedRow != -1) {
            
            // Obtener el ID del expediente seleccionado
            String selectedId = (String) jTable1.getValueAt(selectedRow, 0);

            // Buscar el expediente en la cola
            Expediente selectedExpediente = null;
            for (Expediente expediente : colaExpedientes) {
                if (expediente.getId().equals(selectedId)) {
                    selectedExpediente = expediente;
                    break;
                }
            }

            if (selectedExpediente != null) {
                // Mostrar los datos del expediente en el panel de detalles
                datosExp.setVisible(true);
                jlabelID.setText("Identificador: " +selectedExpediente.getId());
                jLabelAsunto.setText("Asunto: " + selectedExpediente.getAsunto());
                jLabelDNI.setText("DNI: " + selectedExpediente.getDni());
                jLabelDependencia.setText("Dependencia: " + selectedExpediente.getDependencia());
                jLabelDocRef.setText("Documento referencial: " + selectedExpediente.getDocumentoReferencia());
                jLabelEmail.setText("E-mail: " + selectedExpediente.getEmail());
                jLabelNombres.setText("Nombres: " + selectedExpediente.getNombre());
                jLabelPrioridad.setText("Prioridad: " + selectedExpediente.getPrioridad());
                jLabelTelefono.setText("Telefono: " + selectedExpediente.getTelefono());
            } else {
                // Mostrar un mensaje de error si no se encuentra el expediente
                JOptionPane.showMessageDialog(ventana(), "Expediente no encontrado", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            // Mostrar un mensaje de error si no se ha seleccionado ninguna fila
            JOptionPane.showMessageDialog(ventana(), "Seleccione un expediente de la tabla", "Error", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_jButton1ActionPerformed

    private void textDepActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_textDepActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_textDepActionPerformed

    private void listoButtomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_listoButtomActionPerformed
        // TODO add your handling code here:
        // Reemplazado por derivarSeleccionado(): la dependencia se elige en una lista desplegable
        cambiarDep.setVisible(false);
        textDep.setVisible(false);
        listoButtom.setVisible(false);
    }//GEN-LAST:event_listoButtomActionPerformed

    private void jToggleButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton1ActionPerformed
        derivarSeleccionado();
    }//GEN-LAST:event_jToggleButton1ActionPerformed

    private void volverMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_volverMouseClicked
        if (host != null) {
            host.mostrarMenu();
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

    private void expTerminadosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_expTerminadosMouseClicked
        // TODO add your handling code here:
        if (host != null) {
            host.mostrarTerminados();
            return;
        }
        ExpedientesTerminados expedientesTerminados = new ExpedientesTerminados(colaExpedientes, pilaTerminados, listaDependencias);
        expedientesTerminados.setVisible(true); 
        this.dispose();
    }//GEN-LAST:event_expTerminadosMouseClicked

    private void expTerminadosMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_expTerminadosMouseEntered
        // TODO add your handling code here:
        Estilo.hover(expTerminados, true);
    }//GEN-LAST:event_expTerminadosMouseEntered

    private void expTerminadosMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_expTerminadosMouseExited
        // TODO add your handling code here:
        Estilo.hover(expTerminados, false);
    }//GEN-LAST:event_expTerminadosMouseExited

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        Expediente exp = expedienteSeleccionado();
        if (exp == null) {
            return;
        }
        int response = JOptionPane.showConfirmDialog(ventana(), "¿Está seguro de querer finalizar el trámite?",
                "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (response != JOptionPane.YES_OPTION) {
            return;
        }
        String docs = JOptionPane.showInputDialog(ventana(),
                "Documentos resultantes del trámite (separados por coma):");
        if (docs == null) {
            return; // cancelado: el tramite sigue en curso
        }
        docs = docs.trim().isEmpty() ? "Sin documentos" : docs.trim();

        // Se quita de la cola sin tocar la prioridad de los demas expedientes
        final String id = exp.getId();
        Expediente finalizado = colaExpedientes.extraer(x -> x.getId().equals(id));
        if (finalizado == null) {
            JOptionPane.showMessageDialog(ventana(), "Expediente no encontrado", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        finalizado.finalizar(docs); // conserva la fecha de inicio y registra la de fin
        pilaTerminados.push(finalizado);
        actualizarTabla();
        aviso("Expediente " + id + " finalizado. Ya está en «Expedientes terminados».", true);
        datosExp.setVisible(false);
        textDep.setVisible(false);
        listoButtom.setVisible(false);
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        // Columnas de la tabla: 0 ID, 1 Prioridad, 2 Fecha, 3 Dependencia
        int[] columna = {1, 0, 2, 3};
        int elegida = columna[Math.max(0, jComboBox1.getSelectedIndex())];
        javax.swing.table.TableRowSorter<javax.swing.table.TableModel> sorter
                = new javax.swing.table.TableRowSorter<>(jTable1.getModel());
        sorter.setComparator(1, (a, b) -> Integer.compare((Integer) a, (Integer) b));
        sorter.setComparator(2, (a, b) -> {
            try {
                java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
                return f.parse(a.toString()).compareTo(f.parse(b.toString()));
            } catch (java.text.ParseException ex) {
                return 0;
            }
        });
        java.util.List<javax.swing.RowSorter.SortKey> claves = new java.util.ArrayList<>();
        claves.add(new javax.swing.RowSorter.SortKey(elegida, javax.swing.SortOrder.ASCENDING));
        if (elegida != 2) { // desempate por antiguedad
            claves.add(new javax.swing.RowSorter.SortKey(2, javax.swing.SortOrder.ASCENDING));
        }
        sorter.setSortKeys(claves);
        jTable1.setRowSorter(sorter);
    }//GEN-LAST:event_jComboBox1ActionPerformed

    /**
     * @param args the command line arguments
     */
    public ColaPrioridad<Expediente> getColaExpedientes() {
        return colaExpedientes;        
    }
    
    public void actualizarTabla() {
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0); // Limpiar la tabla antes de actualizar

        // Iterar sobre la cola de expedientes sin desencolar
        for (Expediente expediente : colaExpedientes) {
            // Obtener los datos del expediente
            String id = expediente.getId();
            int prioridad = expediente.getPrioridad();
            Date fecha = expediente.getFechaRegistro();
            String dependencia = expediente.getDependencia();

            // Agregar una nueva fila al modelo de la tabla
            model.addRow(new Object[]{id, prioridad, Fechas.formatoCorto(fecha), dependencia});
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel cambiarDep;
    private javax.swing.JPanel datosExp;
    private javax.swing.JLabel expTerminados;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabelAsunto;
    private javax.swing.JLabel jLabelDNI;
    private javax.swing.JLabel jLabelDependencia;
    private javax.swing.JLabel jLabelDocRef;
    private javax.swing.JLabel jLabelEmail;
    private javax.swing.JLabel jLabelNombres;
    private javax.swing.JLabel jLabelPrioridad;
    private javax.swing.JLabel jLabelTelefono;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSpinner jSpinner1;
    private javax.swing.JTable jTable1;
    private javax.swing.JToggleButton jToggleButton1;
    private javax.swing.JLabel jlabelID;
    private javax.swing.JButton listoButtom;
    private javax.swing.JTextField textDep;
    private javax.swing.JLabel volver;
    // End of variables declaration//GEN-END:variables
}
