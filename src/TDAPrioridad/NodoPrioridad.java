package TDAPrioridad;

public class NodoPrioridad<T> implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    private T elemento;
    private NodoPrioridad<T> sgteNodo;
    private int prioridad;  // Añadir campo prioridad

    public NodoPrioridad(T elemento, NodoPrioridad<T> sgteNodo, int prioridad) {
        this.elemento = elemento;
        this.sgteNodo = sgteNodo;
        this.prioridad = prioridad;
    }

    public T getElemento() {
        return elemento;
    }

    public void setElemento(T elemento) {
        this.elemento = elemento;
    }

    public NodoPrioridad<T> getSgteNodo() {
        return sgteNodo;
    }

    public void setSgteNodo(NodoPrioridad<T> sgteNodo) {
        this.sgteNodo = sgteNodo;
    }

    public int getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(int prioridad) {
        this.prioridad = prioridad;
    }
}

