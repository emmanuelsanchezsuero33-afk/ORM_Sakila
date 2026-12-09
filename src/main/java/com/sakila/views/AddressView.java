package com.sakila.views;

import com.sakila.controllers.AddressController;
import com.sakila.controllers.CityController;
import com.sakila.models.Address;
import com.sakila.models.City;

import java.util.ArrayList;
import java.util.Scanner;

public final class AddressView {

    private final Scanner scanner;
    private final AddressController controller;
    private final CityController cityController;

    public AddressView(Scanner scanner) {
        this.scanner = scanner;
        this.controller = new AddressController();
        this.cityController = new CityController();
    }

    public void mostrarMenu() {
        int opcion;

        do {
            System.out.println("\n===== ADMINISTRAR DIRECCIONES =====");
            System.out.println("1. Registrar dirección");
            System.out.println("2. Buscar dirección por ID");
            System.out.println("3. Listar direcciones");
            System.out.println("4. Buscar dirección");
            System.out.println("5. Actualizar dirección");
            System.out.println("6. Desactivar dirección");
            System.out.println("0. Volver al menú principal");
            System.out.print("Seleccione una opción: ");

            opcion = leerEntero();

            switch (opcion) {
                case 1:
                    registrarDireccion();
                    break;
                case 2:
                    buscarDireccion();
                    break;
                case 3:
                    listarDirecciones();
                    break;
                case 4:
                    buscarDireccionPorCampo();
                    break;
                case 5:
                    actualizarDireccion();
                    break;
                case 6:
                    desactivarDireccion();
                    break;
                case 0:
                    System.out.println("Volviendo al menú principal...");
                    break;
                default:
                    System.out.println("Opción no válida.");
            }

        } while (opcion != 0);
    }

    private void registrarDireccion() {
        System.out.println("\n===== REGISTRAR DIRECCIÓN =====");

        City city = seleccionarCiudad();
        if (city == null) {
            return;
        }

        System.out.print("Dirección: ");
        String address = scanner.nextLine();

        System.out.print("Dirección adicional: ");
        String address2 = scanner.nextLine();

        System.out.print("Distrito: ");
        String district = scanner.nextLine();

        System.out.print("Código postal: ");
        String postalCode = scanner.nextLine();

        System.out.print("Teléfono: ");
        String phone = scanner.nextLine();
        System.out.print("Ubicación geográfica (POINT): ");
        String location = scanner.nextLine();
        Address nueva = new Address(
                null, address, address2, district,
                city, postalCode, phone, location, null);

        if (controller.post(nueva)) {
            System.out.println("Dirección registrada correctamente.");
        } else {
            System.out.println("No se pudo registrar la dirección.");
        }
    }

    private void buscarDireccion() {
        System.out.print("Introduzca el ID de la dirección: ");
        int id = leerEntero();

        Address address = controller.get(id);

        if (address != null) {
            System.out.println(address);
        } else {
            System.out.println("Dirección no encontrada.");
        }
    }

    private void listarDirecciones() {
        ArrayList<Address> direcciones = controller.get();

        if (direcciones.isEmpty()) {
            System.out.println("No hay direcciones registradas.");
            return;
        }

        for (Address address : direcciones) {
            System.out.println(address);
        }
    }

    private void buscarDireccionPorCampo() {
        System.out.println("Buscar por:");
        System.out.println("1. Dirección");
        System.out.println("2. Distrito");
        System.out.println("3. Código postal");
        System.out.println("4. Teléfono");
        System.out.print("Seleccione: ");

        int opcion = leerEntero();
        String campo;

        switch (opcion) {
            case 1:
                campo = "address";
                break;
            case 2:
                campo = "district";
                break;
            case 3:
                campo = "postal_code";
                break;
            case 4:
                campo = "phone";
                break;
            default:
                System.out.println("Opción no válida.");
                return;
        }

        System.out.print("Introduzca el valor a buscar: ");
        String valor = scanner.nextLine();

        ArrayList<Address> resultados = controller.get(campo, valor);

        if (resultados.isEmpty()) {
            System.out.println("No se encontraron direcciones.");
        } else {
            for (Address address : resultados) {
                System.out.println(address);
            }
        }
    }

    private void actualizarDireccion() {
        System.out.print("ID de la dirección que desea actualizar: ");
        int id = leerEntero();

        Address address = controller.get(id);

        if (address == null) {
            System.out.println("Dirección no encontrada.");
            return;
        }

        System.out.print("Nueva dirección: ");
        address.setAddress(scanner.nextLine());

        System.out.print("Dirección adicional: ");
        address.setAddress2(scanner.nextLine());

        System.out.print("Nuevo distrito: ");
        address.setDistrict(scanner.nextLine());

        City city = seleccionarCiudad();
        if (city == null) {
            return;
        }
        address.setCity(city);

        System.out.print("Nuevo código postal: ");
        address.setPostalCode(scanner.nextLine());

        System.out.print("Nuevo teléfono: ");
        address.setPhone(scanner.nextLine());

        if (controller.put(address)) {
            System.out.println("Dirección actualizada correctamente.");
        } else {
            System.out.println("No se pudo actualizar la dirección.");
        }
    }

    private void desactivarDireccion() {
        System.out.print("ID de la dirección que desea desactivar: ");
        int id = leerEntero();

        if (controller.delete(id)) {
            System.out.println("Dirección desactivada correctamente.");
        } else {
            System.out.println("No se pudo desactivar la dirección.");
        }
    }

    private City seleccionarCiudad() {
        ArrayList<City> ciudades = cityController.get();

        if (ciudades.isEmpty()) {
            System.out.println("No hay ciudades disponibles.");
            return null;
        }

        System.out.println("\n===== CIUDADES DISPONIBLES =====");
        for (City city : ciudades) {
            System.out.println(city.getId() + " - " + city.getCity());
        }

        System.out.print("Introduzca el ID de la ciudad: ");
        int id = leerEntero();

        for (City city : ciudades) {
            if (city.getId() == id) {
                return city;
            }
        }

        System.out.println("ID de ciudad no válido.");
        return null;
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
}
