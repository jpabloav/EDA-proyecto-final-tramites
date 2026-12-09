package modelo;

/** Validaciones de los datos de un expediente. Devuelven el mensaje de error o null si todo es valido. */
public final class Validacion {
    private Validacion() {
    }

    public static String validarExpediente(String id, String prioridad, String nombre, String dni,
            String telefono, String email, String asunto, String documentoReferencia) {
        if (id.isEmpty()) {
            return "El identificador es obligatorio.";
        }
        if (!prioridad.matches("[0-9]{1,6}") || Integer.parseInt(prioridad) < 1) {
            return "La prioridad debe ser un numero entero mayor o igual a 1 (1 = mas urgente).";
        }
        if (nombre.isEmpty()) {
            return "El nombre del interesado es obligatorio.";
        }
        if (!dni.matches("[0-9]{8}|[0-9]{11}")) {
            return "El DNI debe tener 8 digitos (o 11 si es el RUC de una institucion).";
        }
        if (!telefono.matches("[0-9]{7,9}")) {
            return "El telefono debe tener entre 7 y 9 digitos.";
        }
        if (!email.matches("[^@ ]+@[^@ ]+[.][^@ ]+")) {
            return "El correo electronico no tiene un formato valido.";
        }
        if (asunto.isEmpty()) {
            return "El asunto es obligatorio.";
        }
        if (documentoReferencia.isEmpty()) {
            return "El documento de referencia es obligatorio.";
        }
        return null;
    }
}
