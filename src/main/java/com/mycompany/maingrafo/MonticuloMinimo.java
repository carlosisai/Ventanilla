
package com.mycompany.maingrafo;

import java.util.ArrayList;
import java.util.List;
class MonticuloMinimo {
    record Entrada(double costo, int nodo) { }

    private final List<Entrada> h = new ArrayList<>();

    boolean vacio() { return h.isEmpty(); }

    void insertar(double costo, int nodo) {
        h.add(new Entrada(costo, nodo));
        int i = h.size() - 1;
        while (i > 0) {
            int padre = (i - 1) / 2;
            if (h.get(padre).costo() <= h.get(i).costo()) break;
            java.util.Collections.swap(h, i, padre);
            i = padre;
        }
    }

    Entrada extraerMinimo() {
        Entrada minimo = h.get(0);
        Entrada ultimo = h.remove(h.size() - 1);
        if (!h.isEmpty()) {
            h.set(0, ultimo);
            int i = 0;
            while (2 * i + 1 < h.size()) {
                int hijo = 2 * i + 1;
                if (hijo + 1 < h.size() && h.get(hijo + 1).costo() < h.get(hijo).costo()) hijo++;
                if (h.get(i).costo() <= h.get(hijo).costo()) break;
                java.util.Collections.swap(h, i, hijo);
                i = hijo;
            }
        }
        return minimo;
    }
}