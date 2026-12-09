package com.sakila.views;

import com.sakila.controllers.InventoryController;
import com.sakila.controllers.FilmController;
import com.sakila.controllers.StoreController;
import com.sakila.models.Inventory;
import com.sakila.models.Film;
import com.sakila.models.Store;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * Vista para administrar el inventario de películas.
 */
public class InventoryView {

    private final Scanner scanner;
    private final InventoryController controller;
    private final FilmController filmController;
    private final StoreController storeController;

    public InventoryView(Scanner scanner) {
        this.scanner = scanner;
        this.controller = new InventoryController();
        this.filmController = new FilmController();
        this.storeController = new StoreController();
    }

    public void mostrarMenu() {
        int opcion;

        do {
            System.out.println("\n===== ADMINISTRAR INVENTARIO =====");
            System.out.println("1. Registrar inventario");
            System.out.println("2. Buscar inventario por ID");
            System.out.println("3. Listar inventario");
            System.out.println("4. Buscar por película");
            System.out.println("5. Buscar por tienda");
            System.out.println("6. Actualizar inventario");
            System.out.println("7. Desactivar inventario");
            System.out.println("0. Volver al menú principal");
            System.out.print("Seleccione una opción: ");

            opcion = leerEntero();

            switch (opcion) {
                case 1:
                    registrarInventario();
                    break;
                case 2:
                    buscarPorId();
                    break;
                case 3:
                    listarInventario();
                    break;
                case 4:
                    buscarPorPelicula();
                    break;
                case 5:
                    buscarPorTienda();
                    break;
                case 6:
                    actualizarInventario();
                    break;
                case 7:
                    desactivarInventario();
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

    private Film seleccionarPelicula() {
        ArrayList<Film> peliculas = filmController.get();

        if (peliculas.isEmpty()) {
            System.out.println("No hay películas disponibles.");
            return null;
        }

        System.out.println("\nPelículas disponibles:");

        for (Film pelicula : peliculas) {
            System.out.println(pelicula);
        }

        System.out.print("Introduzca el ID de la película: ");
        int id = leerEntero();

        for (Film pelicula : peliculas) {
            if (pelicula.getId() == id) {
                return pelicula;
            }
        }

        System.out.println("Película no encontrada.");
        return null;
    }

    private Store seleccionarTienda() {
        ArrayList<Store> tiendas = storeController.get();

        if (tiendas.isEmpty()) {
            System.out.println("No hay tiendas disponibles.");
            return null;
        }

        System.out.println("\nTiendas disponibles:");

        for (Store tienda : tiendas) {
            System.out.println(tienda);
        }

        System.out.print("Introduzca el ID de la tienda: ");
        int id = leerEntero();

        for (Store tienda : tiendas) {
            if (tienda.getId() == id) {
                return tienda;
            }
        }

        System.out.println("Tienda no encontrada.");
        return null;
    }

    private void registrarInventario() {
        System.out.println("\n--- REGISTRAR INVENTARIO ---");

        Film pelicula = seleccionarPelicula();

        if (pelicula == null) {
            return;
        }

        Store tienda = seleccionarTienda();

        if (tienda == null) {
            return;
        }

        Inventory inventario = new Inventory(
                null, pelicula, tienda, null);

        if (controller.post(inventario)) {
            System.out.println("Inventario registrado correctamente.");
        } else {
            System.out.println("No se pudo registrar el inventario.");
        }
    }

    private void buscarPorId() {
        System.out.print("Introduzca el ID del inventario: ");
        int id = leerEntero();

        Inventory inventario = controller.get(id);

        if (inventario != null) {
            System.out.println(inventario);
        } else {
            System.out.println("Inventario no encontrado.");
        }
    }

    private void listarInventario() {
        ArrayList<Inventory> inventarios = controller.get();

        if (inventarios.isEmpty()) {
            System.out.println("No hay inventarios disponibles.");
            return;
        }

        for (Inventory inventario : inventarios) {
            System.out.println(inventario);
        }
    }

    private void buscarPorPelicula() {
        System.out.print("Introduzca el ID de la película: ");
        String id = scanner.nextLine();

        ArrayList<Inventory> inventarios = controller.get("film_id", id);

        mostrarResultados(inventarios);
    }

    private void buscarPorTienda() {
        System.out.print("Introduzca el ID de la tienda: ");
        String id = scanner.nextLine();

        ArrayList<Inventory> inventarios = controller.get("store_id", id);

        mostrarResultados(inventarios);
    }

    private void mostrarResultados(ArrayList<Inventory> inventarios) {
        if (inventarios.isEmpty()) {
            System.out.println("No se encontraron registros.");
            return;
        }

        for (Inventory inventario : inventarios) {
            System.out.println(inventario);
        }
    }

    private void actualizarInventario() {
        System.out.print("ID del inventario que desea actualizar: ");
        int id = leerEntero();

        Inventory inventario = controller.get(id);

        if (inventario == null) {
            System.out.println("Inventario no encontrado.");
            return;
        }

        System.out.println("Inventario actual: " + inventario);

        Film pelicula = seleccionarPelicula();

        if (pelicula == null) {
            return;
        }

        Store tienda = seleccionarTienda();

        if (tienda == null) {
            return;
        }

        inventario.setFilm(pelicula);
        inventario.setStore(tienda);

        if (controller.put(inventario)) {
            System.out.println("Inventario actualizado correctamente.");
        } else {
            System.out.println("No se pudo actualizar el inventario.");
        }
    }

    private void desactivarInventario() {
        System.out.print("ID del inventario que desea desactivar: ");
        int id = leerEntero();

        if (controller.delete(id)) {
            System.out.println("Inventario desactivado correctamente.");
        } else {
            System.out.println("No se pudo desactivar el inventario.");
        }
    }
}