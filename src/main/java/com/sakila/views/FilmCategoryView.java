package com.sakila.views;

import com.sakila.controllers.CategoryController;
import com.sakila.controllers.FilmCategoryController;
import com.sakila.controllers.FilmController;
import com.sakila.models.Category;
import com.sakila.models.Film;
import com.sakila.models.FilmCategory;
import com.sakila.models.FilmCategoryId;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Vista para administrar las relaciones entre películas y categorías.
 */
public class FilmCategoryView {

    private final Scanner scanner;
    private final FilmCategoryController controlador;
    private final FilmController filmController;
    private final CategoryController categoryController;

    public FilmCategoryView(Scanner scanner) {
        this.scanner = scanner;
        this.controlador = new FilmCategoryController();
        this.filmController = new FilmController();
        this.categoryController = new CategoryController();
    }

    public void mostrarMenu() {
        int opcion;

        do {
            System.out.println("\n===== ADMINISTRAR PELÍCULAS Y CATEGORÍAS =====");
            System.out.println("1. Registrar relación");
            System.out.println("2. Buscar relación por ID");
            System.out.println("3. Listar relaciones");
            System.out.println("4. Buscar por película");
            System.out.println("5. Buscar por categoría");
            System.out.println("6. Actualizar relación");
            System.out.println("7. Desactivar relación");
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
                        buscarPorFilm();
                        break;
                    case 5:
                        buscarPorCategoria();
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
        System.out.println("\n--- REGISTRAR RELACIÓN ---");

        System.out.println("Películas disponibles:");
        ArrayList<Film> peliculas = filmController.get();

        for (Film film : peliculas) {
            System.out.println(film);
        }

        System.out.print("Introduzca el ID de la película: ");
        int filmId = leerEntero();

        Film film = filmController.get(filmId);

        if (film == null) {
            System.out.println("Película no encontrada.");
            return;
        }

        System.out.println("\nCategorías disponibles:");
        ArrayList<Category> categorias = categoryController.get();

        for (Category category : categorias) {
            System.out.println(category);
        }

        System.out.print("Introduzca el ID de la categoría: ");
        int categoryId = leerEntero();

        Category category = categoryController.get(categoryId);

        if (category == null) {
            System.out.println("Categoría no encontrada.");
            return;
        }

        FilmCategoryId id = new FilmCategoryId(filmId, categoryId);

        if (controlador.get(id) != null) {
            System.out.println("Esta relación ya existe.");
            return;
        }

        FilmCategory relacion = new FilmCategory(
                id, film, category, LocalDateTime.now());

        if (controlador.post(relacion)) {
            System.out.println("Relación registrada correctamente.");
        } else {
            System.out.println("No se pudo registrar la relación.");
        }
    }

    private void buscarPorId() {
        System.out.println("\n--- BUSCAR RELACIÓN ---");

        System.out.print("Introduzca el ID de la película: ");
        int filmId = leerEntero();

        System.out.print("Introduzca el ID de la categoría: ");
        int categoryId = leerEntero();

        FilmCategoryId id = new FilmCategoryId(filmId, categoryId);
        FilmCategory relacion = controlador.get(id);

        mostrarRelacion(relacion);
    }

    private void listar() {
        System.out.println("\n--- LISTA DE RELACIONES ---");

        ArrayList<FilmCategory> relaciones = controlador.get();

        if (relaciones.isEmpty()) {
            System.out.println("No hay relaciones registradas.");
            return;
        }

        for (FilmCategory relacion : relaciones) {
            mostrarRelacion(relacion);
        }
    }

    private void buscarPorFilm() {
        System.out.print("Introduzca el ID de la película: ");
        int filmId = leerEntero();

        ArrayList<FilmCategory> relaciones = controlador.get("film_id", String.valueOf(filmId));

        mostrarLista(relaciones);
    }

    private void buscarPorCategoria() {
        System.out.print("Introduzca el ID de la categoría: ");
        int categoryId = leerEntero();

        ArrayList<FilmCategory> relaciones = controlador.get("category_id", String.valueOf(categoryId));

        mostrarLista(relaciones);
    }

    private void actualizar() {
        System.out.println("\n--- ACTUALIZAR RELACIÓN ---");

        System.out.print("Introduzca el ID de la película: ");
        int filmId = leerEntero();

        System.out.print("Introduzca el ID de la categoría: ");
        int categoryId = leerEntero();

        FilmCategoryId id = new FilmCategoryId(filmId, categoryId);
        FilmCategory relacion = controlador.get(id);

        if (relacion == null) {
            System.out.println("Relación no encontrada.");
            return;
        }

        relacion.setLastUpdate(LocalDateTime.now());

        if (controlador.put(relacion)) {
            System.out.println("Relación actualizada correctamente.");
            mostrarRelacion(controlador.get(id));
        } else {
            System.out.println("No se pudo actualizar la relación.");
        }
    }

    private void desactivar() {
        System.out.println("\n--- DESACTIVAR RELACIÓN ---");

        System.out.print("Introduzca el ID de la película: ");
        int filmId = leerEntero();

        System.out.print("Introduzca el ID de la categoría: ");
        int categoryId = leerEntero();

        FilmCategoryId id = new FilmCategoryId(filmId, categoryId);

        if (controlador.get(id) == null) {
            System.out.println("Relación no encontrada.");
            return;
        }

        if (controlador.delete(id)) {
            System.out.println("Relación desactivada correctamente.");
        } else {
            System.out.println("No se pudo desactivar la relación.");
        }
    }

    private void mostrarLista(ArrayList<FilmCategory> relaciones) {
        if (relaciones.isEmpty()) {
            System.out.println("No se encontraron relaciones.");
            return;
        }

        for (FilmCategory relacion : relaciones) {
            mostrarRelacion(relacion);
        }
    }

    private void mostrarRelacion(FilmCategory relacion) {
        if (relacion == null) {
            System.out.println("Relación no encontrada.");
            return;
        }

        System.out.println(relacion);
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
