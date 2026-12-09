package com.sakila.views;

import com.sakila.controllers.StoreController;
import com.sakila.controllers.StaffController;
import com.sakila.controllers.AddressController;
import com.sakila.models.Store;
import com.sakila.models.Staff;
import com.sakila.models.Address;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * Vista para administrar las tiendas de Sakila.
 */
public class StoreView {

    private final Scanner scanner;
    private final StoreController controller;
    private final StaffController staffController;
    private final AddressController addressController;

    public StoreView(Scanner scanner) {
        this.scanner = scanner;
        this.controller = new StoreController();
        this.staffController = new StaffController();
        this.addressController = new AddressController();
    }

    public void mostrarMenu() {
        int opcion;

        do {
            System.out.println("\n===== ADMINISTRAR TIENDAS =====");
            System.out.println("1. Registrar tienda");
            System.out.println("2. Buscar tienda por ID");
            System.out.println("3. Listar tiendas");
            System.out.println("4. Buscar tienda por ID de encargado");
            System.out.println("5. Actualizar tienda");
            System.out.println("6. Desactivar tienda");
            System.out.println("0. Volver al menú principal");
            System.out.print("Seleccione una opción: ");

            opcion = leerEntero();

            switch (opcion) {
                case 1:
                    registrarTienda();
                    break;
                case 2:
                    buscarPorId();
                    break;
                case 3:
                    listarTiendas();
                    break;
                case 4:
                    buscarPorEncargado();
                    break;
                case 5:
                    actualizarTienda();
                    break;
                case 6:
                    desactivarTienda();
                    break;
                case 0:
                    System.out.println("Volviendo al menú principal...");
                    break;
                default:
                    System.out.println("Opción no válida.");
            }

        } while (opcion != 0);
    }

    private int leerEntero() {
        while (!scanner.hasNextInt()) {
            System.out.print("Introduzca un número válido: ");
            scanner.nextLine();
        }

        int numero = scanner.nextInt();
        scanner.nextLine();
        return numero;
    }

    private Staff seleccionarEncargado() {
        ArrayList<Staff> empleados = staffController.get();

        if (empleados.isEmpty()) {
            System.out.println("No hay empleados disponibles.");
            return null;
        }

        System.out.println("\nEmpleados disponibles:");

        for (Staff empleado : empleados) {
            System.out.println(empleado);
        }

        System.out.print("Introduzca el ID del encargado: ");
        int id = leerEntero();

        for (Staff empleado : empleados) {
            if (empleado.getId() == id) {
                return empleado;
            }
        }

        System.out.println("Empleado no encontrado.");
        return null;
    }

    private Address seleccionarDireccion() {
        ArrayList<Address> direcciones = addressController.get();

        if (direcciones.isEmpty()) {
            System.out.println("No hay direcciones disponibles.");
            return null;
        }

        System.out.println("\nDirecciones disponibles:");

        for (Address direccion : direcciones) {
            System.out.println(direccion);
        }

        System.out.print("Introduzca el ID de la dirección: ");
        int id = leerEntero();

        for (Address direccion : direcciones) {
            if (direccion.getId() == id) {
                return direccion;
            }
        }

        System.out.println("Dirección no encontrada.");
        return null;
    }

    private void registrarTienda() {
        System.out.println("\n--- REGISTRAR TIENDA ---");

        Staff encargado = seleccionarEncargado();

        if (encargado == null) {
            return;
        }

        Address direccion = seleccionarDireccion();

        if (direccion == null) {
            return;
        }

        Store tienda = new Store(null, encargado, direccion, null);

        if (controller.post(tienda)) {
            System.out.println("Tienda registrada correctamente.");
        } else {
            System.out.println("No se pudo registrar la tienda.");
        }
    }

    private void buscarPorId() {
        System.out.print("Introduzca el ID de la tienda: ");
        int id = leerEntero();

        Store tienda = controller.get(id);

        if (tienda != null) {
            System.out.println(tienda);
        } else {
            System.out.println("Tienda no encontrada.");
        }
    }

    private void listarTiendas() {
        ArrayList<Store> tiendas = controller.get();

        if (tiendas.isEmpty()) {
            System.out.println("No hay tiendas disponibles.");
            return;
        }

        for (Store tienda : tiendas) {
            System.out.println(tienda);
        }
    }

    private void buscarPorEncargado() {
        System.out.print("Introduzca el ID del encargado: ");
        String id = scanner.nextLine();

        ArrayList<Store> tiendas = controller.get("manager_staff_id", id);

        if (tiendas.isEmpty()) {
            System.out.println("No se encontraron tiendas.");
            return;
        }

        for (Store tienda : tiendas) {
            System.out.println(tienda);
        }
    }

    private void actualizarTienda() {
        System.out.print("ID de la tienda que desea actualizar: ");
        int id = leerEntero();

        Store tienda = controller.get(id);

        if (tienda == null) {
            System.out.println("Tienda no encontrada.");
            return;
        }

        System.out.println("Tienda actual: " + tienda);

        Staff encargado = seleccionarEncargado();

        if (encargado == null) {
            return;
        }

        Address direccion = seleccionarDireccion();

        if (direccion == null) {
            return;
        }

        tienda.setManagerStaff(encargado);
        tienda.setAddress(direccion);

        if (controller.put(tienda)) {
            System.out.println("Tienda actualizada correctamente.");
        } else {
            System.out.println("No se pudo actualizar la tienda.");
        }
    }

    private void desactivarTienda() {
        System.out.print("ID de la tienda que desea desactivar: ");
        int id = leerEntero();

        if (controller.delete(id)) {
            System.out.println("Tienda desactivada correctamente.");
        } else {
            System.out.println("No se pudo desactivar la tienda.");
        }
    }
}
