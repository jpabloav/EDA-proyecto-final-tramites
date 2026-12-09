/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package TDA;

/**
 *
 * @author sebastianalvarez
 */
public class Nodo<T> implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    // Atributos
    private T elemento;
    private Nodo sgteNodo;
    // Constructores
    public Nodo(){
        elemento = null;
        sgteNodo = null;
    }
    public Nodo(T pElemento, Nodo pSgteNodo){
        elemento = pElemento;
        sgteNodo = pSgteNodo;
    }
    // Getter and Setter
    public void setElemento(T pElemento){
        elemento = pElemento;
    }
    public T getElemento(){
        return elemento;
    }
    public void setSgteNodo(Nodo pSgteNodo){
        sgteNodo = pSgteNodo;
    }
    public Nodo getSgteNodo(){
        return sgteNodo;
    }
}


