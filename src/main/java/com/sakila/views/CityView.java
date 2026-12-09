package com.sakila.views;

import com.sakila.controllers.CityController;
import com.sakila.controllers.CountryController;
import com.sakila.models.City;
import com.sakila.models.Country;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * Vista encargada de administrar las ciudades.
 */
public final class CityView {

    private final Scanner scanner;
    private final CityController controller;
    private final CountryController countryController;

    public CityView(Scanner scanner) {
        this.scanner = scanner;
        this.controller = new CityController();
        this.countryController = new CountryController();
    }

    public void mostrarMenu() {
        int opcion;

        do {
            System.out.println("\n================================");
            System.out.println("       ADMINISTRAR CIUDADES");
            System.out.println("================================");
            System.out.println("1. Registrar ciudad");
            System.out.println("2. Buscar ciudad por ID");
            System.out.println("3. Listar ciudades");
            System.out.println("4. Buscar ciudad por nombre");
            System.out.println("5. Actualizar ciudad");
            System.out.println("6. Desactivar ciudad");
            System.out.println("0. Volver al menu principal");
            System.out.print("Seleccione una opcion: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                opcion = -1;
            }

            switch (opcion) {
                case 1:
                    registrarCiudad();
                    break;
                case 2:
                    buscarPorId();
                    break;
                case 3:
                    listarCiudades();
                    break;
                case 4:
                    buscarCiudad();
                    break;
                case 5:
                    actualizarCiudad();
                    break;
                case 6:
                    desactivarCiudad();
                    break;
                case 0:
                    System.out.println("Volviendo al menu principal.");
                    break;
                default:
                    System.out.println("Opcion no valida.");
            }

        } while (opcion != 0);
    }

    private void registrarCiudad() {
        System.out.print("Nombre de la ciudad: ");
        String nombre = scanner.nextLine().trim();

        if (nombre.isEmpty()) {
            System.out.println("El nombre de la ciudad es obligatorio.");
            return;
        }

        Country country = seleccionarPais();

        if (country == null) {
            return;
        }

        City city = new City(null, nombre, country, null);

        if (controller.post(city)) {
            System.out.println("Ciudad registrada correctamente.");
        } else {
            System.out.println("No se pudo registrar la ciudad.");
        }
    }

    private Country seleccionarPais() {
        System.out.println("\nPaises disponibles:");

        ArrayList<Country> paises = countryController.get();

        if (paises.isEmpty()) {
            System.out.println("No hay paises disponibles.");
            return null;
        }

        for (Country country : paises) {
            System.out.println(country.getId() + " - " + country.getCountry());
        }

        try {
            System.out.print("ID del pais: ");
            int id = Integer.parseInt(scanner.nextLine());

            Country country = countryController.get(id);

            if (country == null) {
                System.out.println("Pais no encontrado o desactivado.");
            }

            return country;

        } catch (NumberFormatException e) {
            System.out.println("ID de pais no valido.");
            return null;
        }
    }

    private void buscarPorId() {
        try {
            System.out.print("ID de la ciudad: ");
            int id = Integer.parseInt(scanner.nextLine());

            City city = controller.get(id);

            if (city != null) {
                System.out.println(city);
            } else {
                System.out.println("Ciudad no encontrada.");
            }

        } catch (NumberFormatException e) {
            System.out.println("ID no valido.");
        }
    }

    private void listarCiudades() {
        ArrayList<City> ciudades = controller.get();

        if (ciudades.isEmpty()) {
            System.out.println("No hay ciudades para mostrar.");
            return;
        }

        for (City city : ciudades) {
            System.out.println(city);
        }
    }

    private void buscarCiudad() {
        System.out.print("Escriba el nombre de la ciudad: ");
        String nombre = scanner.nextLine().trim();

        ArrayList<City> ciudades = controller.get("city", nombre);

        if (ciudades.isEmpty()) {
            System.out.println("No se encontraron ciudades.");
            return;
        }

        for (City city : ciudades) {
            System.out.println(city);
        }
    }

    private void actualizarCiudad() {
        try {
            System.out.print("ID de la ciudad que desea actualizar: ");
            int id = Integer.parseInt(scanner.nextLine());

            City city = controller.get(id);

            if (city == null) {
                System.out.println("Ciudad no encontrada.");
                return;
            }

            System.out.print("Nuevo nombre de la ciudad: ");
            String nombre = scanner.nextLine().trim();

            if (nombre.isEmpty()) {
                System.out.println("El nombre de la ciudad es obligatorio.");
                return;
            }

            Country country = seleccionarPais();

            if (country == null) {
                return;
            }

            city.setCity(nombre);
            city.setCountry(country);

            if (controller.put(city)) {
                System.out.println("Ciudad actualizada correctamente.");
            } else {
                System.out.println("No se pudo actualizar la ciudad.");
            }

        } catch (NumberFormatException e) {
            System.out.println("ID no valido.");
        }
    }

    private void desactivarCiudad() {
        try {
            System.out.print("ID de la ciudad que desea desactivar: ");
            int id = Integer.parseInt(scanner.nextLine());

            if (controller.delete(id)) {
                System.out.println("Ciudad desactivada correctamente.");
            } else {
                System.out.println("No se pudo desactivar la ciudad.");
            }

        } catch (NumberFormatException e) {
            System.out.println("ID no valido.");
        }
    }
}
