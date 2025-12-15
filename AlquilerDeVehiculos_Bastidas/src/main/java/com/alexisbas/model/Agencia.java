package com.alexisbas.model;

import java.util.ArrayList;
import java.util.List;

public class Agencia {

    private List<Vehiculo> inventario;
    private List<Alquiler> alquileres;

    public Agencia() {
        inventario = new ArrayList<>();
        alquileres = new ArrayList<>();
    }

    public void agregarVehiculo(Vehiculo vehiculo) {
        if (vehiculo != null) {
            inventario.add(vehiculo);
        }
    }

    public List<Vehiculo> getInventario() {
        return inventario;
    }

    public Vehiculo buscarVehiculoPorPlaca(String placa) {
        return inventario.stream()
                .filter(v -> v.getPlaca().equalsIgnoreCase(placa))
                .findFirst()
                .orElse(null);
    }

    public Alquiler crearAlquiler(String id, Vehiculo vehiculo, int dias) {
        Alquiler alquiler = new Alquiler(id, vehiculo, dias);
        alquileres.add(alquiler);
        return alquiler;
    }

    public List<Alquiler> getAlquileres() {
        return alquileres;
    }
}
