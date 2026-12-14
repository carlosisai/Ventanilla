
package com.mycompany.maingrafo;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Paquete {
    private final String id;
    private final double peso;
    private final int prioridad;
    private final double tiempoEntregaEstimado;
    private final Nodo destino;

    public Paquete(String id, double peso, int prioridad, double tiempoEntregaEstimado, Nodo destino) {
        this.id = id;
        this.peso = peso;
        this.prioridad = prioridad;
        this.tiempoEntregaEstimado = tiempoEntregaEstimado;
        this.destino = destino;
    }

    public String getId() { return id; }
    public double getPeso() { return peso; }
    public int getPrioridad() { return prioridad; }
    public double getTiempoEntregaEstimado() { return tiempoEntregaEstimado; }
    public Nodo getDestino() { return destino; }

    public static List<Paquete> generarLote(Grafo g, Nodo origen, int n, int consecutivo, Random azar) {
        if (g.tamano() < 2) throw new IllegalStateException("Se necesitan al menos dos centros.");
        List<Paquete> lote = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            Nodo destino;
            do { destino = g.getNodos().get(azar.nextInt(g.tamano())); } while (destino == origen);
            lote.add(new Paquete(String.format("PQ-%06d", consecutivo + i),
                    Math.round((0.5 + azar.nextDouble() * 49.5) * 10) / 10.0,
                    1 + azar.nextInt(5),
                    Math.round((1 + azar.nextDouble() * 71) * 10) / 10.0,
                    destino));
        }
        return lote;
    }
}