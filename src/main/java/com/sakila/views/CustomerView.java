package com.sakila.views;

import com.sakila.controllers.CustomerController;
import com.sakila.models.Address;
import com.sakila.models.Customer;
import com.sakila.models.Store;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Vista encargada de administrar los clientes.
 */
public final class CustomerView {

    private final Scanner scanner;
    private final CustomerController controller;

    public CustomerView(Scanner scanner) {
        this.scanner = scanner;
        this.controller = new CustomerController();
    }

    public void mostrarMenu() {
        int opcion;

        do {
            System.out.println("\n================================");
            System.out.println("       ADMINISTRAR CLIENTES");
            System.out.println("================================");
            System.out.println("1. Registrar cliente");
            System.out.println("2. Buscar cliente por ID");
            System.out.println("3. Listar clientes");
            System.out.println("4. Buscar cliente");
            System.out.println("5. Actualizar cliente");
            System.out.println("6. Desactivar cliente");
            System.out.println("0. Volver al menu principal");
            System.out.print("Seleccione una opcion: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                opcion = -1;
            }

            switch (opcion) {
                case 1:
                    registrarCliente();
                    break;
                case 2:
                    buscarPorId();
                    break;
                case 3:
                    listarClientes();
                    break;
                case 4:
                    buscarCliente();
                    break;
                case 5:
                    actualizarCliente();
                    break;
                case 6:
                    desactivarCliente();
                    break;
                case 0:
                    System.out.println("Volviendo al menu principal.");
                    break;
                default:
                    System.out.println("Opcion no valida.");
            }

        } while (opcion != 0);
    }

    private void registrarCliente() {
        try {
            System.out.print("ID de la tienda: ");
            int storeId = Integer.parseInt(scanner.nextLine());

            System.out.print("ID de la direccion: ");
            int addressId = Integer.parseInt(scanner.nextLine());

            System.out.print("Nombre: ");
            String firstName = scanner.nextLine().trim();

            System.out.print("Apellido: ");
            String lastName = scanner.nextLine().trim();

            System.out.print("Correo electronico: ");
            String email = scanner.nextLine().trim();

            if (firstName.isEmpty() || lastName.isEmpty()
                    || email.isEmpty()) {
                System.out.println("Los datos no pueden estar vacios.");
                return;
            }

            Store store = new Store(storeId, null, null, null);
            Address address = new Address(
                    addressId, null, null, null,
                    null, null, null, null, null);

            Customer customer = new Customer(
                    null, store, firstName, lastName,
                    email, address, true,
                    LocalDateTime.now(), LocalDateTime.now());

            if (controller.post(customer)) {
                System.out.println("Cliente registrado correctamente.");
            } else {
                System.out.println("No se pudo registrar el cliente.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Los IDs deben ser numeros.");
        }
    }

    private void buscarPorId() {
        System.out.print("ID del cliente: ");

        try {
            int id = Integer.parseInt(scanner.nextLine());
            Customer customer = controller.get(id);

            if (customer != null) {
                System.out.println(customer);
            } else {
                System.out.println("Cliente no encontrado.");
            }

        } catch (NumberFormatException e) {
            System.out.println("ID no valido.");
        }
    }

    private void listarClientes() {
        ArrayList<Customer> clientes = controller.get();

        if (clientes.isEmpty()) {
            System.out.println("No hay clientes para mostrar.");
            return;
        }

        for (Customer customer : clientes) {
            System.out.println(customer);
        }
    }

    private void buscarCliente() {
        System.out.println("Buscar por:");
        System.out.println("1. Nombre");
        System.out.println("2. Apellido");
        System.out.println("3. Correo electronico");
        System.out.print("Seleccione: ");

        String campo;

        switch (scanner.nextLine()) {
            case "1":
                campo = "first_name";
                break;
            case "2":
                campo = "last_name";
                break;
            case "3":
                campo = "email";
                break;
            default:
                System.out.println("Opcion no valida.");
                return;
        }

        System.out.print("Texto que desea buscar: ");
        String valor = scanner.nextLine();

        ArrayList<Customer> clientes = controller.get(campo, valor);

        if (clientes.isEmpty()) {
            System.out.println("No se encontraron clientes.");
            return;
        }

        for (Customer customer : clientes) {
            System.out.println(customer);
        }
    }

    private void actualizarCliente() {
        System.out.print("ID del cliente que desea actualizar: ");

        try {
            int id = Integer.parseInt(scanner.nextLine());
            Customer customer = controller.get(id);

            if (customer == null) {
                System.out.println("Cliente no encontrado.");
                return;
            }

            System.out.print("Nuevo nombre: ");
            String nombre = scanner.nextLine().trim();

            System.out.print("Nuevo apellido: ");
            String apellido = scanner.nextLine().trim();

            System.out.print("Nuevo correo: ");
            String correo = scanner.nextLine().trim();

            if (nombre.isEmpty() || apellido.isEmpty()
                    || correo.isEmpty()) {
                System.out.println("Los datos no pueden estar vacios.");
                return;
            }

            customer.setFirstName(nombre);
            customer.setLastName(apellido);
            customer.setEmail(correo);

            if (controller.put(customer)) {
                System.out.println("Cliente actualizado correctamente.");
            } else {
                System.out.println("No se pudo actualizar el cliente.");
            }

        } catch (NumberFormatException e) {
            System.out.println("ID no valido.");
        }
    }

    private void desactivarCliente() {
        System.out.print("ID del cliente que desea desactivar: ");

        try {
            int id = Integer.parseInt(scanner.nextLine());

            if (controller.delete(id)) {
                System.out.println("Cliente desactivado correctamente.");
            } else {
                System.out.println("No se pudo desactivar el cliente.");
            }

        } catch (NumberFormatException e) {
            System.out.println("ID no valido.");
        }
    }
}
