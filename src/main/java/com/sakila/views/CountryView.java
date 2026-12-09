package com.sakila.views;

import com.sakila.controllers.CountryController;
import com.sakila.models.Country;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * Vista encargada de administrar los paises.
 */
public final class CountryView {

    private final Scanner scanner;
    private final CountryController controller;

    public CountryView(Scanner scanner) {
        this.scanner = scanner;
        this.controller = new CountryController();
    }

    public void mostrarMenu() {
        int opcion;

        do {
            System.out.println("\n================================");
            System.out.println("        ADMINISTRAR PAISES");
            System.out.println("================================");
            System.out.println("1. Registrar pais");
            System.out.println("2. Buscar pais por ID");
            System.out.println("3. Listar paises");
            System.out.println("4. Buscar pais");
            System.out.println("5. Actualizar pais");
            System.out.println("6. Desactivar pais");
            System.out.println("0. Volver al menu principal");
            System.out.print("Seleccione una opcion: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                opcion = -1;
            }

            switch (opcion) {
                case 1:
                    registrarPais();
                    break;
                case 2:
                    buscarPorId();
                    break;
                case 3:
                    listarPaises();
                    break;
                case 4:
                    buscarPais();
                    break;
                case 5:
                    actualizarPais();
                    break;
                case 6:
                    desactivarPais();
                    break;
                case 0:
                    System.out.println("Volviendo al menu principal.");
                    break;
                default:
                    System.out.println("Opcion no valida.");
            }

        } while (opcion != 0);
    }

    private void registrarPais() {
        System.out.print("Nombre del pais: ");
        String nombre = scanner.nextLine().trim();

        if (nombre.isEmpty()) {
            System.out.println("El nombre del pais es obligatorio.");
            return;
        }

        Country country = new Country(null, nombre, null);

        if (controller.post(country)) {
            System.out.println("Pais registrado correctamente.");
        } else {
            System.out.println("No se pudo registrar el pais.");
        }
    }

    private void buscarPorId() {
        try {
            System.out.print("ID del pais: ");
            int id = Integer.parseInt(scanner.nextLine());

            Country country = controller.get(id);

            if (country != null) {
                System.out.println(country);
            } else {
                System.out.println("Pais no encontrado.");
            }

        } catch (NumberFormatException e) {
            System.out.println("ID no valido.");
        }
    }

    private void listarPaises() {
        ArrayList<Country> paises = controller.get();

        if (paises.isEmpty()) {
            System.out.println("No hay paises para mostrar.");
            return;
        }

        for (Country country : paises) {
            System.out.println(country);
        }
    }

    private void buscarPais() {
        System.out.print("Escriba el nombre del pais que desea buscar: ");
        String nombre = scanner.nextLine().trim();

        ArrayList<Country> paises = controller.get("country", nombre);

        if (paises.isEmpty()) {
            System.out.println("No se encontraron paises.");
            return;
        }

        for (Country country : paises) {
            System.out.println(country);
        }
    }

    private void actualizarPais() {
        try {
            System.out.print("ID del pais que desea actualizar: ");
            int id = Integer.parseInt(scanner.nextLine());

            Country country = controller.get(id);

            if (country == null) {
                System.out.println("Pais no encontrado.");
                return;
            }

            System.out.print("Nuevo nombre del pais: ");
            String nombre = scanner.nextLine().trim();

            if (nombre.isEmpty()) {
                System.out.println("El nombre del pais es obligatorio.");
                return;
            }

            country.setCountry(nombre);

            if (controller.put(country)) {
                System.out.println("Pais actualizado correctamente.");
            } else {
                System.out.println("No se pudo actualizar el pais.");
            }

        } catch (NumberFormatException e) {
            System.out.println("ID no valido.");
        }
    }

    private void desactivarPais() {
        try {
            System.out.print("ID del pais que desea desactivar: ");
            int id = Integer.parseInt(scanner.nextLine());

            if (controller.delete(id)) {
                System.out.println("Pais desactivado correctamente.");
            } else {
                System.out.println("No se pudo desactivar el pais.");
            }

        } catch (NumberFormatException e) {
            System.out.println("ID no valido.");
        }
    }
}
