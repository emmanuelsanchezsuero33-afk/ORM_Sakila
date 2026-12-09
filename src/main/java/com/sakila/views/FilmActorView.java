package com.sakila.views;

import com.sakila.controllers.ActorController;
import com.sakila.controllers.FilmController;
import com.sakila.controllers.FilmActorController;
import com.sakila.models.Actor;
import com.sakila.models.Film;
import com.sakila.models.FilmActor;
import com.sakila.models.FilmActorId;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Vista para administrar las relaciones entre peliculas y actores.
 */
public class FilmActorView {

    private final Scanner scanner;
    private final FilmActorController controlador;
    private final ActorController actorController;
    private final FilmController filmController;

    public FilmActorView(Scanner scanner) {
        this.scanner = scanner;
        this.controlador = new FilmActorController();
        this.actorController = new ActorController();
        this.filmController = new FilmController();
    }

    public void mostrarMenu() {
        int opcion;

        do {
            System.out.println("\n================================");
            System.out.println("   RELACIONES PELICULAS Y ACTORES");
            System.out.println("================================");
            System.out.println("1. Registrar relacion");
            System.out.println("2. Buscar relacion");
            System.out.println("3. Listar relaciones");
            System.out.println("4. Buscar por actor");
            System.out.println("5. Buscar por pelicula");
            System.out.println("6. Actualizar relacion");
            System.out.println("7. Desactivar relacion");
            System.out.println("0. Volver al menu principal");
            System.out.print("Seleccione una opcion: ");

            opcion = leerEntero();

            switch (opcion) {
                case 1:
                    registrar();
                    break;
                case 2:
                    buscar();
                    break;
                case 3:
                    listar();
                    break;
                case 4:
                    buscarPorActor();
                    break;
                case 5:
                    buscarPorPelicula();
                    break;
                case 6:
                    actualizar();
                    break;
                case 7:
                    desactivar();
                    break;
                case 0:
                    System.out.println("Volviendo al menu principal.");
                    break;
                default:
                    System.out.println("Opcion no valida.");
            }

        } while (opcion != 0);
    }

    private void registrar() {
        System.out.println("\n--- REGISTRAR RELACION ---");

        System.out.println("Actores disponibles:");
        mostrarActores();

        System.out.print("Introduzca el ID del actor: ");
        int actorId = leerEntero();

        Actor actor = actorController.get(actorId);

        if (actor == null) {
            System.out.println("Actor no encontrado o inactivo.");
            return;
        }

        System.out.println("\nPeliculas disponibles:");
        mostrarPeliculas();

        System.out.print("Introduzca el ID de la pelicula: ");
        int filmId = leerEntero();

        Film film = filmController.get(filmId);

        if (film == null) {
            System.out.println("Pelicula no encontrada o inactiva.");
            return;
        }

        FilmActorId id = new FilmActorId(actorId, filmId);

        if (controlador.get(id) != null) {
            System.out.println("Esta relacion ya existe.");
            return;
        }

        FilmActor relacion = new FilmActor(
                id, actor, film, LocalDateTime.now());

        if (controlador.post(relacion)) {
            System.out.println("Relacion registrada correctamente.");
        } else {
            System.out.println("No se pudo registrar la relacion.");
        }
    }

    private void buscar() {
        System.out.println("\n--- BUSCAR RELACION ---");

        System.out.print("Introduzca el ID del actor: ");
        int actorId = leerEntero();

        System.out.print("Introduzca el ID de la pelicula: ");
        int filmId = leerEntero();

        FilmActor relacion = controlador.get(
                new FilmActorId(actorId, filmId));

        mostrarRelacion(relacion);
    }

    private void listar() {
        System.out.println("\n--- LISTA DE RELACIONES ---");

        ArrayList<FilmActor> relaciones = controlador.get();

        if (relaciones.isEmpty()) {
            System.out.println("No hay relaciones registradas.");
            return;
        }

        for (FilmActor relacion : relaciones) {
            mostrarRelacion(relacion);
        }

        System.out.println("Total de relaciones: " + relaciones.size());
    }

    private void buscarPorActor() {
        System.out.print("Introduzca el ID del actor: ");
        String actorId = scanner.nextLine().trim();

        ArrayList<FilmActor> relaciones = controlador.get("actor_id", actorId);

        mostrarResultados(relaciones);
    }

    private void buscarPorPelicula() {
        System.out.print("Introduzca el ID de la pelicula: ");
        String filmId = scanner.nextLine().trim();

        ArrayList<FilmActor> relaciones = controlador.get("film_id", filmId);

        mostrarResultados(relaciones);
    }

    private void actualizar() {
        System.out.println("\n--- ACTUALIZAR RELACION ---");

        System.out.print("Introduzca el ID del actor: ");
        int actorId = leerEntero();

        System.out.print("Introduzca el ID de la pelicula: ");
        int filmId = leerEntero();

        FilmActorId id = new FilmActorId(actorId, filmId);
        FilmActor relacion = controlador.get(id);

        if (relacion == null) {
            System.out.println("Relacion no encontrada.");
            return;
        }

        relacion.setLastUpdate(LocalDateTime.now());

        if (controlador.put(relacion)) {
            System.out.println("Relacion actualizada correctamente.");
        } else {
            System.out.println("No se pudo actualizar la relacion.");
        }
    }

    private void desactivar() {
        System.out.println("\n--- DESACTIVAR RELACION ---");

        System.out.print("Introduzca el ID del actor: ");
        int actorId = leerEntero();

        System.out.print("Introduzca el ID de la pelicula: ");
        int filmId = leerEntero();

        FilmActorId id = new FilmActorId(actorId, filmId);

        if (controlador.get(id) == null) {
            System.out.println("Relacion no encontrada.");
            return;
        }

        if (controlador.delete(id)) {
            System.out.println("Relacion desactivada correctamente.");
        } else {
            System.out.println("No se pudo desactivar la relacion.");
        }
    }

    private void mostrarActores() {
        ArrayList<Actor> actores = actorController.get();

        for (Actor actor : actores) {
            System.out.println(actor);
        }
    }

    private void mostrarPeliculas() {
        ArrayList<Film> peliculas = filmController.get();

        for (Film film : peliculas) {
            System.out.println(film);
        }
    }

    private void mostrarResultados(ArrayList<FilmActor> relaciones) {
        if (relaciones.isEmpty()) {
            System.out.println("No se encontraron relaciones.");
            return;
        }

        for (FilmActor relacion : relaciones) {
            mostrarRelacion(relacion);
        }

        System.out.println("Total de resultados: " + relaciones.size());
    }

    private void mostrarRelacion(FilmActor relacion) {
        if (relacion == null) {
            System.out.println("Relacion no encontrada.");
            return;
        }

        System.out.println(
                "Actor ID: " + relacion.getId().getActorId()
                        + " | Pelicula ID: " + relacion.getId().getFilmId()
                        + " | Ultima actualizacion: " + relacion.getLastUpdate());
    }

    private int leerEntero() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Debe introducir un numero entero.");
            return -1;
        }
    }
}
