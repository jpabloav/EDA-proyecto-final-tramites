package modelo;

import java.util.ArrayList;
import java.util.List;
import TDA.*;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class Administrador{
    private String usuario;
    private String contrasena;
    private static final String CREDENCIALES_FILE = "credenciales.txt";
    private Lista<Dependencia> dependencias;
    private Lista<Expediente> listaDependencia1;
    private Lista<Expediente> listaDependencia2;
    private Lista<Expediente> listaDependencia3;
    private Lista<Expediente> listaDependencia4;

    // Constructor
    public Administrador(String usuario, String contrasena) {
        this.usuario = usuario;
        this.contrasena = contrasena;
        this.dependencias = new Lista<>();
        this.listaDependencia1 = new Lista<>();
        this.listaDependencia2 = new Lista<>();
        this.listaDependencia3 = new Lista<>();
        this.listaDependencia4 = new Lista<>();
    }
    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public Lista<Dependencia> getDependencias() {
        return dependencias;
    }

    // Métodos para gestionar dependencias
    public void agregarDependencia(Dependencia dependencia) {
        dependencias.agregar(dependencia);
    }

    public void eliminarDependencia(Dependencia dependencia) {
        dependencias.eliminar(dependencia);
    }

    public Dependencia buscarDependencia(String nombre) {
        for (int i = 1; i <= dependencias.longitud(); i++) {
            Dependencia dependencia = dependencias.iesimo(i);
            if (dependencia.getNombre().equals(nombre)) {
                return dependencia;
            }
        }
        return null;
    }

    public boolean validarCredenciales(String usuario, String contrasena) {
        return this.usuario.equals(usuario) && this.contrasena.equals(contrasena);
    }

    public void asignarExpediente(Expediente expediente, String nombreDependencia) {
        Dependencia dependencia = buscarDependencia(nombreDependencia);
        if (dependencia != null) {
            switch (nombreDependencia) {
                case "Dependencia 1":
                    listaDependencia1.agregar(expediente);
                    break;
                case "Dependencia 2":
                    listaDependencia2.agregar(expediente);
                    break;
                case "Dependencia 3":
                    listaDependencia3.agregar(expediente);
                    break;
                case "Dependencia 4":
                    listaDependencia4.agregar(expediente);
                    break;
                default:
                    System.out.println("Dependencia no encontrada.");
                    break;
            }
        } else {
            System.out.println("Dependencia no encontrada.");
        }
    }

    @Override
    public String toString() {
        return "Administrador{" +
                "usuario='" + usuario + '\'' +
                ", contrasena='" + contrasena + '\'' +
                ", dependencias=" + dependencias +
                '}';
    }
    public Administrador() {
        cargarCredenciales();
    }

   

    public void establecerCredenciales(String usuario, String contrasena) {
        this.usuario = usuario;
        this.contrasena = contrasena;
        guardarCredenciales();
    }

    private void guardarCredenciales() {
        try (FileWriter writer = new FileWriter(CREDENCIALES_FILE)) {
            writer.write(usuario + "\n" + contrasena);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void cargarCredenciales() {
        try (BufferedReader reader = new BufferedReader(new FileReader(CREDENCIALES_FILE))) {
            this.usuario = reader.readLine();
            this.contrasena = reader.readLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}