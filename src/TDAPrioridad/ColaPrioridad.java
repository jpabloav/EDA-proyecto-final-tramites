package TDAPrioridad;

import java.util.Iterator;

public class ColaPrioridad<T> implements Iterable<T>, java.io.Serializable {
    private static final long serialVersionUID = 1L;

    private NodoPrioridad<T> frente;
    private NodoPrioridad<T> ultimo;

    public ColaPrioridad() {
        frente = null;
        ultimo = null;
    }

    public boolean esVacia() {
        return frente == null;
    }

    public NodoPrioridad<T> getFrente() {
        return frente;
    }

    public void setFrente(NodoPrioridad<T> frente) {
        this.frente = frente;
    }

    public NodoPrioridad<T> getUltimo() {
        return ultimo;
    }

    public void setUltimo(NodoPrioridad<T> ultimo) {
        this.ultimo = ultimo;
    }

    public void encolar(T pElemento, int prioridad) {
        NodoPrioridad<T> nuevoNodo = new NodoPrioridad<>(pElemento, null, prioridad);
        if (esVacia()) {
            frente = nuevoNodo;
            ultimo = nuevoNodo;
        } else {
            if (frente.getPrioridad() > prioridad) {
                nuevoNodo.setSgteNodo(frente);
                frente = nuevoNodo;
            } else {
                NodoPrioridad<T> aux = frente;
                while (aux.getSgteNodo() != null && aux.getSgteNodo().getPrioridad() <= prioridad) {
                    aux = aux.getSgteNodo();
                }
                nuevoNodo.setSgteNodo(aux.getSgteNodo());
                aux.setSgteNodo(nuevoNodo);
                if (nuevoNodo.getSgteNodo() == null) {
                    ultimo = nuevoNodo;
                }
            }
        }
    }

    public T desencolar() {
        if (!esVacia()) {
            T x = frente.getElemento();
            frente = frente.getSgteNodo();
            if (frente == null) {
                ultimo = null;
            }
            return x;
        } else {
            throw new RuntimeException("ERROR: no es posible desencolar");
        }
    }

    public T frente() {
        if (!esVacia()) {
            return frente.getElemento();
        } else {
            throw new RuntimeException("ERROR: no es posible devolver frente");
        }
    }

    public int longitud() {
        int i = 0;
        NodoPrioridad<T> aux = frente;
        while (aux != null) {
            aux = aux.getSgteNodo();
            i++;
        }
        return i;
    }

    /**
     * Busca el primer elemento que cumpla la condicion, sin modificar la cola.
     * Devuelve null si no existe.
     */
    public T buscar(java.util.function.Predicate<T> condicion) {
        NodoPrioridad<T> aux = frente;
        while (aux != null) {
            if (condicion.test(aux.getElemento())) {
                return aux.getElemento();
            }
            aux = aux.getSgteNodo();
        }
        return null;
    }

    /**
     * Elimina de la cola el primer elemento que cumpla la condicion y lo
     * devuelve (null si no existe). Los demas nodos conservan su prioridad.
     */
    public T extraer(java.util.function.Predicate<T> condicion) {
        NodoPrioridad<T> anterior = null;
        NodoPrioridad<T> aux = frente;
        while (aux != null) {
            if (condicion.test(aux.getElemento())) {
                if (anterior == null) {
                    frente = aux.getSgteNodo();
                } else {
                    anterior.setSgteNodo(aux.getSgteNodo());
                }
                if (aux == ultimo) {
                    ultimo = anterior;
                }
                return aux.getElemento();
            }
            anterior = aux;
            aux = aux.getSgteNodo();
        }
        return null;
    }

    public void mostrar() {
        NodoPrioridad<T> aux = frente;
        while (aux != null) {
            System.out.print(aux.getElemento() + "\t");
            aux = aux.getSgteNodo();
        }
        System.out.println("");
    }

    @Override
    public Iterator<T> iterator() {
        return new ColaPrioridadIterator();
    }

    private class ColaPrioridadIterator implements Iterator<T> {
        private NodoPrioridad<T> current = frente;

        @Override
        public boolean hasNext() {
            return current != null;
        }

        @Override
        public T next() {
            if (!hasNext()) {
                throw new RuntimeException("No hay más elementos en la cola");
            }
            T elemento = current.getElemento();
            current = current.getSgteNodo();
            return elemento;
        }
    }
}
