package modelo;

/**
 * Validaciones de los datos de un expediente. Cada metodo devuelve el mensaje
 * de error o null si el valor es valido, para poder marcar el campo exacto.
 */
public final class Validacion {
    private Validacion() {
    }

    public static String id(String v) {
        return v.isEmpty() ? "El identificador es obligatorio." : null;
    }

    public static String prioridad(String v) {
        return v.matches("[0-9]{1,6}") && Integer.parseInt(v) >= 1 ? null
                : "Elige una prioridad de la lista (1 = más urgente).";
    }

    public static String nombre(String v) {
        return v.isEmpty() ? "El nombre del interesado es obligatorio." : null;
    }

    public static String dni(String v) {
        return v.matches("[0-9]{8}|[0-9]{11}") ? null : "El DNI debe tener 8 dígitos (o 11 si es el RUC de una institución).";
    }

    public static String telefono(String v) {
        return v.matches("[0-9]{7,9}") ? null : "El teléfono debe tener entre 7 y 9 dígitos.";
    }

    public static String email(String v) {
        return v.matches("[^@ ]+@[^@ ]+[.][^@ ]+") ? null : "El correo electrónico no tiene un formato válido (ej. nombre@correo.com).";
    }

    public static String asunto(String v) {
        return v.isEmpty() ? "El asunto es obligatorio." : null;
    }

    public static String documento(String v) {
        return null; // opcional
    }

    /** Devuelve el primer error encontrado, o null si todo es valido. */
    public static String validarExpediente(String id, String prioridad, String nombre, String dni,
            String telefono, String email, String asunto, String documentoReferencia) {
        String[] errores = {id(id), prioridad(prioridad), nombre(nombre), dni(dni), telefono(telefono),
            email(email), asunto(asunto), documento(documentoReferencia)};
        for (String e : errores) {
            if (e != null) {
                return e;
            }
        }
        return null;
    }
}
