package modelo;

import TDA.Lista;
import java.util.Date;

public class Expediente implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    public static final String SIN_DEPENDENCIA = "Sin dependencia";

    private String id;
    private int prioridad;
    private String nombre;
    private String tipoInteresado;   // Trabajador ULima / Externo - Persona / Externo - Institucion
    private String dni;
    private String asunto;
    private String documentoReferencia;
    private String documentoAdjunto;   // ruta de la copia del archivo adjunto (puede ser null)
    private String telefono;
    private String email;
    private Date fechaRegistro;      // fecha y hora de inicio del tramite
    private Date fechaFin;           // fecha y hora de finalizacion (null si sigue en curso)
    private String documentosResultantes;
    private String dependencia;
    private final Lista<Movimiento> historial = new Lista<>();

    public Expediente(String id, int prioridad, String nombre, String tipoInteresado, String dni,
            String asunto, String documentoReferencia, String telefono, String email, Date fechaRegistro) {
        this.id = id;
        this.prioridad = prioridad;
        this.nombre = nombre;
        this.tipoInteresado = tipoInteresado;
        this.dni = dni;
        this.asunto = asunto;
        this.documentoReferencia = documentoReferencia;
        this.telefono = telefono;
        this.email = email;
        this.fechaRegistro = fechaRegistro;
        this.dependencia = SIN_DEPENDENCIA;
        historial.agregar(new Movimiento(fechaRegistro, "REGISTRO", "-", SIN_DEPENDENCIA,
                "Expediente registrado"));
    }

    /** Deriva el expediente a otra dependencia y deja constancia en el historial. */
    public void derivarA(String destino, String observacion) {
        historial.agregar(new Movimiento(new Date(), "DERIVACION", dependencia, destino, observacion));
        this.dependencia = destino;
    }

    /** Marca el expediente como finalizado (conserva la fecha de inicio). */
    public void finalizar(String documentosResultantes) {
        this.fechaFin = new Date();
        this.documentosResultantes = documentosResultantes;
        historial.agregar(new Movimiento(fechaFin, "FINALIZACION", dependencia, dependencia,
                "Documentos resultantes: " + documentosResultantes));
    }

    /** Dias sin movimiento a partir de los cuales un expediente en curso genera alerta. */
    public static final int UMBRAL_DIAS_SIN_MOVIMIENTO = 3;

    public Date ultimoMovimiento() {
        return historial.iesimo(historial.longitud()).getFecha();
    }

    /**
     * Debe alertarse si nunca fue derivado a una dependencia, o si lleva mas
     * de UMBRAL_DIAS_SIN_MOVIMIENTO dias sin movimientos.
     */
    public boolean requiereAlerta(Date ahora) {
        if (fechaFin != null) {
            return false;
        }
        long limite = UMBRAL_DIAS_SIN_MOVIMIENTO * 24L * 3600L * 1000L;
        return !estaAtendido() || ahora.getTime() - ultimoMovimiento().getTime() > limite;
    }

    public boolean estaAtendido() {
        return !SIN_DEPENDENCIA.equals(dependencia);
    }

    public Lista<Movimiento> getHistorial() { return historial; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public int getPrioridad() { return prioridad; }
    public void setPrioridad(int prioridad) { this.prioridad = prioridad; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTipoInteresado() { return tipoInteresado; }
    public void setTipoInteresado(String tipoInteresado) { this.tipoInteresado = tipoInteresado; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getAsunto() { return asunto; }
    public void setAsunto(String asunto) { this.asunto = asunto; }
    public String getDocumentoReferencia() { return documentoReferencia; }
    public void setDocumentoReferencia(String d) { this.documentoReferencia = d; }
    public String getDocumentoAdjunto() { return documentoAdjunto; }
    public void setDocumentoAdjunto(String ruta) { this.documentoAdjunto = ruta; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Date getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(Date fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    public Date getFechaFin() { return fechaFin; }
    public String getDocumentosResultantes() { return documentosResultantes; }
    public String getDependencia() { return dependencia; }
    public void setDependencia(String dependencia) { this.dependencia = dependencia; }

    /**
     * Siguiente ID correlativo del anio: EXP-2026-0001, EXP-2026-0002, ...
     * Se calcula a partir de los expedientes existentes (en curso y terminados),
     * por lo que no se repite aunque se cierre el programa.
     */
    @SafeVarargs
    public static String generarId(int anio, Iterable<Expediente>... fuentes) {
        String prefijo = "EXP-" + anio + "-";
        int mayor = 0;
        for (Iterable<Expediente> fuente : fuentes) {
            for (Expediente e : fuente) {
                String id = e.getId();
                if (id != null && id.startsWith(prefijo) && id.substring(prefijo.length()).matches("[0-9]+")) {
                    mayor = Math.max(mayor, Integer.parseInt(id.substring(prefijo.length())));
                }
            }
        }
        return prefijo + String.format("%04d", mayor + 1);
    }
}
