package com.sakila.views;

import com.sakila.controllers.RentalController;
import com.sakila.controllers.CustomerController;
import com.sakila.controllers.InventoryController;
import com.sakila.controllers.StaffController;

import com.sakila.models.Rental;
import com.sakila.models.Customer;
import com.sakila.models.Inventory;
import com.sakila.models.Staff;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Vista para administrar los alquileres de películas.
 */
public class RentalView {

    private final Scanner scanner;
    private final RentalController controller;
    private final CustomerController customerController;
    private final InventoryController inventoryController;
    private final StaffController staffController;

    public RentalView(Scanner scanner) {
        this.scanner = scanner;
        this.controller = new RentalController();
        this.customerController = new CustomerController();
        this.inventoryController = new InventoryController();
        this.staffController = new StaffController();
    }

    public void mostrarMenu() {
        int opcion;

        do {
            System.out.println("\n===== ADMINISTRAR ALQUILERES =====");
            System.out.println("1. Registrar alquiler");
            System.out.println("2. Buscar alquiler por ID");
            System.out.println("3. Listar alquileres");
            System.out.println("4. Buscar por cliente");
            System.out.println("5. Buscar por inventario");
            System.out.println("6. Buscar por empleado");
            System.out.println("7. Actualizar alquiler");
            System.out.println("8. Desactivar alquiler");
            System.out.println("0. Volver al menú principal");
            System.out.print("Seleccione una opción: ");

            opcion = leerEntero();

            switch (opcion) {
                case 1:
                    registrarAlquiler();
                    break;
                case 2:
                    buscarPorId();
                    break;
                case 3:
                    listarAlquileres();
                    break;
                case 4:
                    buscarPorCampo("customer_id");
                    break;
                case 5:
                    buscarPorCampo("inventory_id");
                    break;
                case 6:
                    buscarPorCampo("staff_id");
                    break;
                case 7:
                    actualizarAlquiler();
                    break;
                case 8:
                    desactivarAlquiler();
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

    private Customer seleccionarCliente() {
        ArrayList<Customer> clientes = customerController.get();

        if (clientes.isEmpty()) {
            System.out.println("No hay clientes disponibles.");
            return null;
        }

        System.out.println("\nClientes disponibles:");

        for (Customer cliente : clientes) {
            System.out.println(cliente);
        }

        System.out.print("Introduzca el ID del cliente: ");
        int id = leerEntero();

        for (Customer cliente : clientes) {
            if (cliente.getId() == id) {
                return cliente;
            }
        }

        System.out.println("Cliente no encontrado.");
        return null;
    }

    private Inventory seleccionarInventario() {
        ArrayList<Inventory> inventarios = inventoryController.get();

        if (inventarios.isEmpty()) {
            System.out.println("No hay inventarios disponibles.");
            return null;
        }

        System.out.println("\nInventarios disponibles:");

        for (Inventory inventario : inventarios) {
            System.out.println(inventario);
        }

        System.out.print("Introduzca el ID del inventario: ");
        int id = leerEntero();

        for (Inventory inventario : inventarios) {
            if (inventario.getId() == id) {
                return inventario;
            }
        }

        System.out.println("Inventario no encontrado.");
        return null;
    }

    private Staff seleccionarEmpleado() {
        ArrayList<Staff> empleados = staffController.get();

        if (empleados.isEmpty()) {
            System.out.println("No hay empleados disponibles.");
            return null;
        }

        System.out.println("\nEmpleados disponibles:");

        for (Staff empleado : empleados) {
            System.out.println(empleado);
        }

        System.out.print("Introduzca el ID del empleado: ");
        int id = leerEntero();

        for (Staff empleado : empleados) {
            if (empleado.getId() == id) {
                return empleado;
            }
        }

        System.out.println("Empleado no encontrado.");
        return null;
    }

    private void registrarAlquiler() {
        System.out.println("\n--- REGISTRAR ALQUILER ---");

        Customer cliente = seleccionarCliente();
        if (cliente == null) {
            return;
        }

        Inventory inventario = seleccionarInventario();
        if (inventario == null) {
            return;
        }

        Staff empleado = seleccionarEmpleado();
        if (empleado == null) {
            return;
        }

        Rental alquiler = new Rental(
                null,
                LocalDateTime.now(),
                inventario,
                cliente,
                empleado,
                null,
                null);

        if (controller.post(alquiler)) {
            System.out.println("Alquiler registrado correctamente.");
        } else {
            System.out.println("No se pudo registrar el alquiler.");
        }
    }

    private void buscarPorId() {
        System.out.print("Introduzca el ID del alquiler: ");
        int id = leerEntero();

        Rental alquiler = controller.get(id);

        if (alquiler != null) {
            System.out.println(alquiler);
        } else {
            System.out.println("Alquiler no encontrado.");
        }
    }

    private void listarAlquileres() {
        ArrayList<Rental> alquileres = controller.get();

        if (alquileres.isEmpty()) {
            System.out.println("No hay alquileres disponibles.");
            return;
        }

        for (Rental alquiler : alquileres) {
            System.out.println(alquiler);
        }
    }

    private void buscarPorCampo(String campo) {
        System.out.print("Introduzca el ID correspondiente: ");
        String id = scanner.nextLine();

        ArrayList<Rental> alquileres = controller.get(campo, id);

        if (alquileres.isEmpty()) {
            System.out.println("No se encontraron alquileres.");
            return;
        }

        for (Rental alquiler : alquileres) {
            System.out.println(alquiler);
        }
    }

    private void actualizarAlquiler() {
        System.out.print("ID del alquiler que desea actualizar: ");
        int id = leerEntero();

        Rental alquiler = controller.get(id);

        if (alquiler == null) {
            System.out.println("Alquiler no encontrado.");
            return;
        }

        System.out.println("Alquiler actual: " + alquiler);

        Customer cliente = seleccionarCliente();
        if (cliente == null) {
            return;
        }

        Inventory inventario = seleccionarInventario();
        if (inventario == null) {
            return;
        }

        Staff empleado = seleccionarEmpleado();
        if (empleado == null) {
            return;
        }

        alquiler.setCustomer(cliente);
        alquiler.setInventory(inventario);
        alquiler.setStaff(empleado);

        if (controller.put(alquiler)) {
            System.out.println("Alquiler actualizado correctamente.");
        } else {
            System.out.println("No se pudo actualizar el alquiler.");
        }
    }

    private void desactivarAlquiler() {
        System.out.print("ID del alquiler que desea desactivar: ");
        int id = leerEntero();

        Rental alquiler = controller.get(id);

        if (alquiler == null) {
            System.out.println("Alquiler no encontrado.");
            return;
        }

        if (controller.delete(id)) {
            System.out.println("Alquiler desactivado correctamente.");
        } else {
            System.out.println("No se pudo desactivar el alquiler.");
        }
    }
}