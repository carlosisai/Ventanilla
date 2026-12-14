package com.mycompany.maingrafo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Grafo {
    private final List<Nodo> nodos = new ArrayList<>();

    public Nodo agregarNodo(String nombre) {
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre está vacío.");
        for (Nodo n : nodos)
            if (n.getNombre().equalsIgnoreCase(nombre.trim()))
                throw new IllegalArgumentException("Ya existe el centro " + n.getNombre());
        Nodo nuevo = new Nodo(nodos.size(), nombre.trim());
        nodos.add(nuevo);
        return nuevo;
    }

    public void conectar(Nodo a, Nodo b, double tiempoMin, double distanciaKm, double capacidadKg) {
        if (a == b) throw new IllegalArgumentException("Elige dos centros distintos.");
        if (!(tiempoMin > 0) || !(distanciaKm > 0) || !(capacidadKg > 0)
                || Double.isInfinite(tiempoMin + distanciaKm + capacidadKg))
            throw new IllegalArgumentException("Tiempo, distancia y capacidad deben ser positivos.");
        desconectar(a, b);
        a.agregarEnlace(new Enlace(b, tiempoMin, distanciaKm, capacidadKg));
        b.agregarEnlace(new Enlace(a, tiempoMin, distanciaKm, capacidadKg));
    }

    public boolean desconectar(Nodo a, Nodo b) {
        boolean x = a.quitarEnlace(b);
        boolean y = b.quitarEnlace(a);
        return x && y;
    }

    public List<Nodo> getNodos() { return Collections.unmodifiableList(nodos); }
    public int tamano() { return nodos.size(); }

    public static Grafo ejemplo() {
        Grafo g = new Grafo();
        String[] nombres = {"Cd. Madero", "Tampico", "Altamira", "Cd. Mante", "Cd. Victoria",
                "Matamoros", "Reynosa", "Monterrey", "San Luis Potosí"};
        for (String s : nombres) g.agregarNodo(s);
        double[][] r = { 
            {0, 1, 20, 9, 8000}, {0, 2, 35, 25, 8000}, {1, 2, 40, 30, 3000},
            {1, 3, 130, 160, 6000}, {2, 3, 135, 150, 8000}, {2, 4, 180, 215, 8000},
            {3, 4, 100, 130, 6000}, {2, 5, 360, 470, 8000}, {4, 5, 230, 310, 6000},
            {4, 7, 200, 290, 8000}, {5, 6, 80, 95, 8000}, {6, 7, 150, 220, 8000},
            {1, 8, 330, 400, 4000}, {3, 8, 210, 250, 6000}, {4, 8, 240, 340, 6000}
        };
        for (double[] x : r)
            g.conectar(g.nodos.get((int) x[0]), g.nodos.get((int) x[1]), x[2], x[3], x[4]);
        return g;
    }

    int tamanos() {
        throw new UnsupportedOperationException("Not supported yet."); 
    }
}