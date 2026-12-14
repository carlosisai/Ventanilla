
package com.mycompany.maingrafo;
import java.util.ArrayList;
import java.util.List;

public class Nodo {
    private final int indice;
    private final String nombre;
    private Enlace primero; // cabeza de la lista de adyacencia
    private final List<Paquete> manifiesto = new ArrayList<>();

    Nodo(int indice, String nombre) {
        this.indice = indice;
        this.nombre = nombre;
    }

    public int getIndice() { return indice; }
    public String getNombre() { return nombre; }
    public Enlace getPrimerEnlace() { return primero; }
    public List<Paquete> getManifiesto() { return manifiesto; }

    public Enlace buscarEnlace(Nodo destino) {
        for (Enlace e = primero; e != null; e = e.siguiente)
            if (e.getDestino() == destino) return e;
        return null;
    }

    void agregarEnlace(Enlace nuevo) {
        nuevo.siguiente = primero;
        primero = nuevo;
    }

    boolean quitarEnlace(Nodo destino) {
        Enlace previo = null;
        for (Enlace e = primero; e != null; previo = e, e = e.siguiente) {
            if (e.getDestino() == destino) {
                if (previo == null) primero = e.siguiente;
                else previo.siguiente = e.siguiente;
                return true;
            }
        }
        return false;
    }

    @Override public String toString() { return nombre; }
}

