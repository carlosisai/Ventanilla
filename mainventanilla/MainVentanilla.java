package com.mycompany.mainventanilla;
import javax.swing.*;
import java.awt.*;
import java.util.LinkedList;
import java.util.Queue;
public class MainVentanilla extends JFrame {

    enum Tipo {
        ORO("Oro", "O", 1),
        PLATA("Plata", "P", 2),
        BRONCE("Bronce", "B", 3);

        final String nombre;
        final String letra;
        final int prioridad;

        Tipo(String nombre, String letra, int prioridad) {
            this.nombre = nombre;
            this.letra = letra;
            this.prioridad = prioridad;
        }
    }

    static class Cliente {
        final String nombre;
        final Tipo tipo;
        final String turno; 

        Cliente(String nombre, Tipo tipo, String turno) {
            this.nombre = nombre;
            this.tipo = tipo;
            this.turno = turno;
        }

        @Override
        public String toString() {
            return turno + " - " + nombre + " (" + tipo.nombre + ")";
        }
    }

    static class GestorColas {
        private final Queue<Cliente> oro = new LinkedList<>();
        private final Queue<Cliente> plata = new LinkedList<>();
        private final Queue<Cliente> bronce = new LinkedList<>();

        private int contOro = 0, contPlata = 0, contBronce = 0; 
        private int orosConsecutivos = 0;  
        private int reglaAplicada = 0;      

        Cliente agregar(String nombre, Tipo tipo) {
            Cliente c;
            switch (tipo) {
                case ORO:
                    c = new Cliente(nombre, tipo, tipo.letra + "-" + (++contOro));
                    oro.add(c);
                    break;
                case PLATA:
                    c = new Cliente(nombre, tipo, tipo.letra + "-" + (++contPlata));
                    plata.add(c);
                    break;
                default:
                    c = new Cliente(nombre, tipo, tipo.letra + "-" + (++contBronce));
                    bronce.add(c);
                    break;
            }
            return c;
        }

        boolean estaVacia() {
            return oro.isEmpty() && plata.isEmpty() && bronce.isEmpty();
        }

        Cliente atender() {
            if (estaVacia()) return null;

            if (reglaAplicada >= 2 && !bronce.isEmpty()) {
                reglaAplicada = 0;
                orosConsecutivos = 0;
                return bronce.poll();
            }

            if (!oro.isEmpty()) {
                if (orosConsecutivos >= 5 && !plata.isEmpty()) {
                    orosConsecutivos = 0;
                    reglaAplicada++;
                    return plata.poll();
                }
                orosConsecutivos++;
                return oro.poll();
            }

            orosConsecutivos = 0;
            if (!plata.isEmpty()) {
                return plata.poll();
            }
            reglaAplicada = 0;
            return bronce.poll();
        }

        String listarEnEspera() {
            StringBuilder sb = new StringBuilder();
            for (Cliente c : oro) sb.append("🥇 ").append(c).append('\n');
            for (Cliente c : plata) sb.append("🥈 ").append(c).append('\n');
            for (Cliente c : bronce) sb.append("🥉 ").append(c).append('\n');
            return sb.toString();
        }

        int totalEnEspera() {
            return oro.size() + plata.size() + bronce.size();
        }
    }

    private final GestorColas gestor = new GestorColas();

    private final JTextField txtNombre = new JTextField(15);
    private final JComboBox<Tipo> cmbTipo = new JComboBox<>(Tipo.values());
    private final JButton btnAgregar = new JButton("Agregar a la cola");
    private final JButton btnAtender = new JButton("Atender cliente");
    private final JTextArea areaEspera = new JTextArea(12, 30);
    private final JLabel lblActual = new JLabel("Ninguno");
    private final JLabel lblTotal = new JLabel("En espera: 0");

    public MainVentanilla() {
        super("Simulador de Ventanilla Bancaria");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Panel de registro
        JPanel registro = new JPanel(new FlowLayout(FlowLayout.LEFT));
        registro.setBorder(BorderFactory.createTitledBorder("Registrar nuevo cliente"));
        registro.add(new JLabel("Nombre:"));
        registro.add(txtNombre);
        registro.add(new JLabel("Tipo:"));
        cmbTipo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean sel, boolean focus) {
                super.getListCellRendererComponent(list, value, index, sel, focus);
                if (value instanceof Tipo) setText(((Tipo) value).nombre);
                return this;
            }
        });
        registro.add(cmbTipo);
        registro.add(btnAgregar);
        registro.add(btnAtender);
        add(registro, BorderLayout.NORTH);

        // Área de clientes en espera
        areaEspera.setEditable(false);
        areaEspera.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(areaEspera);
        JPanel panelEspera = new JPanel(new BorderLayout());
        panelEspera.setBorder(BorderFactory.createTitledBorder("Clientes en espera"));
        panelEspera.add(scroll, BorderLayout.CENTER);
        panelEspera.add(lblTotal, BorderLayout.SOUTH);
        add(panelEspera, BorderLayout.CENTER);

        JPanel panelActual = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelActual.setBorder(BorderFactory.createTitledBorder("Cliente actualmente atendido"));
        lblActual.setFont(lblActual.getFont().deriveFont(Font.BOLD, 16f));
        panelActual.add(lblActual);
        add(panelActual, BorderLayout.SOUTH);
 
        btnAgregar.addActionListener(e -> agregarCliente());
        txtNombre.addActionListener(e -> agregarCliente());
        btnAtender.addActionListener(e -> atenderCliente());

        pack();
        setLocationRelativeTo(null);
    }

    private void agregarCliente() {
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe el nombre del cliente.",
                    "Dato requerido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Tipo tipo = (Tipo) cmbTipo.getSelectedItem();
        gestor.agregar(nombre, tipo);
        txtNombre.setText("");
        txtNombre.requestFocus();
        refrescar();
    }

    private void atenderCliente() {
        Cliente c = gestor.atender();
        if (c == null) {
            JOptionPane.showMessageDialog(this, "No hay clientes en la cola.",
                    "Cola vacía", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        lblActual.setText(c.toString());
        refrescar();
    }

    private void refrescar() {
        areaEspera.setText(gestor.listarEnEspera());
        lblTotal.setText("En espera: " + gestor.totalEnEspera());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainVentanilla().setVisible(true));
    }
}


