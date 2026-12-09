package TDA;

public class Pila<T> implements Iterable<T>, java.io.Serializable {
    private static final long serialVersionUID = 1L;


    // Atributos

    private Nodo<T> top;

    // Constructor para crear una pila
    public Pila() { // objeto pila totalmente vacia
        top = null;
    }

    // Otro metodos
    // Verifica si una pila esta vacia

    public boolean isEmpty() {
        return top == null;
    }

    // push() - Apilar: Añade un elemento en la cima de la pila

    public void push(T elemento) {
        Nodo<T> nuevoNodo = new Nodo(elemento, null);
        if (isEmpty()) {
            top = nuevoNodo;
        } else { // la pila no esta vacia
            nuevoNodo.setSgteNodo(top);
            top = nuevoNodo;
        }
    }

    // pop() - desapilar: Sacar un elemento de la pila

    public T pop() {
        if (!isEmpty()) {
            // eliminar el nodo de la cima
            T elemento = top.getElemento();
            top = top.getSgteNodo();
            return elemento;
        } else {
            throw new RuntimeException("ERROR: no es posible desapilar");
        }

    }

    public T top() {
        if (!isEmpty()) {
            return top.getElemento();
        } else {
            throw new RuntimeException("ERROR: no es posible devolver cima");
        }
    }

    public int longitud() {
        int i = 0;
        Nodo<T> aux = top;
        while (aux != null) {
            aux = aux.getSgteNodo();
            i++;
        }
        return i;
    }

    /** Recorre la pila de la cima hacia la base sin modificarla. */
    @Override
    public java.util.Iterator<T> iterator() {
        return new java.util.Iterator<T>() {
            private Nodo<T> actual = top;

            @Override
            public boolean hasNext() {
                return actual != null;
            }

            @Override
            @SuppressWarnings("unchecked")
            public T next() {
                if (actual == null) {
                    throw new java.util.NoSuchElementException();
                }
                T elemento = actual.getElemento();
                actual = actual.getSgteNodo();
                return elemento;
            }
        };
    }
}
