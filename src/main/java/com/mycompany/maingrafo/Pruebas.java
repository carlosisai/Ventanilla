
package com.mycompany.maingrafo;
import java.util.*;
public class Pruebas {
   public static void main(String[] args) {
        validarOrdenamientos();
        validarCaminos();
        compararOrdenamientos();
        compararBusquedas();
    }

    static void exigir(boolean ok, String mensaje) {
        if (!ok) throw new AssertionError(mensaje);
    }

    static void validarOrdenamientos() {
        Random azar = new Random(1);
        for (int caso = 0; caso < 500; caso++) {
            List<Integer> base = new ArrayList<>();
            int n = azar.nextInt(200);
            for (int i = 0; i < n; i++) base.add(azar.nextInt(caso % 2 == 0 ? 5 : 1000));
            List<Integer> esperado = new ArrayList<>(base), a = new ArrayList<>(base), b = new ArrayList<>(base);
            Collections.sort(esperado);
            Ordenamiento.quicksort(a, Comparator.<Integer>naturalOrder());
            Ordenamiento.shellsort(b, Comparator.<Integer>naturalOrder());
            exigir(a.equals(esperado) && b.equals(esperado), "Ordenamiento incorrecto");
        }
        System.out.println("Ordenamientos: 500 casos correctos\n");
    }

    static double[][] floyd(Grafo g, double carga) {
        int n = g.tamano();
        double[][] d = new double[n][n];
        for (int i = 0; i < n; i++) {
            Arrays.fill(d[i], Double.POSITIVE_INFINITY);
            d[i][i] = 0;
            for (Enlace e = g.getNodos().get(i).getPrimerEnlace(); e != null; e = e.getSiguiente())
                d[i][e.getDestino().getIndice()] = e.costo(carga);
        }
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    d[i][j] = Math.min(d[i][j], d[i][k] + d[k][j]);
        return d;
    }

    static void validarCaminos() {
        Grafo g = Grafo.ejemplo();
        for (double carga : new double[]{0, 2500, 5000, 7000, 9000}) {
            double[][] ref = floyd(g, carga);
            int pares = 0;
            for (Nodo a : g.getNodos())
                for (Nodo b : g.getNodos()) {
                    double d = Dijkstra.calcular(g, a, b, carga).minutos(), r = ref[a.getIndice()][b.getIndice()];
                    exigir(d == r || Math.abs(d - r) < 1e-6, "Dijkstra difiere: " + a + " " + b);
                    pares++;
                }
            System.out.printf("Carga %.0f kg: %d pares, Dijkstra = Floyd-Warshall%n", carga, pares);
        }
        System.out.println("\nRutas de muestra:");
        int[][] muestras = {{0, 7}, {1, 8}, {0, 6}};
        for (double carga : new double[]{500, 7000})
            for (int[] m : muestras) {
                Dijkstra.Ruta r = Dijkstra.calcular(g, g.getNodos().get(m[0]), g.getNodos().get(m[1]), carga);
                System.out.printf("  %.0f kg %s: %.1f min, %.0f km%n", carga, r.camino(), r.minutos(), r.km());
            }
        List<AgenteViajero.Parada> paradas = List.of(
                new AgenteViajero.Parada(g.getNodos().get(4), 2, 720),
                new AgenteViajero.Parada(g.getNodos().get(7), 1, 600),
                new AgenteViajero.Parada(g.getNodos().get(8), 4, 2880),
                new AgenteViajero.Parada(g.getNodos().get(6), 3, 1440));
        AgenteViajero.Recorrido r = AgenteViajero.planificar(g, g.getNodos().get(0), paradas, 500);
        System.out.printf("\nTSP (500 kg): %s%n  %.1f min, %.0f km%n%n", r.camino(), r.minutos(), r.km());
    }

    static void compararOrdenamientos() {
        Grafo g = Grafo.ejemplo();
        String[] claves = {"prioridad", "tiempo"};
        List<Comparator<Paquete>> orden = List.of(Ordenamiento.POR_PRIORIDAD, Ordenamiento.POR_TIEMPO);
        for (int i = 0; i < 30; i++) 
            for (Comparator<Paquete> c : orden) {
                List<Paquete> l = Paquete.generarLote(g, g.getNodos().get(0), 5000, 1, new Random(i));
                Ordenamiento.quicksort(new ArrayList<>(l), c);
                Ordenamiento.shellsort(l, c);
            }
        System.out.println("Comparativo de ordenamientos (promedio de 10 corridas)");
        System.out.println("clave | n | algoritmo | ms | comparaciones | movimientos");
        for (int k = 0; k < 2; k++)
            for (int n : new int[]{100, 1000, 10000, 100000}) {
                double[] ms = new double[2];
                long[] comp = new long[2], mov = new long[2];
                for (int rep = 0; rep < 10; rep++) {
                    List<Paquete> l = Paquete.generarLote(g, g.getNodos().get(0), n, 1, new Random(rep));
                    Metricas[] m = {Ordenamiento.quicksort(new ArrayList<>(l), orden.get(k)),
                            Ordenamiento.shellsort(new ArrayList<>(l), orden.get(k))};
                    for (int a = 0; a < 2; a++) {
                        ms[a] += m[a].milisegundos() / 10;
                        comp[a] += m[a].comparaciones;
                        mov[a] += m[a].movimientos;
                    }
                }
                for (int a = 0; a < 2; a++)
                    System.out.printf("%s | %d | %s | %.3f | %d | %d%n", claves[k], n,
                            a == 0 ? "Quicksort" : "Shellsort", ms[a], comp[a] / 10, mov[a] / 10);
            }
    }

    static void compararBusquedas() {
        Grafo g = Grafo.ejemplo();
        System.out.println("\nComparativo de búsquedas por ID (promedio de 1000 consultas)");
        System.out.println("n | hash (µs) | lineal (µs)");
        for (int n : new int[]{1000, 10000, 100000}) {
            Rastreador r = new Rastreador();
            Paquete.generarLote(g, g.getNodos().get(0), n, 1, new Random(7))
                    .forEach(p -> r.registrar(p, g.getNodos().get(0)));
            Random azar = new Random(3);
            String[] ids = new String[1000];
            for (int i = 0; i < ids.length; i++) ids[i] = String.format("PQ-%06d", 1 + azar.nextInt(n));
            long t0 = System.nanoTime();
            for (String id : ids) exigir(r.buscarHash(id) != null, id);
            long t1 = System.nanoTime();
            for (String id : ids) exigir(r.buscarLineal(id) != null, id);
            long t2 = System.nanoTime();
            System.out.printf("%d | %.3f | %.3f%n", n, (t1 - t0) / 1e6, (t2 - t1) / 1e6);
        }
    }
}