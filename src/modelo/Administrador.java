package modelo;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Usuario administrador. Las credenciales se guardan en credenciales.txt
 * (usuario en la primera linea y hash SHA-256 de la contrasena en la segunda).
 * Si el archivo no existe se crean las credenciales por defecto admin / 123.
 */
public class Administrador {
    public static final String USUARIO_POR_DEFECTO = "admin";
    public static final String CONTRASENA_POR_DEFECTO = "123";

    private final String archivo;
    private String usuario;
    private String hashContrasena;

    public Administrador() {
        this("credenciales.txt");
    }

    public Administrador(String archivo) {
        this.archivo = archivo;
        if (!cargarCredenciales()) {
            this.usuario = USUARIO_POR_DEFECTO;
            this.hashContrasena = hash(CONTRASENA_POR_DEFECTO);
            guardarCredenciales();
        }
    }

    public String getUsuario() {
        return usuario;
    }

    public boolean validarCredenciales(String usuario, String contrasena) {
        return usuario != null && contrasena != null
                && this.usuario.equals(usuario) && this.hashContrasena.equals(hash(contrasena));
    }

    public void establecerCredenciales(String usuario, String contrasena) {
        this.usuario = usuario;
        this.hashContrasena = hash(contrasena);
        guardarCredenciales();
    }

    private void guardarCredenciales() {
        try (FileWriter writer = new FileWriter(archivo, StandardCharsets.UTF_8)) {
            writer.write(usuario + "\n" + hashContrasena);
        } catch (IOException e) {
            System.err.println("No se pudieron guardar las credenciales: " + e.getMessage());
        }
    }

    private boolean cargarCredenciales() {
        try (BufferedReader reader = new BufferedReader(new FileReader(archivo, StandardCharsets.UTF_8))) {
            String u = reader.readLine();
            String c = reader.readLine();
            if (u == null || u.isEmpty() || c == null || c.isEmpty()) {
                return false;
            }
            this.usuario = u;
            if (c.matches("[0-9a-f]{64}")) {
                this.hashContrasena = c;
            } else { // archivo antiguo con la contrasena en texto plano: se migra a hash
                this.hashContrasena = hash(c);
                guardarCredenciales();
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static String hash(String texto) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public String toString() {
        return "Administrador{usuario='" + usuario + "'}";
    }
}
