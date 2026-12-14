
package com.mycompany.maingrafo;
public class Enlace {
    private final Nodo destino;
    private final double tiempoMin;
    private final double distanciaKm;
    private final double capacidadKg;
    Enlace siguiente; 
  

    Enlace(Nodo destino, double tiempoMin, double distanciaKm, double capacidadKg) {
        this.destino = destino;
        this.tiempoMin = tiempoMin;
        this.distanciaKm = distanciaKm;
        this.capacidadKg = capacidadKg;
    }

    public Nodo getDestino() { return destino; }
    public double getTiempoMin() { return tiempoMin; }
    public double getDistanciaKm() { return distanciaKm; }
    public double getCapacidadKg() { return capacidadKg; }
    public Enlace getSiguiente() { return siguiente; }

    public double costo(double cargaKg) {
        if (cargaKg > capacidadKg) return Double.POSITIVE_INFINITY;
        return tiempoMin * (1 + 0.5 * cargaKg / capacidadKg);
    }
}
