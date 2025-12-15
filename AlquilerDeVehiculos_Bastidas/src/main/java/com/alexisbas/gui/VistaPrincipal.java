package com.alexisbas.gui;

import com.alexisbas.model.*;
import com.alexisbas.db.ConexionMongodb;

import javax.swing.*;
import java.awt.*;
import java.util.UUID;

public class VistaPrincipal extends JFrame {

    private JComboBox<Vehiculo> comboVehiculos;
    private JTextField txtDias;
    private JButton btnRegistrar;

    private Agencia agencia;
    private ConexionMongodb conexionMongo;
    private JButton REGISTRARALQUILERButton;
    private JTextField textField1;
    private JComboBox comboBox1;

    public VistaPrincipal() {
        setTitle("DevRental - Registro de Alquiler");
        setSize(450, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        agencia = new Agencia();
        conexionMongo = new ConexionMongodb();

        cargarVehiculos();
        inicializarComponentes();
    }

    private void cargarVehiculos() {
        agencia.agregarVehiculo(
                new Automovil("ABC-123", "Toyota", "Corolla", 40, 4));
        agencia.agregarVehiculo(
                new Automovil("XYZ-999", "Mazda", "CX-5", 65, 4));
        agencia.agregarVehiculo(
                new Motocicleta("MTR-777", "Yamaha", "R3", 25, 300));
    }

    private void inicializarComponentes() {

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblVehiculo = new JLabel("Vehículo:");
        JLabel lblDias = new JLabel("Días de alquiler:");

        comboVehiculos = new JComboBox<>();
        txtDias = new JTextField();
        btnRegistrar = new JButton("Registrar Alquiler");

        // LAMBDA → llenar el JComboBox
        agencia.getInventario().forEach(v -> comboVehiculos.addItem(v));

        panel.add(lblVehiculo);
        panel.add(comboVehiculos);
        panel.add(lblDias);
        panel.add(txtDias);
        panel.add(new JLabel());
        panel.add(btnRegistrar);

        add(panel);

        btnRegistrar.addActionListener(e -> registrarAlquiler());
    }

    private void registrarAlquiler() {

        try {
            Vehiculo vehiculo = (Vehiculo) comboVehiculos.getSelectedItem();
            String diasTexto = txtDias.getText().trim();

            if (vehiculo == null) {
                throw new IllegalArgumentException("Debe seleccionar un vehículo.");
            }

            if (diasTexto.isEmpty()) {
                throw new IllegalArgumentException("El campo días está vacío.");
            }

            int dias = Integer.parseInt(diasTexto);

            if (dias <= 0) {
                throw new IllegalArgumentException("Los días deben ser mayores que 0.");
            }

            String id = UUID.randomUUID().toString();

            Alquiler alquiler = agencia.crearAlquiler(id, vehiculo, dias);

            boolean guardado = conexionMongo.guardarAlquiler(alquiler);

            if (guardado) {
                JOptionPane.showMessageDialog(this,
                        "Alquiler registrado correctamente\nTotal: $" + alquiler.getCostoTotal(),
                        "Éxito",
                        JOptionPane.INFORMATION_MESSAGE);
                txtDias.setText("");
            } else {
                JOptionPane.showMessageDialog(this,
                        "No se pudo guardar el alquiler en MongoDB",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Debe ingresar un número válido para los días",
                    "Error de formato",
                    JOptionPane.ERROR_MESSAGE);

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Validación",
                    JOptionPane.WARNING_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error inesperado: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
