
package com.mycompany.maingrafo;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public final class Ordenamiento {
    public static final Comparator<Paquete> POR_PRIORIDAD = Comparator.comparingInt(Paquete::getPrioridad);
    public static final Comparator<Paquete> POR_TIEMPO = Comparator.comparingDouble(Paquete::getTiempoEntregaEstimado);
    public static final Comparator<Paquete> POR_PESO = Comparator.comparingDouble(Paquete::getPeso);

    private static final Random AZAR = new Random();

    private Ordenamiento() { }

    public static <T> Metricas quicksort(List<T> datos, Comparator<? super T> c) {
        Metricas m = new Metricas();
        long inicio = System.nanoTime();
        quick(datos, 0, datos.size() - 1, c, m);
        m.nanos = System.nanoTime() - inicio;
        return m;
    }

    private static <T> void quick(List<T> a, int bajo, int alto, Comparator<? super T> c, Metricas m) {
        while (bajo < alto) {
            T pivote = a.get(bajo + AZAR.nextInt(alto - bajo + 1));
            int menor = bajo, i = bajo, mayor = alto;
            while (i <= mayor) {
                m.comparaciones++;
                int r = c.compare(a.get(i), pivote);
                if (r < 0) intercambiar(a, menor++, i++, m);
                else if (r > 0) intercambiar(a, i, mayor--, m);
                else i++;
            }
            if (menor - bajo < alto - mayor) {
                quick(a, bajo, menor - 1, c, m);
                bajo = mayor + 1;
            } else {
                quick(a, mayor + 1, alto, c, m);
                alto = menor - 1;
            }
        }
    }

    private static <T> void intercambiar(List<T> a, int i, int j, Metricas m) {
        if (i == j) return;
        Collections.swap(a, i, j);
        m.movimientos++;
    }

    public static <T> Metricas shellsort(List<T> a, Comparator<? super T> c) {
        Metricas m = new Metricas();
        long inicio = System.nanoTime();
        int n = a.size(), salto = 1;
        while (salto < n / 3) salto = 3 * salto + 1; 
        for (; salto >= 1; salto /= 3) {
            for (int i = salto; i < n; i++) {
                T actual = a.get(i);
                int j = i;
                while (j >= salto) {
                    m.comparaciones++;
                    if (c.compare(a.get(j - salto), actual) <= 0) break;
                    a.set(j, a.get(j - salto));
                    m.movimientos++;
                    j -= salto;
                }
                a.set(j, actual);
            }
        }
        m.nanos = System.nanoTime() - inicio;
        return m;
    }
}