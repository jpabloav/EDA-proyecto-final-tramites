package modelo;

import TDA.Lista;
import TDA.Pila;
import TDAPrioridad.ColaPrioridad;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * Estado compartido de la aplicacion: se crea una sola vez, sobrevive al
 * Log Out y se guarda en disco (datos.bin) al cerrar sesion o salir.
 */
public final class Sistema {
    private static final File ARCHIVO = new File("datos.bin");
    private static ColaPrioridad<Expediente> cola = new ColaPrioridad<>();
    private static Pila<Expediente> terminados = new Pila<>();
    private static Lista<String> dependencias = new Lista<>();

    static {
        cargar();
        Runtime.getRuntime().addShutdownHook(new Thread(Sistema::guardar));
    }

    private Sistema() {
    }

    public static ColaPrioridad<Expediente> getCola() { return cola; }
    public static Pila<Expediente> getTerminados() { return terminados; }
    public static Lista<String> getDependencias() { return dependencias; }

    @SuppressWarnings("unchecked")
    private static void cargar() {
        if (!ARCHIVO.exists()) {
            return;
        }
        try (FileInputStream fis = new FileInputStream(ARCHIVO);
                ObjectInputStream in = new ObjectInputStream(fis)) {
            cola = (ColaPrioridad<Expediente>) in.readObject();
            terminados = (Pila<Expediente>) in.readObject();
            dependencias = (Lista<String>) in.readObject();
        } catch (Exception e) {
            System.err.println("No se pudieron cargar los datos guardados: " + e);
            // Se conserva el archivo ilegible como copia para no sobrescribirlo al salir
            File copia = new File(ARCHIVO.getPath() + ".bak");
            try {
                java.nio.file.Files.move(ARCHIVO.toPath(), copia.toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                System.err.println("El archivo se guardo como " + copia.getName());
            } catch (java.io.IOException ex) {
                System.err.println("No se pudo respaldar el archivo: " + ex);
            }
            cola = new ColaPrioridad<>();
            terminados = new Pila<>();
            dependencias = new Lista<>();
        }
    }

    public static synchronized void guardar() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(ARCHIVO))) {
            out.writeObject(cola);
            out.writeObject(terminados);
            out.writeObject(dependencias);
        } catch (Exception e) {
            System.err.println("No se pudieron guardar los datos: " + e);
        }
    }
}
