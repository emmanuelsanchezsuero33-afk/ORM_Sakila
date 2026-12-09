package com.sakila.views;

import com.sakila.controllers.FilmController;
import com.sakila.controllers.FilmTextController;
import com.sakila.models.Film;
import com.sakila.models.FilmText;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * Vista para administrar los textos descriptivos de las películas.
 */
public class FilmTextView {

    private final Scanner scanner;
    private final FilmTextController controlador;
    private final FilmController filmController;

    public FilmTextView(Scanner scanner) {
        this.scanner = scanner;
        this.controlador = new FilmTextController();
        this.filmController = new FilmController();
    }

    public void mostrarMenu() {
        int opcion;

        do {
            System.out.println("\n===== ADMINISTRAR TEXTOS DE PELÍCULAS =====");
            System.out.println("1. Registrar texto");
            System.out.println("2. Buscar texto por ID");
            System.out.println("3. Listar textos");
            System.out.println("4. Buscar por título");
            System.out.println("5. Buscar por descripción");
            System.out.println("6. Actualizar texto");
            System.out.println("7. Desactivar texto");
            System.out.println("0. Volver al menú principal");
            System.out.print("Seleccione una opción: ");

            opcion = leerEntero();

            try {
                switch (opcion) {
                    case 1:
                        registrar();
                        break;
                    case 2:
                        buscarPorId();
                        break;
                    case 3:
                        listar();
                        break;
                    case 4:
                        buscarPorTitulo();
                        break;
                    case 5:
                        buscarPorDescripcion();
                        break;
                    case 6:
                        actualizar();
                        break;
                    case 7:
                        desactivar();
                        break;
                    case 0:
                        System.out.println("Volviendo al menú principal...");
                        break;
                    default:
                        System.out.println("Opción no válida.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }

        } while (opcion != 0);
    }

    private void registrar() {
        System.out.println("\n--- REGISTRAR TEXTO ---");

        System.out.print("Introduzca el ID de la película: ");
        int filmId = leerEntero();

        Film film = filmController.get(filmId);

        if (film == null) {
            System.out.println("Película no encontrada.");
            return;
        }

        if (controlador.get(filmId) != null) {
            System.out.println("Esta película ya tiene un texto registrado.");
            return;
        }

        System.out.print("Introduzca el título: ");
        String title = scanner.nextLine();

        System.out.print("Introduzca la descripción: ");
        String description = scanner.nextLine();

        FilmText texto = new FilmText(
                filmId, title, description, film);

        if (controlador.post(texto)) {
            System.out.println("Texto registrado correctamente.");
        } else {
            System.out.println("No se pudo registrar el texto.");
        }
    }

    private void buscarPorId() {
        System.out.println("\n--- BUSCAR TEXTO POR ID ---");

        System.out.print("Introduzca el ID de la película: ");
        int filmId = leerEntero();

        FilmText texto = controlador.get(filmId);
        mostrarTexto(texto);
    }

    private void listar() {
        System.out.println("\n--- LISTA DE TEXTOS ---");

        ArrayList<FilmText> textos = controlador.get();

        if (textos.isEmpty()) {
            System.out.println("No hay textos registrados.");
            return;
        }

        for (FilmText texto : textos) {
            mostrarTexto(texto);
        }
    }

    private void buscarPorTitulo() {
        System.out.print("Introduzca el título que desea buscar: ");
        String titulo = scanner.nextLine();

        ArrayList<FilmText> textos = controlador.get("title", titulo);

        mostrarLista(textos);
    }

    private void buscarPorDescripcion() {
        System.out.print("Introduzca una palabra de la descripción: ");
        String descripcion = scanner.nextLine();

        ArrayList<FilmText> textos = controlador.get("description", descripcion);

        mostrarLista(textos);
    }

    private void actualizar() {
        System.out.println("\n--- ACTUALIZAR TEXTO ---");

        System.out.print("Introduzca el ID de la película: ");
        int filmId = leerEntero();

        FilmText texto = controlador.get(filmId);

        if (texto == null) {
            System.out.println("Texto no encontrado.");
            return;
        }

        System.out.println("Título actual: " + texto.getTitle());
        System.out.print("Nuevo título: ");
        texto.setTitle(scanner.nextLine());

        System.out.println("Descripción actual: " + texto.getDescription());
        System.out.print("Nueva descripción: ");
        texto.setDescription(scanner.nextLine());

        if (controlador.put(texto)) {
            System.out.println("Texto actualizado correctamente.");
            mostrarTexto(controlador.get(filmId));
        } else {
            System.out.println("No se pudo actualizar el texto.");
        }
    }

    private void desactivar() {
        System.out.println("\n--- DESACTIVAR TEXTO ---");

        System.out.print("Introduzca el ID de la película: ");
        int filmId = leerEntero();

        if (controlador.get(filmId) == null) {
            System.out.println("Texto no encontrado.");
            return;
        }

        if (controlador.delete(filmId)) {
            System.out.println("Texto desactivado correctamente.");
        } else {
            System.out.println("No se pudo desactivar el texto.");
        }
    }

    private void mostrarLista(ArrayList<FilmText> textos) {
        if (textos.isEmpty()) {
            System.out.println("No se encontraron textos.");
            return;
        }

        for (FilmText texto : textos) {
            mostrarTexto(texto);
        }
    }

    private void mostrarTexto(FilmText texto) {
        if (texto == null) {
            System.out.println("Texto no encontrado.");
            return;
        }

        System.out.println(texto);
    }

    private int leerEntero() {
        while (!scanner.hasNextInt()) {
            System.out.print("Introduzca un número válido: ");
            scanner.next();
        }

        int numero = scanner.nextInt();
        scanner.nextLine();
        return numero;
    }
}
