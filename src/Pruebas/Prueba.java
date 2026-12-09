package Pruebas;

import TDA.Lista;
import TDA.Pila;
import TDAPrioridad.ColaPrioridad;
import java.io.File;
import java.io.FileWriter;
import java.util.Date;
import modelo.*;

/** Pruebas de la logica sin interfaz. Ejecutar con: java -cp build/classes Pruebas.Prueba */
public class Prueba {
    private static int fallos = 0;

    private static void check(String nombre, boolean ok) {
        System.out.println((ok ? "OK    " : "FALLA ") + nombre);
        if (!ok) {
            fallos++;
        }
    }

    private static Expediente exp(String id, int prio) {
        return new Expediente(id, prio, "Ana", "Externo - Persona", "12345678", "Asunto", "Of-1",
                "987654321", "a@b.com", new Date());
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] args) throws Exception {
        // Cola de prioridad: orden y FIFO en empates
        ColaPrioridad<Expediente> cola = new ColaPrioridad<>();
        cola.encolar(exp("A", 3), 3);
        cola.encolar(exp("B", 1), 1);
        cola.encolar(exp("C", 3), 3);
        cola.encolar(exp("D", 2), 2);
        String orden = "";
        for (Expediente e : cola) orden += e.getId();
        check("orden por prioridad y llegada (BDAC)", orden.equals("BDAC"));

        // Quitar uno no altera la prioridad de los demas
        Expediente q = cola.extraer(x -> x.getId().equals("D"));
        cola.encolar(exp("E", 2), 2);
        orden = "";
        for (Expediente e : cola) orden += e.getId();
        check("extraer conserva prioridades (BEAC)", q != null && orden.equals("BEAC"));
        Expediente ultimo = cola.extraer(x -> x.getId().equals("C"));
        cola.encolar(exp("F", 5), 5);
        orden = "";
        for (Expediente e : cola) orden += e.getId();
        check("extraer el ultimo y encolar (BEAF)", ultimo != null && orden.equals("BEAF"));
        while (!cola.esVacia()) cola.desencolar();
        cola.encolar(exp("G", 1), 1);
        check("cola vuelve a funcionar tras vaciarse", cola.longitud() == 1);

        // Lista: eliminar el ultimo y agregar
        Lista<String> l = new Lista<>();
        l.agregar("a"); l.agregar("b"); l.agregar("c");
        l.eliminar("c"); l.agregar("d");
        check("lista: eliminar ultimo y agregar", l.longitud() == 3 && l.iesimo(3).equals("d"));
        Lista<String> uno = new Lista<>();
        uno.agregar("x"); uno.eliminar(1); uno.agregar("y");
        check("lista: eliminar unico y agregar", uno.longitud() == 1 && uno.iesimo(1).equals("y"));

        // Pila iterable
        Pila<Expediente> pila = new Pila<>();
        pila.push(exp("P1", 1)); pila.push(exp("P2", 1));
        String s = ""; for (Expediente e : pila) s += e.getId();
        check("pila iterable sin modificarse", s.equals("P2P1") && pila.longitud() == 2);

        // Seguimiento, inicio y fin
        Expediente e = exp("S1", 1);
        check("historial inicial", e.getHistorial().longitud() == 1 && !e.estaAtendido());
        Date inicio = e.getFechaRegistro();
        e.derivarA("Dependencia 1", "revision");
        e.derivarA("Dependencia 2", "firma");
        e.finalizar("Resolucion 123");
        check("historial 4 eventos", e.getHistorial().longitud() == 4);
        check("derivacion registra origen/destino",
                e.getHistorial().iesimo(3).getOrigen().equals("Dependencia 1")
                && e.getHistorial().iesimo(3).getDestino().equals("Dependencia 2"));
        check("finalizar conserva inicio y fija fin", e.getFechaRegistro() == inicio && e.getFechaFin() != null
                && e.getDocumentosResultantes().equals("Resolucion 123") && e.estaAtendido());

        // Validacion
        check("validacion ok", Validacion.validarExpediente("1", "2", "Ana", "12345678", "987654321",
                "a@b.com", "x", "y") == null);
        check("validacion id vacio", Validacion.validarExpediente("", "2", "Ana", "12345678", "987654321",
                "a@b.com", "x", "y") != null);
        check("validacion prioridad 0", Validacion.validarExpediente("1", "0", "Ana", "12345678", "987654321",
                "a@b.com", "x", "y") != null);
        check("validacion dni corto", Validacion.validarExpediente("1", "1", "Ana", "1234", "987654321",
                "a@b.com", "x", "y") != null);
        check("validacion email", Validacion.validarExpediente("1", "1", "Ana", "12345678", "987654321",
                "ab.com", "x", "y") != null);
        check("validacion ceros iniciales conservados", Validacion.validarExpediente("1", "1", "Ana",
                "01234567", "987654321", "a@b.com", "x", "y") == null);

        // Administrador: credenciales
        File f = File.createTempFile("cred", ".txt");
        f.delete();
        Administrador a = new Administrador(f.getPath());
        check("credenciales por defecto", a.validarCredenciales("admin", "123"));
        a.establecerCredenciales("juan", "clave");
        Administrador b = new Administrador(f.getPath());
        check("credenciales persisten y se leen", b.validarCredenciales("juan", "clave")
                && !b.validarCredenciales("admin", "123"));
        try (FileWriter w = new FileWriter(f)) { w.write("admin2\n1234"); }
        Administrador c = new Administrador(f.getPath());
        check("archivo antiguo en texto plano se acepta y migra", c.validarCredenciales("admin2", "1234"));
        String contenido = new String(java.nio.file.Files.readAllBytes(f.toPath()));
        check("la contrasena ya no esta en texto plano", !contenido.contains("1234"));
        f.delete();

        // Lista.insertar mantiene ultimo
        Lista<String> li = new Lista<>();
        li.insertar("a", 1); li.insertar("b", 2); li.insertar("c", 3); li.agregar("d");
        check("lista: insertar al final y agregar", li.longitud() == 4 && li.iesimo(4).equals("d")
                && li.iesimo(3).equals("c"));

        // Alertas por inactividad
        Expediente viejo = exp("V1", 1);
        viejo.derivarA("Dependencia 1", "x");
        Date futuro = new Date(System.currentTimeMillis() + 4L * 24 * 3600 * 1000);
        check("alerta: derivado y reciente no alerta", !viejo.requiereAlerta(new Date()));
        check("alerta: derivado hace > 3 dias alerta", viejo.requiereAlerta(futuro));
        check("alerta: sin dependencia alerta", exp("V2", 1).requiereAlerta(new Date()));
        viejo.finalizar("doc");
        check("alerta: finalizado no alerta", !viejo.requiereAlerta(futuro));

        // Persistencia: serializar y leer cola, pila y lista
        ColaPrioridad<Expediente> c1 = new ColaPrioridad<>();
        c1.encolar(exp("Z1", 2), 2); c1.encolar(exp("Z2", 1), 1);
        Pila<Expediente> p1 = new Pila<>(); p1.push(viejo);
        Lista<String> d1 = new Lista<>(); d1.agregar("Dep X");
        File tmp = File.createTempFile("datos", ".bin");
        try (java.io.ObjectOutputStream o = new java.io.ObjectOutputStream(new java.io.FileOutputStream(tmp))) {
            o.writeObject(c1); o.writeObject(p1); o.writeObject(d1);
        }
        try (java.io.ObjectInputStream in = new java.io.ObjectInputStream(new java.io.FileInputStream(tmp))) {
            ColaPrioridad<Expediente> c2 = (ColaPrioridad<Expediente>) in.readObject();
            Pila<Expediente> p2 = (Pila<Expediente>) in.readObject();
            Lista<String> d2 = (Lista<String>) in.readObject();
            String o2 = ""; for (Expediente e3 : c2) o2 += e3.getId();
            check("persistencia: cola conserva orden", o2.equals("Z2Z1"));
            check("persistencia: historial y fin conservados", p2.top().getHistorial().longitud() == 3
                    && p2.top().getFechaFin() != null);
            check("persistencia: dependencias", d2.iesimo(1).equals("Dep X"));
        }
        tmp.delete();

        // Orden numerico de prioridades (comparador de la tabla)
        java.util.List<Integer> pr = new java.util.ArrayList<>(java.util.Arrays.asList(2, 10, 1));
        pr.sort((x, y) -> Integer.compare(x, y));
        check("prioridades 1,2,10 en orden numerico", pr.toString().equals("[1, 2, 10]"));

        // ID automatico correlativo por anio
        ColaPrioridad<Expediente> cid = new ColaPrioridad<>();
        Pila<Expediente> pid = new Pila<>();
        check("primer ID del anio", Expediente.generarId(2026, cid, pid).equals("EXP-2026-0001"));
        Expediente a1 = new Expediente("EXP-2026-0007", 1, "A", "Externo - Persona", "12345678", "x", "", "987654321", "a@b.com", new java.util.Date());
        Expediente a2 = new Expediente("EXP-2025-0050", 1, "B", "Externo - Persona", "12345678", "x", "", "987654321", "a@b.com", new java.util.Date());
        cid.encolar(a1, 1);
        pid.push(a2);
        check("ID siguiente considera cola y terminados", Expediente.generarId(2026, cid, pid).equals("EXP-2026-0008"));
        check("ID reinicia en un anio nuevo", Expediente.generarId(2027, cid, pid).equals("EXP-2027-0001"));

        System.out.println(fallos == 0 ? "\nTODAS LAS PRUEBAS PASARON" : "\nFALLOS: " + fallos);
        System.exit(fallos == 0 ? 0 : 1);
    }
}
