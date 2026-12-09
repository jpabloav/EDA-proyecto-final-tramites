package modelo;

import java.util.Date;

/**
 * Evento del seguimiento de un expediente: registro, paso entre dependencias
 * o finalizacion.
 */
public class Movimiento implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    private final Date fecha;
    private final String tipo;      // REGISTRO, DERIVACION, FINALIZACION
    private final String origen;
    private final String destino;
    private final String observacion;

    public Movimiento(Date fecha, String tipo, String origen, String destino, String observacion) {
        this.fecha = fecha;
        this.tipo = tipo;
        this.origen = origen;
        this.destino = destino;
        this.observacion = observacion;
    }

    public Date getFecha() { return fecha; }
    public String getTipo() { return tipo; }
    public String getOrigen() { return origen; }
    public String getDestino() { return destino; }
    public String getObservacion() { return observacion; }
}
