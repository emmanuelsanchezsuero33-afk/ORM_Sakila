package com.sakila.views;

import com.sakila.controllers.LanguageController;
import com.sakila.models.Language;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * Vista para administrar los idiomas de Sakila.
 */
public class LanguageView {

    private final Scanner scanner;
    private final LanguageController controller;

    public LanguageView(Scanner scanner) {
        this.scanner = scanner;
        this.controller = new LanguageController();
    }

    public void mostrarMenu() {
        int opcion;

        do {
            System.out.println("\n===== ADMINISTRAR IDIOMAS =====");
            System.out.println("1. Registrar idioma");
            System.out.println("2. Buscar idioma por ID");
            System.out.println("3. Listar idiomas");
            System.out.println("4. Buscar idioma por nombre");
            System.out.println("5. Actualizar idioma");
            System.out.println("6. Desactivar idioma");
            System.out.println("0. Volver al menú principal");
            System.out.print("Seleccione una opción: ");

            opcion = leerEntero();

            switch (opcion) {
                case 1:
                    registrarIdioma();
                    break;
                case 2:
                    buscarPorId();
                    break;
                case 3:
                    listarIdiomas();
                    break;
                case 4:
                    buscarPorNombre();
                    break;
                case 5:
                    actualizarIdioma();
                    break;
                case 6:
                    desactivarIdioma();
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

    private void registrarIdioma() {
        System.out.print("Nombre del idioma: ");
        String nombre = scanner.nextLine();

        Language idioma = new Language(null, nombre, null);

        if (controller.post(idioma)) {
            System.out.println("Idioma registrado correctamente.");
        } else {
            System.out.println("No se pudo registrar el idioma.");
        }
    }

    private void buscarPorId() {
        System.out.print("Introduzca el ID del idioma: ");
        int id = leerEntero();

        Language idioma = controller.get(id);

        if (idioma != null) {
            System.out.println(idioma);
        } else {
            System.out.println("Idioma no encontrado.");
        }
    }

    private void listarIdiomas() {
        ArrayList<Language> idiomas = controller.get();

        if (idiomas.isEmpty()) {
            System.out.println("No hay idiomas disponibles.");
            return;
        }

        for (Language idioma : idiomas) {
            System.out.println(idioma);
        }
    }

    private void buscarPorNombre() {
        System.out.print("Introduzca el nombre del idioma: ");
        String nombre = scanner.nextLine();

        ArrayList<Language> idiomas = controller.get("name", nombre);

        if (idiomas.isEmpty()) {
            System.out.println("No se encontraron idiomas.");
            return;
        }

        for (Language idioma : idiomas) {
            System.out.println(idioma);
        }
    }

    private void actualizarIdioma() {
        System.out.print("ID del idioma que desea actualizar: ");
        int id = leerEntero();

        Language idioma = controller.get(id);

        if (idioma == null) {
            System.out.println("Idioma no encontrado.");
            return;
        }

        System.out.println("Idioma actual: " + idioma);
        System.out.print("Introduzca el nuevo nombre: ");
        String nombre = scanner.nextLine();

        idioma.setName(nombre);

        if (controller.put(idioma)) {
            System.out.println("Idioma actualizado correctamente.");
        } else {
            System.out.println("No se pudo actualizar el idioma.");
        }
    }

    private void desactivarIdioma() {
        System.out.print("ID del idioma que desea desactivar: ");
        int id = leerEntero();

        if (controller.delete(id)) {
            System.out.println("Idioma desactivado correctamente.");
        } else {
            System.out.println("No se pudo desactivar el idioma.");
        }
    }
}
