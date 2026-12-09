package vista;

import TDA.Lista;
import TDA.Pila;
import TDAPrioridad.ColaPrioridad;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import modelo.Expediente;

/** Gestion de dependencias universitarias: agregar, eliminar y ver cuantos expedientes tiene cada una. */
public class DependenciasFrame extends JFrame {
    private final ColaPrioridad<Expediente> cola;
    private final Pila<Expediente> pila;
    private final Lista<String> dependencias;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final JTextField campoNombre = new JTextField(18);

    public DependenciasFrame(ColaPrioridad<Expediente> cola, Pila<Expediente> pila,
            Lista<String> dependencias) {
        super("Gestion de dependencias");
        this.cola = cola;
        this.pila = pila;
        this.dependencias = dependencias;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        modelo = new DefaultTableModel(new String[]{"Dependencia", "En curso", "Finalizados"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(modelo);

        JButton agregar = new JButton("Agregar");
        agregar.addActionListener(e -> agregar());
        JButton eliminar = new JButton("Eliminar seleccionada");
        eliminar.addActionListener(e -> eliminar());

        JPanel abajo = new JPanel(new FlowLayout());
        abajo.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        abajo.add(campoNombre);
        abajo.add(agregar);
        abajo.add(eliminar);

        getRootPane().setDefaultButton(agregar); // Enter agrega la dependencia
        campoNombre.setToolTipText("Nombre de la nueva dependencia");
        tabla.putClientProperty("mensajeVacio", "No hay dependencias.");
        setLayout(new BorderLayout());
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(abajo, BorderLayout.SOUTH);
        setSize(560, 340);
        setLocationRelativeTo(null);
        Estilo.aplicarVentana(this);
        actualizar();
    }

    private void actualizar() {
        modelo.setRowCount(0);
        for (int i = 1; i <= dependencias.longitud(); i++) {
            String dep = dependencias.iesimo(i);
            int enCurso = 0, finalizados = 0;
            for (Expediente e : cola) {
                if (dep.equals(e.getDependencia())) {
                    enCurso++;
                }
            }
            for (Expediente e : pila) {
                if (dep.equals(e.getDependencia())) {
                    finalizados++;
                }
            }
            modelo.addRow(new Object[]{dep, enCurso, finalizados});
        }
    }

    private void agregar() {
        String nombre = campoNombre.getText().trim();
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe el nombre de la dependencia.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        for (int i = 1; i <= dependencias.longitud(); i++) {
            if (dependencias.iesimo(i).equalsIgnoreCase(nombre)) {
                JOptionPane.showMessageDialog(this, "La dependencia ya existe en la lista.", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        dependencias.agregar(nombre);
        campoNombre.setText("");
        actualizar();
    }

    private void eliminar() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona una dependencia.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String dep = (String) modelo.getValueAt(fila, 0);
        if (Expediente.SIN_DEPENDENCIA.equals(dep)) {
            JOptionPane.showMessageDialog(this, "\"" + dep + "\" es la dependencia inicial y no se puede eliminar.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if ((int) modelo.getValueAt(fila, 1) > 0 || (int) modelo.getValueAt(fila, 2) > 0) {
            JOptionPane.showMessageDialog(this, "No se puede eliminar: tiene expedientes asociados.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        dependencias.eliminar(dep);
        actualizar();
    }
}
