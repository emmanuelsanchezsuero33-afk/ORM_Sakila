package com.sakila.views;

import com.sakila.controllers.FilmController;
import com.sakila.models.Film;

import java.util.Scanner;

/**
 * Presenta el menu para administrar peliculas.
 */
public final class FilmView {

    private final FilmController controller;
    private final Scanner scanner;

    public FilmView(Scanner scanner) {
        this.controller = new FilmController();
        this.scanner = scanner;
    }

    public void mostrarMenu() {

        int opcion;

        do {
            System.out.println("\n================================");
            System.out.println("       ADMINISTRAR PELICULAS");
            System.out.println("================================");
            System.out.println("1. Registrar pelicula");
            System.out.println("2. Buscar pelicula por ID");
            System.out.println("3. Listar peliculas");
            System.out.println("4. Buscar pelicula por titulo");
            System.out.println("5. Actualizar pelicula");
            System.out.println("6. Desactivar pelicula");
            System.out.println("0. Volver al menu principal");
            System.out.println("================================");
            System.out.print("Seleccione una opcion: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                opcion = -1;
            }

            switch (opcion) {
                case 1:
                    registrarPelicula();
                    break;
                case 2:
                    buscarPelicula();
                    break;
                case 3:
                    listarPeliculas();
                    break;
                case 4:
                    buscarPorTitulo();
                    break;
                case 5:
                    actualizarPelicula();
                    break;
                case 6:
                    desactivarPelicula();
                    break;
                case 0:
                    System.out.println("Volviendo al menu principal.");
                    break;
                default:
                    System.out.println("Opcion no valida.");
            }

        } while (opcion != 0);
    }

    private void registrarPelicula() {
        System.out.println("\n--- REGISTRAR PELICULA ---");

        System.out.print("Titulo: ");
        String titulo = scanner.nextLine();

        System.out.print("Descripcion: ");
        String descripcion = scanner.nextLine();

        System.out.print("Anio de lanzamiento: ");
        Integer anio = Integer.parseInt(scanner.nextLine());

        System.out.print("ID del idioma: ");
        int idiomaId = Integer.parseInt(scanner.nextLine());

        System.out.print("Duracion del alquiler en dias: ");
        int duracion = Integer.parseInt(scanner.nextLine());

        System.out.print("Precio del alquiler: ");
        java.math.BigDecimal precio = new java.math.BigDecimal(scanner.nextLine());

        System.out.print("Duracion de la pelicula en minutos: ");
        Integer longitud = Integer.parseInt(scanner.nextLine());

        System.out.print("Costo de reemplazo: ");
        java.math.BigDecimal costo = new java.math.BigDecimal(scanner.nextLine());

        System.out.print("Clasificacion (G, PG, PG-13, R o NC-17): ");
        String clasificacion = scanner.nextLine();

        System.out.print("Caracteristicas especiales: ");
        String caracteristicas = scanner.nextLine();

        com.sakila.models.Language idioma = new com.sakila.models.Language(idiomaId, null, null);

        Film pelicula = new Film(
                null, titulo, descripcion, anio,
                idioma, null, duracion, precio,
                longitud, costo, clasificacion,
                caracteristicas, null);

        if (controller.post(pelicula)) {
            System.out.println("Pelicula registrada correctamente.");
        } else {
            System.out.println("No se pudo registrar la pelicula.");
        }

    }

    private void buscarPelicula() {
        System.out.println("\n--- BUSCAR PELICULA ---");

        System.out.print("Introduzca el ID de la pelicula: ");
        int id = Integer.parseInt(scanner.nextLine());

        Film pelicula = controller.get(id);

        if (pelicula != null) {
            System.out.println(pelicula);
        } else {
            System.out.println("No se encontro la pelicula.");
        }

    }

    private void listarPeliculas() {
        System.out.println("\n--- LISTA DE PELICULAS ---");

        java.util.ArrayList<Film> peliculas = controller.get();

        if (peliculas.isEmpty()) {
            System.out.println("No hay peliculas registradas.");
            return;
        }

        for (Film pelicula : peliculas) {
            System.out.println(pelicula);
        }

        System.out.println("Total de peliculas: " + peliculas.size());
    }

    private void buscarPorTitulo() {
        System.out.println("\n--- BUSCAR PELICULA POR TITULO ---");

        System.out.print("Introduzca el titulo: ");
        String titulo = scanner.nextLine();

        java.util.ArrayList<Film> peliculas = controller.get("title", titulo);

        if (peliculas.isEmpty()) {
            System.out.println("No se encontraron peliculas.");
            return;
        }

        for (Film pelicula : peliculas) {
            System.out.println(pelicula);
        }

        System.out.println("Total encontrado: " + peliculas.size());
    }

    private void actualizarPelicula() {
        System.out.println("\n--- ACTUALIZAR PELICULA ---");

        System.out.print("ID de la pelicula: ");
        int id = Integer.parseInt(scanner.nextLine());

        Film pelicula = controller.get(id);

        if (pelicula == null) {
            System.out.println("No se encontro la pelicula.");
            return;
        }

        System.out.print("Nuevo titulo: ");
        pelicula.setTitle(scanner.nextLine());

        System.out.print("Nueva descripcion: ");
        pelicula.setDescription(scanner.nextLine());

        System.out.print("Nuevo anio de lanzamiento: ");
        pelicula.setReleaseYear(Integer.parseInt(scanner.nextLine()));

        if (controller.put(pelicula)) {
            System.out.println("Pelicula actualizada correctamente.");
        } else {
            System.out.println("No se pudo actualizar la pelicula.");
        }
    }

    private void desactivarPelicula() {
        System.out.println("\n--- DESACTIVAR PELICULA ---");

        System.out.print("Introduzca el ID de la pelicula: ");
        int id = Integer.parseInt(scanner.nextLine());

        Film pelicula = controller.get(id);

        if (pelicula == null) {
            System.out.println("No se encontro la pelicula.");
            return;
        }

        System.out.print("¿Esta seguro de desactivar esta pelicula? (S/N): ");
        String confirmacion = scanner.nextLine();

        if (confirmacion.equalsIgnoreCase("S")) {
            if (controller.delete(id)) {
                System.out.println("Pelicula desactivada correctamente.");
            } else {
                System.out.println("No se pudo desactivar la pelicula.");
            }
        } else {
            System.out.println("Operacion cancelada.");
        }

    }
}
