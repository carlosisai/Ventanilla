
package com.mycompany.maingrafo;
public class Metricas {
    public long comparaciones;
    public long movimientos;
    public long nanos;

    public double milisegundos() { return nanos / 1_000_000.0; }

    @Override public String toString() {
        return String.format("%.3f ms, %,d comparaciones, %,d movimientos", milisegundos(), comparaciones, movimientos);
    }
}

