package TDAPrioridad;

import java.util.Iterator;

public class ColaPrioridad<T> implements Iterable<T> {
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
