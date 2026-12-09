package com.sakila.views;

import com.sakila.controllers.ActorController;
import com.sakila.models.Actor;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * Interfaz de consola para administrar actores.
 */
public final class ActorView {

    private final ActorController controller;
    private final Scanner scanner;

    public ActorView(Scanner scanner) {
        controller = new ActorController();
        this.scanner = scanner;
    }

    public void mostrarMenu() {
        int opcion;

        do {
            System.out.println("\n================================");
            System.out.println("       ADMINISTRAR ACTORES");
            System.out.println("================================");
            System.out.println("1. Registrar actor");
            System.out.println("2. Buscar actor por ID");
            System.out.println("3. Listar actores");
            System.out.println("4. Buscar por nombre");
            System.out.println("5. Buscar por apellido");
            System.out.println("6. Actualizar actor");
            System.out.println("7. Desactivar actor");
            System.out.println("0. Volver al menu principal");
            System.out.println("================================");
            System.out.print("Seleccione una opcion: ");

            opcion = leerEntero();

            switch (opcion) {
                case 1:
                    registrarActor();
                    break;
                case 2:
                    buscarActor();
                    break;
                case 3:
                    listarActores();
                    break;
                case 4:
                    buscarPorNombre();
                    break;
                case 5:
                    buscarPorApellido();
                    break;
                case 6:
                    actualizarActor();
                    break;
                case 7:
                    desactivarActor();
                    break;
                case 0:
                    System.out.println("Volviendo al menu principal.");
                    break;
                default:
                    System.out.println("Opcion no valida.");
            }

        } while (opcion != 0);
    }

    private void registrarActor() {
        System.out.print("Nombre: ");
        String nombre = scanner.nextLine();

        System.out.print("Apellido: ");
        String apellido = scanner.nextLine();

        Actor actor = new Actor(null, nombre, apellido, null);

        if (controller.post(actor)) {
            System.out.println("Actor registrado correctamente.");
        } else {
            System.out.println("No se pudo registrar el actor.");
        }
    }

    private void buscarActor() {
        System.out.print("ID del actor: ");
        int id = leerEntero();

        Actor actor = controller.get(id);

        if (actor != null) {
            System.out.println(actor);
        } else {
            System.out.println("No se encontro el actor.");
        }
    }

    private void listarActores() {
        ArrayList<Actor> actores = controller.get();

        if (actores.isEmpty()) {
            System.out.println("No hay actores disponibles.");
            return;
        }

        for (Actor actor : actores) {
            System.out.println(actor);
        }

        System.out.println("Total de actores: " + actores.size());
    }

    private void buscarPorNombre() {
        System.out.print("Nombre que desea buscar: ");
        String nombre = scanner.nextLine();

        ArrayList<Actor> actores = controller.get("first_name", nombre);

        mostrarResultados(actores);
    }

    private void buscarPorApellido() {
        System.out.print("Apellido que desea buscar: ");
        String apellido = scanner.nextLine();

        ArrayList<Actor> actores = controller.get("last_name", apellido);

        mostrarResultados(actores);
    }

    private void actualizarActor() {
        System.out.print("ID del actor que desea actualizar: ");
        int id = leerEntero();

        Actor actor = controller.get(id);

        if (actor == null) {
            System.out.println("No se encontro el actor.");
            return;
        }

        System.out.print("Nuevo nombre: ");
        String nombre = scanner.nextLine();

        System.out.print("Nuevo apellido: ");
        String apellido = scanner.nextLine();

        actor.setFirstName(nombre);
        actor.setLastName(apellido);

        if (controller.put(actor)) {
            System.out.println("Actor actualizado correctamente.");
        } else {
            System.out.println("No se pudo actualizar el actor.");
        }
    }

    private void desactivarActor() {
        System.out.print("ID del actor que desea desactivar: ");
        int id = leerEntero();

        if (controller.delete(id)) {
            System.out.println("Actor desactivado correctamente.");
        } else {
            System.out.println("No se pudo desactivar el actor.");
        }
    }

    private void mostrarResultados(ArrayList<Actor> actores) {
        if (actores.isEmpty()) {
            System.out.println("No se encontraron resultados.");
            return;
        }

        for (Actor actor : actores) {
            System.out.println(actor);
        }

        System.out.println("Resultados encontrados: " + actores.size());
    }

    private int leerEntero() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}