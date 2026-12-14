
package com.mycompany.maingrafo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class AgenteViajero {
    public record Parada(Nodo nodo, int prioridad, double plazoMin) { }

    public record Recorrido(List<Parada> orden, List<Nodo> camino, List<Double> llegadas,
                            double minutos, double km, double puntaje) { }

    private AgenteViajero() { }

    public static Recorrido planificar(Grafo g, Nodo origen, List<Parada> paradas, double cargaKg) {
        if (paradas.isEmpty()) throw new IllegalArgumentException("Selecciona al menos un destino.");

        List<Parada> pendientes = new ArrayList<>(paradas);
        List<Parada> orden = new ArrayList<>();
        Nodo actual = origen;
        double reloj = 0;
        while (!pendientes.isEmpty()) {
            Parada mejor = null;
            double mejorValor = Double.POSITIVE_INFINITY, mejorTramo = 0;
            for (Parada p : pendientes) {
                double tramo = tramo(g, actual, p.nodo(), cargaKg);
                double holgura = Math.max(0, p.plazoMin() - reloj - tramo);
                double valor = (tramo + 0.1 * holgura) / (6 - p.prioridad());
                if (valor < mejorValor) { mejorValor = valor; mejor = p; mejorTramo = tramo; }
            }
            pendientes.remove(mejor);
            orden.add(mejor);
            reloj += mejorTramo;
            actual = mejor.nodo();
        }

        double puntaje = evaluar(g, origen, orden, cargaKg);
        boolean mejoro = true;
        while (mejoro) {
            mejoro = false;
            for (int i = 0; i < orden.size() - 1; i++) {
                for (int j = i + 1; j < orden.size(); j++) {
                    Collections.reverse(orden.subList(i, j + 1));
                    double nuevo = evaluar(g, origen, orden, cargaKg);
                    if (nuevo < puntaje - 1e-9) { puntaje = nuevo; mejoro = true; }
                    else Collections.reverse(orden.subList(i, j + 1));
                }
            }
        }

        List<Nodo> camino = new ArrayList<>(List.of(origen));
        List<Double> llegadas = new ArrayList<>();
        double minutos = 0, km = 0;
        actual = origen;
        for (int i = 0; i <= orden.size(); i++) {
            Nodo siguiente = i < orden.size() ? orden.get(i).nodo() : origen;
            Dijkstra.Ruta r = Dijkstra.calcular(g, actual, siguiente, cargaKg);
            camino.addAll(r.camino().subList(1, r.camino().size()));
            minutos += r.minutos();
            km += r.km();
            if (i < orden.size()) llegadas.add(minutos);
            actual = siguiente;
        }
        return new Recorrido(orden, camino, llegadas, minutos, km, puntaje);
    }

    private static double tramo(Grafo g, Nodo a, Nodo b, double cargaKg) {
        Dijkstra.Ruta r = Dijkstra.calcular(g, a, b, cargaKg);
        if (!r.existe())
            throw new IllegalStateException("No hay ruta de " + a + " a " + b + " que soporte " + cargaKg + " kg.");
        return r.minutos();
    }

    private static double evaluar(Grafo g, Nodo origen, List<Parada> orden, double cargaKg) {
        double reloj = 0, penalizacion = 0;
        Nodo actual = origen;
        for (Parada p : orden) {
            reloj += tramo(g, actual, p.nodo(), cargaKg);
            int urgencia = 6 - p.prioridad();
            penalizacion += urgencia / 5.0 * reloj + 2 * urgencia * Math.max(0, reloj - p.plazoMin());
            actual = p.nodo();
        }
        return reloj + tramo(g, actual, origen, cargaKg) + penalizacion;
    }
}