package modelo;

import java.util.Date;

public class Expediente {
    private String id;
    private int prioridad;
    private String nombre;
    private int dni;
    private String asunto;
    private String documentoReferencia;
    private int telefono;
    private String email;
    private Date fechaRegistro;
    private String dependencia;

    // Constructor principal
    public Expediente(String id, int prioridad, String nombre, int dni, String asunto,
            String documentoReferencia, int telefono, String email, Date fechaRegistro) {
        this.id = id;
        this.prioridad = prioridad;
        this.nombre = nombre;
        this.dni = dni;
        this.asunto = asunto;
        this.documentoReferencia = documentoReferencia;
        this.telefono = telefono;
        this.email = email;
        this.fechaRegistro = fechaRegistro;
        this.dependencia = "Sin dependencia"; // Inicializar con "sin dependencia"
    }

    // Getters y setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(int prioridad) {
        this.prioridad = prioridad;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getDni() {
        return dni;
    }

    public void setDni(int dni) {
        this.dni = dni;
    }

    public String getAsunto() {
        return asunto;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public String getDocumentoReferencia() {
        return documentoReferencia;
    }

    public void setDocumentoReferencia(String documentoReferencia) {
        this.documentoReferencia = documentoReferencia;
    }

    public int getTelefono() {
        return telefono;
    }

    public void setTelefono(int telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Date getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Date fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public String getDependencia() {
        return dependencia;
    }

    public void setDependencia(String dependencia) {
        this.dependencia = dependencia;
    }
}
