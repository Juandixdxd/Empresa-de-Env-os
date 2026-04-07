import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;

public class App extends JFrame {

    private JTextField txtNumero, txtCliente, txtCodigo, txtPeso, txtDistancia;
    private JComboBox<String> comboTipo;

    private JTable tabla;
    private DefaultTableModel modelo;

    private ArrayList<Envio> lista = new ArrayList<>();

    public App() {

        setTitle("Sistema de Envíos");
        setSize(700, 450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5,5));

        JPanel panel = new JPanel(new GridLayout(3,4,5,5));
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        panel.add(new JLabel("Número"));
        txtNumero = new JTextField();
        panel.add(txtNumero);

        panel.add(new JLabel("Tipo"));
        comboTipo = new JComboBox<>(new String[]{"Terrestre", "Aéreo", "Marítimo"});
        panel.add(comboTipo);

        panel.add(new JLabel("Cliente"));
        txtCliente = new JTextField();
        panel.add(txtCliente);

        panel.add(new JLabel("Código"));
        txtCodigo = new JTextField();
        panel.add(txtCodigo);

        panel.add(new JLabel("Peso (Kg)"));
        txtPeso = new JTextField();
        panel.add(txtPeso);

        panel.add(new JLabel("Distancia (Km)"));
        txtDistancia = new JTextField();
        panel.add(txtDistancia);

        add(panel, BorderLayout.NORTH);

        // Modelo que devuelve la clase correcta por columna
        modelo = new DefaultTableModel(new Object[]{"Cliente","Código","Tipo","Peso","Distancia","Costo"}, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                // Cliente, Código, Tipo -> String
                if (columnIndex == 0 || columnIndex == 1 || columnIndex == 2) return String.class;
                // Peso y Distancia -> Double
                if (columnIndex == 3 || columnIndex == 4) return Double.class;
                // Costo -> Double
                if (columnIndex == 5) return Double.class;
                return Object.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // tabla de solo lectura
            }
        };

        tabla = new JTable(modelo);
        tabla.setAutoCreateRowSorter(true); // permite ordenar por columnas

        // Formateador para mostrar 2 decimales en la columna Costo (y opcionalmente Peso/Distancia)
        DecimalFormatRenderer decimalRenderer = new DecimalFormatRenderer("#,##0.00");
        tabla.getColumnModel().getColumn(3).setCellRenderer(decimalRenderer); // Peso
        tabla.getColumnModel().getColumn(4).setCellRenderer(decimalRenderer); // Distancia
        tabla.getColumnModel().getColumn(5).setCellRenderer(decimalRenderer); // Costo

        JScrollPane scroll = new JScrollPane(tabla);
        add(scroll, BorderLayout.CENTER);

        JPanel botones = new JPanel();
        JButton btnAgregar = new JButton("Agregar");
        JButton btnEliminar = new JButton("Eliminar");
        botones.add(btnAgregar);
        botones.add(btnEliminar);
        add(botones, BorderLayout.SOUTH);

        btnAgregar.addActionListener(e -> agregar());
        btnEliminar.addActionListener(e -> eliminar());
    }

    private void agregar() {
        try {
            String cliente = txtCliente.getText().trim();
            String codigo = txtCodigo.getText().trim();
            String pesoTxt = txtPeso.getText().trim();
            String distanciaTxt = txtDistancia.getText().trim();

            if (cliente.isEmpty() || codigo.isEmpty() || pesoTxt.isEmpty() || distanciaTxt.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Complete todos los campos");
                return;
            }

            double peso = Double.parseDouble(pesoTxt);
            double distancia = Double.parseDouble(distanciaTxt);

            int tipoIndex = comboTipo.getSelectedIndex();
            String tipoTexto = comboTipo.getSelectedItem().toString();

            Envio envio = null;

            if (tipoIndex == 0) envio = new Terrestre(cliente, codigo, peso, distancia);
            if (tipoIndex == 1) envio = new Aereo(cliente, codigo, peso, distancia);
            if (tipoIndex == 2) envio = new Maritimo(cliente, codigo, peso, distancia);

            if (envio == null) {
                JOptionPane.showMessageDialog(this, "Tipo de envío inválido");
                return;
            }

            lista.add(envio);

            double tarifa = envio.getCosto(); // valor numérico double

            // Añadir fila con tipos correctos: peso, distancia y costo como Double
            modelo.addRow(new Object[]{
                    cliente,
                    codigo,
                    tipoTexto,
                    Double.valueOf(peso),
                    Double.valueOf(distancia),
                    Double.valueOf(tarifa)
            });

            // limpiar campos
            txtCliente.setText("");
            txtCodigo.setText("");
            txtPeso.setText("");
            txtDistancia.setText("");
            comboTipo.setSelectedIndex(0);

        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Peso o distancia no son números válidos");
            nfe.printStackTrace();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error en datos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void eliminar() {
        int fila = tabla.getSelectedRow();

        if (fila >= 0) {
            // si la tabla está ordenada, convertir índice de vista a modelo
            int modeloIndex = tabla.convertRowIndexToModel(fila);
            modelo.removeRow(modeloIndex);
            lista.remove(modeloIndex);
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione una fila");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new App().setVisible(true);
        });
    }

    // Renderer para formatear números con DecimalFormat
    static class DecimalFormatRenderer extends DefaultTableCellRenderer {
        private final DecimalFormat formatter;

        public DecimalFormatRenderer(String pattern) {
            this.formatter = new DecimalFormat(pattern);
            setHorizontalAlignment(SwingConstants.RIGHT);
        }

        @Override
        protected void setValue(Object value) {
            if (value == null) {
                setText("");
            } else if (value instanceof Number) {
                setText(formatter.format(((Number) value).doubleValue()));
            } else {
                setText(value.toString());
            }
        }
    }
}
