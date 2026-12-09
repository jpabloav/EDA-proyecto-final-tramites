package vista;

import TDAPrioridad.ColaPrioridad;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import modelo.Expediente;
import modelo.Fechas;

/**
 * Alertas automaticas: lista los expedientes no atendidos (en cola y aun sin
 * dependencia asignada) ordenados por prioridad y, a igual prioridad, por
 * antiguedad. La cola de prioridad ya mantiene ese orden. La tabla se
 * refresca sola cada pocos segundos.
 */
public class AlertasFrame extends JFrame {
    private final ColaPrioridad<Expediente> cola;
    private final DefaultTableModel modelo;
    private final JLabel resumen = new JLabel();
    private final Timer refresco;

    public AlertasFrame(ColaPrioridad<Expediente> cola) {
        super("Alertas: expedientes no atendidos");
        this.cola = cola;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        modelo = new DefaultTableModel(new String[]{"Prioridad", "ID", "Interesado", "Asunto",
            "Fecha de inicio", "Sin movimiento hace"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabla = new JTable(modelo);
        resumen.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setLayout(new BorderLayout());
        add(resumen, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        setSize(800, 320);
        setLocationRelativeTo(null);

        actualizar();
        refresco = new Timer(5000, e -> actualizar());
        refresco.start();
    }

    /** Cantidad de expedientes no atendidos en la cola. */
    public static int contarPendientes(ColaPrioridad<Expediente> cola) {
        int n = 0;
        for (Expediente e : cola) {
            if (e.requiereAlerta(new java.util.Date())) {
                n++;
            }
        }
        return n;
    }

    public final void actualizar() {
        modelo.setRowCount(0);
        int n = 0;
        for (Expediente e : cola) { // orden: prioridad y luego llegada (antiguedad)
            if (e.requiereAlerta(new java.util.Date())) {
                n++;
                modelo.addRow(new Object[]{e.getPrioridad(), e.getId(), e.getNombre(), e.getAsunto(),
                    Fechas.formato(e.getFechaRegistro()), Fechas.antiguedad(e.ultimoMovimiento())});
            }
        }
        resumen.setText(n == 0 ? "No hay expedientes pendientes de atencion."
                : "Hay " + n + " expediente(s) sin atender: sin dependencia asignada o con mas de "
                + Expediente.UMBRAL_DIAS_SIN_MOVIMIENTO + " dias sin movimiento.");
    }

    @Override
    public void dispose() {
        refresco.stop();
        super.dispose();
    }
}
