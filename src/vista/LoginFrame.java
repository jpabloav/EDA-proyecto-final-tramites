package vista;
import TDA.*;
import TDAPrioridad.*;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import modelo.*;

public class LoginFrame extends javax.swing.JFrame {
    private Administrador administrador;

    public LoginFrame() {
        initComponents();
        //centrar
        setTitle("Iniciar sesión - Sistema de Trámite Documentario");
        setIconImages(Estilo.imagenesLogo());
        redisenar();
        this.setLocationRelativeTo(null);
        getRootPane().setDefaultButton(jButton1); // Enter inicia sesion
        jTextField1.setToolTipText("Usuario del administrador");
        jPasswordField1.setToolTipText("Contraseña (presiona Enter para ingresar)");
        jButton2.setToolTipText("Cambiar el usuario y la contraseña del administrador");
        SwingUtilities.invokeLater(() -> jTextField1.requestFocusInWindow());
        administrador = new Administrador(); // lee credenciales.txt (crea admin / 123 si no existe)
    }
    /** Distribucion compacta: formulario a la izquierda, foto a la derecha, sin margenes alrededor. */
    private void redisenar() {
        final java.awt.Color fondo = Estilo.LATERAL;
        final String fuente = Estilo.FUENTE;
        jLabel6.setText("");
        jLabel6.setIcon(new Estilo.ImagenHD("/icon/ulima_logo_blanco.png", 190, 160, false)); // logo oficial con su tipografia
        jLabel5.setVisible(false); // el nombre ya esta en el logo
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("UNIVERSIDAD DE LIMA");
        jLabel5.setFont(new java.awt.Font(fuente, java.awt.Font.BOLD, 15));
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Iniciar sesión");
        jLabel3.setFont(new java.awt.Font(fuente, java.awt.Font.BOLD, 24));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("Usuario");
        jLabel2.setText("Contraseña");
        for (javax.swing.JLabel l : new javax.swing.JLabel[]{jLabel7, jLabel2}) {
            l.setFont(new java.awt.Font(fuente, java.awt.Font.PLAIN, 13));
            l.setForeground(new java.awt.Color(210, 210, 210));
        }
        for (javax.swing.JTextField f : new javax.swing.JTextField[]{jTextField1, jPasswordField1}) {
            f.setFont(new java.awt.Font(fuente, java.awt.Font.PLAIN, 15));
            f.setBackground(new java.awt.Color(80, 80, 80));
            f.setForeground(java.awt.Color.WHITE);
            f.setCaretColor(java.awt.Color.WHITE);
            ponerBorde(f, new java.awt.Color(130, 130, 130));
            f.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) {
                    ponerBorde(f, Estilo.ACENTO);
                }

                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    ponerBorde(f, new java.awt.Color(130, 130, 130));
                }
            });
        }
        jButton1.setText("Iniciar sesión");
        plano(jButton1, Estilo.ACENTO, new java.awt.Color(225, 105, 20), java.awt.Color.WHITE, java.awt.Font.BOLD, 15);
        jButton1.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        plano(jButton2, fondo, fondo, new java.awt.Color(190, 190, 190), java.awt.Font.PLAIN, 13);
        jButton2.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10));
        jButton2.setForeground(new java.awt.Color(190, 190, 190));

        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.GridBagLayout());
        form.setBackground(fondo);
        form.setBorder(javax.swing.BorderFactory.createEmptyBorder(26, 30, 22, 30));
        java.awt.GridBagConstraints c = new java.awt.GridBagConstraints();
        c.gridx = 0;
        c.fill = java.awt.GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        java.awt.Component[] filas = {jLabel6, jLabel5, jLabel3, jLabel7, jTextField1, jLabel2, jPasswordField1, jButton1, jButton2};
        int[] antes = {0, 6, 20, 22, 4, 12, 4, 26, 12};
        for (int i = 0; i < filas.length; i++) {
            c.gridy = i;
            c.insets = new java.awt.Insets(antes[i], 0, 0, 0);
            if (filas[i] instanceof javax.swing.JTextField) {
                c.ipady = 8;
            } else {
                c.ipady = 0;
            }
            form.add(filas[i], c);
        }
        c.gridy = filas.length;
        c.weighty = 1;
        form.add(javax.swing.Box.createVerticalGlue(), c);
        form.setPreferredSize(new java.awt.Dimension(320, 560));

        jLabel4.setIcon(new Estilo.ImagenHD("/icon/campus_login.jpg", 600, 560, true));

        jPanel1.removeAll();
        jPanel1.setLayout(new java.awt.BorderLayout());
        jPanel1.add(form, java.awt.BorderLayout.WEST);
        jPanel1.add(jLabel4, java.awt.BorderLayout.CENTER);
        getContentPane().removeAll();
        getContentPane().setLayout(new java.awt.BorderLayout());
        getContentPane().add(jPanel1, java.awt.BorderLayout.CENTER);
        setResizable(false);
        pack();
    }

    private static void ponerBorde(javax.swing.JComponent f, java.awt.Color color) {
        f.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(color, 1),
                javax.swing.BorderFactory.createEmptyBorder(2, 8, 2, 8)));
    }

    private static void plano(javax.swing.JButton b, java.awt.Color normal, java.awt.Color encima, java.awt.Color texto,
            int estilo, int tam) {
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFocusPainted(false);
        b.setBackground(normal);
        b.setForeground(texto);
        b.setFont(new java.awt.Font(Estilo.FUENTE, estilo, tam));
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setBackground(encima);
                if (normal.equals(Estilo.LATERAL)) {
                    b.setForeground(java.awt.Color.WHITE);
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBackground(normal);
                b.setForeground(texto);
            }
        });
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
        jLabel3 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jPasswordField1 = new javax.swing.JPasswordField();
        jLabel2 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(51, 51, 51));

        jLabel3.setBackground(new java.awt.Color(255, 255, 255));
        jLabel3.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Iniciar Sesion");

        jTextField1.setBackground(new java.awt.Color(102, 102, 102));
        jTextField1.setForeground(new java.awt.Color(255, 255, 255));
        jTextField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField1ActionPerformed(evt);
            }
        });

        jPasswordField1.setBackground(new java.awt.Color(102, 102, 102));
        jPasswordField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jPasswordField1ActionPerformed(evt);
            }
        });

        jLabel2.setBackground(new java.awt.Color(255, 255, 255));
        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Contraseña");

        jButton1.setBackground(new java.awt.Color(102, 102, 102));
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Iniciar Sesion");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setBackground(new java.awt.Color(102, 102, 102));
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("Cambiar credenciales");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/campus-ulima.jpg"))); // NOI18N

        jLabel5.setBackground(new java.awt.Color(255, 255, 255));
        jLabel5.setFont(new java.awt.Font("Times New Roman", 0, 22)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("UNIVERSIDAD DE LIMA");

        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Universidad_de_Lima_logo.png"))); // NOI18N
        jLabel6.setText("jLabel6");

        jLabel7.setBackground(new java.awt.Color(255, 255, 255));
        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Usuario");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(21, 21, 21)
                                .addComponent(jButton2))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(98, 98, 98)
                                .addComponent(jButton1))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(24, 24, 24)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel5)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(jTextField1, javax.swing.GroupLayout.DEFAULT_SIZE, 219, Short.MAX_VALUE)
                                        .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jPasswordField1)
                                        .addComponent(jLabel7, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                        .addGap(31, 31, 31))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(86, 86, 86))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addGap(87, 87, 87)))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 541, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel6)
                .addGap(18, 18, 18)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel3)
                .addGap(29, 29, 29)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPasswordField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(jButton1)
                .addGap(27, 27, 27)
                .addComponent(jButton2)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jLabel4)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(65, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 807, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(65, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(35, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(35, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        String usuario = jTextField1.getText();
        String contrasena = new String(jPasswordField1.getPassword()); 

    if (administrador.validarCredenciales(usuario, contrasena)) {

        // El estado (cola, terminados y dependencias) es unico y sobrevive al Log Out
        ColaPrioridad<Expediente> colaExpedientes = Sistema.getCola();
        Pila<Expediente> pilaTerminados = Sistema.getTerminados();
        Lista<String> listaDependencias = Sistema.getDependencias();

        // Abrir el nuevo frame VistaAdmin
        VistaAdmin vistaAdmin = new VistaAdmin(administrador, colaExpedientes, listaDependencias, pilaTerminados);
        vistaAdmin.setVisible(true);
        
        // Cerrar el frame de login
        this.dispose();
    } else {
        JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.", "No se pudo iniciar sesión",
                JOptionPane.WARNING_MESSAGE);
        jPasswordField1.setText("");
        jPasswordField1.requestFocusInWindow();
    }
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
          
        // Para cambiar las credenciales hay que identificarse con las actuales
        JTextField campoUsuario = new JTextField();
        JPasswordField campoClave = new JPasswordField();
        int ok = JOptionPane.showConfirmDialog(this,
                new Object[]{"Usuario actual:", campoUsuario, "Contraseña actual:", campoClave},
                "Verificar identidad", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) {
            return;
        }
        if (!administrador.validarCredenciales(campoUsuario.getText(), new String(campoClave.getPassword()))) {
            JOptionPane.showMessageDialog(this, "Usuario o contraseña actuales incorrectos.");
            return;
        }
        JTextField nuevoUsuario = new JTextField();
        JPasswordField nuevaClave = new JPasswordField();
        ok = JOptionPane.showConfirmDialog(this,
                new Object[]{"Nuevo usuario:", nuevoUsuario, "Nueva contraseña:", nuevaClave},
                "Nuevas credenciales", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) {
            return;
        }
        String u = nuevoUsuario.getText().trim();
        String c = new String(nuevaClave.getPassword());
        if (u.isEmpty() || c.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Usuario o contraseña no pueden estar vacíos.");
            return;
        }
        administrador.establecerCredenciales(u, c);
        JOptionPane.showMessageDialog(this, "Credenciales guardadas exitosamente.");
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jPasswordField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jPasswordField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jPasswordField1ActionPerformed

    /**
     * @param args the command line arguments
     */
public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new LoginFrame().setVisible(true);
            }
        });
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPasswordField jPasswordField1;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
}

