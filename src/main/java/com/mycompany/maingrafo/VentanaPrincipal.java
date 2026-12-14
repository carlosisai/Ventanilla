package com.mycompany.maingrafo;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class VentanaPrincipal extends JFrame {
    private final Grafo grafo = Grafo.ejemplo();
    private final Rastreador rastreador = new Rastreador();
    private final Random azar = new Random();
    private int consecutivo = 1;

    private final DefaultComboBoxModel<Nodo> modeloNodos = new DefaultComboBoxModel<>();
    private final PanelMapa mapa = new PanelMapa(grafo);
    private final JTextArea bitacora = new JTextArea(9, 80);

    public VentanaPrincipal() {
        super("Red de distribución logística");
        grafo.getNodos().forEach(modeloNodos::addElement);
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Red", panelRed());
        pestanas.addTab("Paquetes", panelPaquetes());
        pestanas.addTab("Rutas", panelRutas());
        pestanas.addTab("Rastreo", panelRastreo());
        bitacora.setEditable(false);
        bitacora.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane abajo = new JScrollPane(bitacora);
        abajo.setBorder(BorderFactory.createTitledBorder("Bitácora de ejecución"));
        add(new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pestanas, mapa), BorderLayout.CENTER);
        add(abajo, BorderLayout.SOUTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 750);
        setLocationRelativeTo(null);
    }

    private void log(String texto) {
        bitacora.append(texto + "\n");
        bitacora.setCaretPosition(bitacora.getDocument().getLength());
    }

    private JComboBox<Nodo> combo() {
        JComboBox<Nodo> c = new JComboBox<>();
        grafo.getNodos().forEach(c::addItem);
        combos.add(c);
        return c;
    }
    private final List<JComboBox<Nodo>> combos = new ArrayList<>();

    private static Nodo sel(JComboBox<Nodo> c) { return (Nodo) c.getSelectedItem(); }

    private JButton boton(String texto, Runnable accion) {
        JButton b = new JButton(texto);
        b.addActionListener(e -> {
            try {
                accion.run();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Escribe un número válido.");
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });
        return b;
    }

    private static double numero(JTextField t) {
        double v = Double.parseDouble(t.getText().trim());
        if (!Double.isFinite(v)) throw new NumberFormatException();
        return v;
    }

    private static JPanel fila(Object... cosas) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (Object o : cosas) p.add(o instanceof String s ? new JLabel(s) : (Component) o);
        return p;
    }

    private static JPanel apilar(JPanel... filas) {
        JPanel p = new JPanel(new GridLayout(filas.length, 1));
        for (JPanel f : filas) p.add(f);
        return p;
    }

    private static DefaultTableModel tabla(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int f, int c) { return false; }
        };
    }

    private static JPanel armar(JPanel controles, Component centro) {
        JPanel p = new JPanel(new BorderLayout());
        p.add(controles, BorderLayout.NORTH);
        p.add(centro, BorderLayout.CENTER);
        return p;
    }

    private JPanel panelRed() {
        DefaultTableModel m = tabla("Origen", "Destino", "Minutos", "Km", "Capacidad kg");
        Runnable refrescar = () -> {
            m.setRowCount(0);
            for (Nodo n : grafo.getNodos())
                for (Enlace e = n.getPrimerEnlace(); e != null; e = e.getSiguiente())
                    if (n.getIndice() < e.getDestino().getIndice())
                        m.addRow(new Object[]{n, e.getDestino(), e.getTiempoMin(), e.getDistanciaKm(), e.getCapacidadKg()});
            mapa.resaltar(List.of());
        };
        refrescar.run();
        JTextField nombre = new JTextField(14), min = new JTextField("60", 5),
                km = new JTextField("80", 5), cap = new JTextField("8000", 6);
        JComboBox<Nodo> a = combo(), b = combo();
        JPanel controles = apilar(
                fila("Nuevo centro:", nombre, boton("Agregar centro", () -> {
                    Nodo n = grafo.agregarNodo(nombre.getText());
                    combos.forEach(c -> c.addItem(n));
                    modeloNodos.addElement(n);
                    nombre.setText("");
                    refrescar.run();
                    log("Centro agregado: " + n);
                })),
                fila("De:", a, "a:", b),
                fila("Min:", min, "Km:", km, "Capacidad kg:", cap),
                fila(boton("Guardar ruta", () -> {
                    grafo.conectar(sel(a), sel(b), numero(min), numero(km), numero(cap));
                    refrescar.run();
                    log("Ruta guardada: " + sel(a) + " <-> " + sel(b));
                }), boton("Eliminar ruta", () -> {
                    if (!grafo.desconectar(sel(a), sel(b))) throw new IllegalStateException("No existe esa ruta.");
                    refrescar.run();
                    log("Ruta eliminada: " + sel(a) + " <-> " + sel(b));
                })));
        return armar(controles, new JScrollPane(new JTable(m)));
    }

    private JPanel panelPaquetes() {
        DefaultTableModel m = tabla("ID", "Peso kg", "Prioridad", "Entrega (h)", "Destino");
        JComboBox<Nodo> centro = combo();
        JTextField n = new JTextField("20", 6);
        Runnable refrescar = () -> {
            m.setRowCount(0);
            for (Paquete p : sel(centro).getManifiesto())
                m.addRow(new Object[]{p.getId(), p.getPeso(), p.getPrioridad(), p.getTiempoEntregaEstimado(), p.getDestino()});
        };
        centro.addActionListener(e -> refrescar.run());
        JPanel controles = apilar(
                fila("Centro:", centro, "N:", n,
                        boton("Generar lote", () -> { generar(sel(centro), cantidad(n)); refrescar.run(); }),
                        boton("Generar en todos", () -> {
                            int c = cantidad(n);
                            grafo.getNodos().forEach(x -> generar(x, c));
                            refrescar.run();
                        })),
                fila(boton("Quicksort por prioridad", () -> {
                    ordenar("Quicksort/prioridad", sel(centro), true);
                    refrescar.run();
                }), boton("Shellsort por tiempo", () -> {
                    ordenar("Shellsort/tiempo", sel(centro), false);
                    refrescar.run();
                })));
        return armar(controles, new JScrollPane(new JTable(m)));
    }

    private static int cantidad(JTextField t) {
        int n = Integer.parseInt(t.getText().trim());
        if (n < 1 || n > 100_000) throw new IllegalArgumentException("N debe estar entre 1 y 100 000.");
        return n;
    }

    private void generar(Nodo origen, int n) {
        List<Paquete> lote = Paquete.generarLote(grafo, origen, n, consecutivo, azar);
        consecutivo += n;
        origen.getManifiesto().addAll(lote);
        lote.forEach(p -> rastreador.registrar(p, origen));
        log(String.format("%s: %,d paquetes (%s a %s)", origen, n, lote.get(0).getId(), lote.get(n - 1).getId()));
    }

    private void ordenar(String nombre, Nodo centro, boolean rapido) {
        if (centro.getManifiesto().isEmpty()) throw new IllegalStateException("Primero genera un lote.");
        Metricas r = rapido
                ? Ordenamiento.quicksort(centro.getManifiesto(), Ordenamiento.POR_PRIORIDAD)
                : Ordenamiento.shellsort(centro.getManifiesto(), Ordenamiento.POR_TIEMPO);
        log(nombre + " en " + centro + " (n=" + centro.getManifiesto().size() + "): " + r);
    }

    private JPanel panelRutas() {
        JComboBox<Nodo> a = combo(), b = combo(), base = combo();
        JTextField carga = new JTextField("500", 6);
        JList<Nodo> destinos = new JList<>(modeloNodos);
        JTextArea salida = new JTextArea();
        salida.setEditable(false);

        JButton dijkstra = boton("Ruta más corta (Dijkstra)", () -> {
            double kg = carga(carga);
            Dijkstra.Ruta r = Dijkstra.calcular(grafo, sel(a), sel(b), kg);
            mapa.resaltar(r.camino());
            salida.setText(r.existe()
                    ? String.format("%s%n%.1f min, %.0f km con %.1f kg", unir(r.camino()), r.minutos(), r.km(), kg)
                    : "No hay ruta que soporte " + kg + " kg.");
            log("Dijkstra " + sel(a) + " -> " + sel(b) + ": " + salida.getText().replace('\n', ' '));
        });

        JButton tsp = boton("Planificar recorrido (TSP)", () -> {
            Nodo origen = sel(base);
            double kg = carga(carga);
            List<AgenteViajero.Parada> paradas = new ArrayList<>();
            for (Nodo d : destinos.getSelectedValuesList()) {
                if (d == origen) continue;
                int prioridad = origen.getManifiesto().stream().filter(p -> p.getDestino() == d)
                        .mapToInt(Paquete::getPrioridad).min().orElse(3);
                double horas = origen.getManifiesto().stream()
                        .filter(p -> p.getDestino() == d && p.getPrioridad() == prioridad)
                        .mapToDouble(Paquete::getTiempoEntregaEstimado).min().orElse(24);
                paradas.add(new AgenteViajero.Parada(d, prioridad, horas * 60));
            }
            AgenteViajero.Recorrido r = AgenteViajero.planificar(grafo, origen, paradas, kg);
            StringBuilder s = new StringBuilder("Orden de visita:\n");
            for (int i = 0; i < r.orden().size(); i++) {
                AgenteViajero.Parada p = r.orden().get(i);
                double llegada = r.llegadas().get(i);
                s.append(String.format("%d. %s (prioridad %d, plazo %.1f h, llega %.1f h)%s%n", i + 1, p.nodo(),
                        p.prioridad(), p.plazoMin() / 60, llegada / 60, llegada > p.plazoMin() ? " RETRASO" : ""));
            }
            s.append(String.format("Camino completo: %s%nTotal: %.1f min, %.0f km", unir(r.camino()), r.minutos(), r.km()));
            salida.setText(s.toString());
            mapa.resaltar(r.camino());
            log("TSP desde " + origen + ": " + unir(r.camino()));
        });

        destinos.setVisibleRowCount(6);
        JPanel controles = new JPanel();
        controles.setLayout(new BoxLayout(controles, BoxLayout.Y_AXIS));
        controles.add(fila("Carga (kg):", carga));
        controles.add(fila("De:", a, "a:", b));
        controles.add(fila(dijkstra));
        controles.add(fila("Base del vehículo:", base));
        controles.add(fila("Destinos (Ctrl+clic):", new JScrollPane(destinos), tsp));
        salida.setLineWrap(true);
        salida.setWrapStyleWord(true);
        return armar(controles, new JScrollPane(salida));
    }

    private static double carga(JTextField t) {
        double kg = numero(t);
        if (kg < 0) throw new IllegalArgumentException("La carga no puede ser negativa.");
        return kg;
    }

    private static String unir(List<Nodo> camino) {
        return String.join(" -> ", camino.stream().map(Nodo::getNombre).toList());
    }

    private JPanel panelRastreo() {
        JTextField id = new JTextField("PQ-000001", 10);
        JTextArea salida = new JTextArea();
        salida.setEditable(false);
        Runnable consultar = () -> mostrar(buscar(id), salida);
        JPanel controles = fila("ID:", id, boton("Rastrear", consultar),
                boton("Despachar / avanzar", () -> {
                    Rastreador.Envio e = buscar(id);
                    e.avanzar(grafo);
                    mostrar(e, salida);
                }));
        return armar(controles, new JScrollPane(salida));
    }

    private Rastreador.Envio buscar(JTextField campo) {
        String id = campo.getText().trim().toUpperCase();
        long t0 = System.nanoTime();
        Rastreador.Envio e = rastreador.buscarHash(id);
        long t1 = System.nanoTime();
        rastreador.buscarLineal(id);
        long t2 = System.nanoTime();
        log(String.format("Búsqueda %s: hash %.4f ms, lineal %.4f ms", id, (t1 - t0) / 1e6, (t2 - t1) / 1e6));
        if (e == null) throw new IllegalArgumentException("No existe el paquete " + id);
        return e;
    }

    private void mostrar(Rastreador.Envio e, JTextArea salida) {
        Paquete p = (Paquete) e.paquete;
        salida.setText(String.format("%s | %s%nUbicación: %s%nDestino: %s%nPeso: %.1f kg, prioridad %d, entrega estimada %.1f h%n%nHistorial:%n%s",
                p.getId(), e.estado(), e.ubicacion(), p.getDestino(), p.getPeso(), p.getPrioridad(),
                p.getTiempoEntregaEstimado(), String.join("\n", e.getEventos())));
        mapa.resaltar(List.of());
    }
}
