package com.mycompany.maingrafo;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

public final class Dijkstra {
    public record Ruta(List<Nodo> camino, double minutos, double km) {
        public boolean existe() { return !camino.isEmpty(); }
    }

    private Dijkstra() { }

    public static Ruta calcular(Grafo g, Nodo origen, Nodo destino, double cargaKg) {
        int n = g.tamano();
        double[] dist = new double[n];
        Nodo[] previo = new Nodo[n];
        boolean[] listo = new boolean[n];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        dist[origen.getIndice()] = 0;

        MonticuloMinimo cola = new MonticuloMinimo();
        cola.insertar(0, origen.getIndice());
        while (!cola.vacio()) {
            int u = cola.extraerMinimo().nodo();
            if (listo[u]) continue; 
            listo[u] = true;
            if (u == destino.getIndice()) break;
            Nodo actual = g.getNodos().get(u);
            for (Enlace e = actual.getPrimerEnlace(); e != null; e = e.getSiguiente()) {
                int v = e.getDestino().getIndice();
                double alterno = dist[u] + e.costo(cargaKg);
                if (alterno < dist[v]) {
                    dist[v] = alterno;
                    previo[v] = actual;
                    cola.insertar(alterno, v);
                }
            }
        }

        LinkedList<Nodo> camino = new LinkedList<>();
        if (Double.isInfinite(dist[destino.getIndice()]))
            return new Ruta(camino, Double.POSITIVE_INFINITY, 0);
        double km = 0;
        for (Nodo v = destino; v != null; v = previo[v.getIndice()]) {
            camino.addFirst(v);
            Nodo p = previo[v.getIndice()];
            if (p != null) km += p.buscarEnlace(v).getDistanciaKm();
        }
        return new Ruta(camino, dist[destino.getIndice()], km);
    }
}