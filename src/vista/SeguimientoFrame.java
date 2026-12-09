package vista;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import modelo.Expediente;
import modelo.Fechas;
import modelo.Movimiento;

/** Muestra los datos completos de un expediente y su historial de movimientos. */
public class SeguimientoFrame extends JFrame {

    public SeguimientoFrame(Expediente e) {
        super("Seguimiento del expediente " + e.getId());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        boolean terminado = e.getFechaFin() != null;
        JTextArea datos = new JTextArea(
                "Identificador: " + e.getId() + "\n"
                + "Estado: " + (terminado ? "Finalizado" : "En curso") + "\n"
                + "Prioridad: " + e.getPrioridad() + "\n"
                + "Interesado: " + e.getNombre() + " (" + e.getTipoInteresado() + ")\n"
                + "DNI/RUC: " + e.getDni() + "   Telefono: " + e.getTelefono()
                + "   E-mail: " + e.getEmail() + "\n"
                + "Asunto: " + e.getAsunto() + "\n"
                + "Documento de referencia: " + e.getDocumentoReferencia()
                + (e.getDocumentoAdjunto() == null ? "" : " (archivo: " + e.getDocumentoAdjunto() + ")") + "\n"
                + "Dependencia actual: " + e.getDependencia() + "\n"
                + "Inicio: " + Fechas.formato(e.getFechaRegistro()) + "\n"
                + "Fin: " + Fechas.formato(e.getFechaFin()) + "\n"
                + "Documentos resultantes: "
                + (terminado ? e.getDocumentosResultantes() : "(pendiente)"));
        datos.setEditable(false);
        datos.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        DefaultTableModel modelo = new DefaultTableModel(
                new String[]{"Fecha y hora", "Evento", "Origen", "Destino", "Observacion"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (int i = 1; i <= e.getHistorial().longitud(); i++) {
            Movimiento m = e.getHistorial().iesimo(i);
            modelo.addRow(new Object[]{Fechas.formato(m.getFecha()), m.getTipo(), m.getOrigen(),
                m.getDestino(), m.getObservacion()});
        }
        JTable tabla = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder("Historial de movimientos"));
        scroll.setPreferredSize(new java.awt.Dimension(720, 180));

        setLayout(new BorderLayout());
        add(datos, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        Estilo.aplicarVentana(this);
        pack();
        setLocationRelativeTo(null);
    }
}
