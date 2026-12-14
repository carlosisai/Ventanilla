
package com.mycompany.maingrafo;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Rastreador {
    public static class Envio {
        public final Paquete paquete;
        public final Nodo origen;
        private final List<String> eventos = new ArrayList<>();
        private List<Nodo> ruta;
        private int posicion;

        Envio(Paquete p, Nodo origen) {
            this.paquete = p;
            this.origen = origen;
            eventos.add("Registrado en " + origen);
        }

        public List<String> getEventos() { return List.copyOf(eventos); }
        public Nodo ubicacion() { return ruta == null ? origen : ruta.get(posicion); }
        public String estado() {
            if (ruta == null) return "En almacén";
            return posicion == ruta.size() - 1 ? "Entregado" : "En tránsito";
        }

        public void avanzar(Grafo g) {
            if (ruta == null) {
                Dijkstra.Ruta r = Dijkstra.calcular(g, origen, paquete.getDestino(), paquete.getPeso());
                if (!r.existe()) throw new IllegalStateException("No hay ruta hacia " + paquete.getDestino());
                ruta = r.camino();
                eventos.add("Despachado desde " + origen + ". Ruta: " + ruta);
            } else if (posicion < ruta.size() - 1) {
                Nodo siguiente = ruta.get(posicion + 1);
                if (ruta.get(posicion).buscarEnlace(siguiente) == null)
                    throw new IllegalStateException("La ruta a " + siguiente + " fue eliminada.");
                posicion++;
                eventos.add((posicion == ruta.size() - 1 ? "Entregado en " : "Llegó a ") + siguiente);
            }
        }
    }

    private final Map<String, Envio> indice = new HashMap<>();
    private final List<Envio> envios = new ArrayList<>();

    public void registrar(Paquete p, Nodo origen) {
        Envio e = new Envio(p, origen);
        indice.put(p.getId(), e);
        envios.add(e);
    }

    public Envio buscarHash(String id) { return indice.get(id); }

    public Envio buscarLineal(String id) {
        for (Envio e : envios)
            if (e.paquete.getId().equals(id)) return e;
        return null;
    }
}

