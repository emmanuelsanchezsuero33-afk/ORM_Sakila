package com.sakila.views;

import com.sakila.controllers.StaffController;
import com.sakila.controllers.AddressController;
import com.sakila.controllers.StoreController;
import com.sakila.models.Staff;
import com.sakila.models.Address;
import com.sakila.models.Store;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * Vista para administrar los empleados de Sakila.
 */
public class StaffView {

    private final Scanner scanner;
    private final StaffController controller;
    private final AddressController addressController;
    private final StoreController storeController;

    public StaffView(Scanner scanner) {
        this.scanner = scanner;
        this.controller = new StaffController();
        this.addressController = new AddressController();
        this.storeController = new StoreController();
    }

    public void mostrarMenu() {
        int opcion;

        do {
            System.out.println("\n===== ADMINISTRAR EMPLEADOS =====");
            System.out.println("1. Registrar empleado");
            System.out.println("2. Buscar empleado por ID");
            System.out.println("3. Listar empleados");
            System.out.println("4. Buscar empleado por nombre");
            System.out.println("5. Actualizar empleado");
            System.out.println("6. Desactivar empleado");
            System.out.println("0. Volver al menú principal");
            System.out.print("Seleccione una opción: ");

            opcion = leerEntero();

            switch (opcion) {
                case 1:
                    registrarEmpleado();
                    break;
                case 2:
                    buscarPorId();
                    break;
                case 3:
                    listarEmpleados();
                    break;
                case 4:
                    buscarPorNombre();
                    break;
                case 5:
                    actualizarEmpleado();
                    break;
                case 6:
                    desactivarEmpleado();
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

    private Address seleccionarDireccion() {
        ArrayList<Address> direcciones = addressController.get();

        if (direcciones.isEmpty()) {
            System.out.println("No hay direcciones disponibles.");
            return null;
        }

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

    private Store seleccionarTienda() {
        ArrayList<Store> tiendas = storeController.get();

        if (tiendas.isEmpty()) {
            System.out.println("No hay tiendas disponibles.");
            return null;
        }

        System.out.println("\nTiendas disponibles:");

        for (Store tienda : tiendas) {
            System.out.println(tienda);
        }

        System.out.print("Introduzca el ID de la tienda: ");
        int id = leerEntero();

        for (Store tienda : tiendas) {
            if (tienda.getId() == id) {
                return tienda;
            }
        }

        System.out.println("Tienda no encontrada.");
        return null;
    }

    private void registrarEmpleado() {
        System.out.println("\n--- REGISTRAR EMPLEADO ---");

        System.out.print("Nombre: ");
        String nombre = scanner.nextLine();

        System.out.print("Apellido: ");
        String apellido = scanner.nextLine();

        System.out.print("Correo electrónico: ");
        String email = scanner.nextLine();

        System.out.print("Nombre de usuario: ");
        String username = scanner.nextLine();

        System.out.print("Contraseña: ");
        String password = scanner.nextLine();

        Address direccion = seleccionarDireccion();

        if (direccion == null) {
            return;
        }

        Store tienda = seleccionarTienda();

        if (tienda == null) {
            return;
        }

        Staff empleado = new Staff(
                null,
                nombre,
                apellido,
                direccion,
                email,
                tienda,
                true,
                username,
                password,
                null);

        if (controller.post(empleado)) {
            System.out.println("Empleado registrado correctamente.");
        } else {
            System.out.println("No se pudo registrar el empleado.");
        }
    }

    private void buscarPorId() {
        System.out.print("Introduzca el ID del empleado: ");
        int id = leerEntero();

        Staff empleado = controller.get(id);

        if (empleado != null) {
            System.out.println(empleado);
        } else {
            System.out.println("Empleado no encontrado.");
        }
    }

    private void listarEmpleados() {
        ArrayList<Staff> empleados = controller.get();

        if (empleados.isEmpty()) {
            System.out.println("No hay empleados disponibles.");
            return;
        }

        for (Staff empleado : empleados) {
            System.out.println(empleado);
        }
    }

    private void buscarPorNombre() {
        System.out.print("Introduzca el nombre que desea buscar: ");
        String nombre = scanner.nextLine();

        ArrayList<Staff> empleados = controller.get("first_name", nombre);

        if (empleados.isEmpty()) {
            System.out.println("No se encontraron empleados.");
            return;
        }

        for (Staff empleado : empleados) {
            System.out.println(empleado);
        }
    }

    private void actualizarEmpleado() {
        System.out.print("ID del empleado que desea actualizar: ");
        int id = leerEntero();

        Staff empleado = controller.get(id);

        if (empleado == null) {
            System.out.println("Empleado no encontrado.");
            return;
        }

        System.out.println("Empleado actual: " + empleado);

        System.out.print("Nuevo nombre: ");
        empleado.setFirstName(scanner.nextLine());

        System.out.print("Nuevo apellido: ");
        empleado.setLastName(scanner.nextLine());

        System.out.print("Nuevo correo: ");
        empleado.setEmail(scanner.nextLine());

        System.out.print("Nuevo nombre de usuario: ");
        empleado.setUsername(scanner.nextLine());

        System.out.print("Nueva contraseña: ");
        empleado.setPassword(scanner.nextLine());

        Address direccion = seleccionarDireccion();

        if (direccion == null) {
            return;
        }

        Store tienda = seleccionarTienda();

        if (tienda == null) {
            return;
        }

        empleado.setAddress(direccion);
        empleado.setStore(tienda);

        if (controller.put(empleado)) {
            System.out.println("Empleado actualizado correctamente.");
        } else {
            System.out.println("No se pudo actualizar el empleado.");
        }
    }

    private void desactivarEmpleado() {
        System.out.print("ID del empleado que desea desactivar: ");
        int id = leerEntero();

        if (controller.delete(id)) {
            System.out.println("Empleado desactivado correctamente.");
        } else {
            System.out.println("No se pudo desactivar el empleado.");
        }
    }
}