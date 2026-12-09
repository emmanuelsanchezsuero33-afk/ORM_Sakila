package com.sakila.views;

import com.sakila.controllers.CategoryController;
import com.sakila.models.Category;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Vista encargada de administrar las categorias.
 */
public final class CategoryView {

    private final Scanner scanner;
    private final CategoryController controller;

    public CategoryView(Scanner scanner) {
        this.scanner = scanner;
        this.controller = new CategoryController();
    }

    public void mostrarMenu() {
        int opcion;

        do {
            System.out.println("\n================================");
            System.out.println("       ADMINISTRAR CATEGORIAS");
            System.out.println("================================");
            System.out.println("1. Registrar categoria");
            System.out.println("2. Buscar categoria por ID");
            System.out.println("3. Listar categorias");
            System.out.println("4. Buscar categoria por nombre");
            System.out.println("5. Actualizar categoria");
            System.out.println("6. Desactivar categoria");
            System.out.println("0. Volver al menu principal");
            System.out.print("Seleccione una opcion: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                opcion = -1;
            }

            switch (opcion) {
                case 1:
                    registrarCategoria();
                    break;
                case 2:
                    buscarPorId();
                    break;
                case 3:
                    listarCategorias();
                    break;
                case 4:
                    buscarPorNombre();
                    break;
                case 5:
                    actualizarCategoria();
                    break;
                case 6:
                    desactivarCategoria();
                    break;
                case 0:
                    System.out.println("Volviendo al menu principal.");
                    break;
                default:
                    System.out.println("Opcion no valida.");
            }

        } while (opcion != 0);
    }

    private void registrarCategoria() {
        System.out.print("Nombre de la categoria: ");
        String nombre = scanner.nextLine().trim();

        if (nombre.isEmpty()) {
            System.out.println("El nombre no puede estar vacio.");
            return;
        }

        Category category = new Category(
                null, nombre, LocalDateTime.now());

        if (controller.post(category)) {
            System.out.println("Categoria registrada correctamente.");
        } else {
            System.out.println("No se pudo registrar la categoria.");
        }
    }

    private void buscarPorId() {
        System.out.print("ID de la categoria: ");
        try {
            int id = Integer.parseInt(scanner.nextLine());
            Category category = controller.get(id);

            if (category != null) {
                System.out.println(category);
            } else {
                System.out.println("Categoria no encontrada.");
            }
        } catch (NumberFormatException e) {
            System.out.println("ID no valido.");
        }
    }

    private void listarCategorias() {
        ArrayList<Category> categorias = controller.get();

        if (categorias.isEmpty()) {
            System.out.println("No hay categorias para mostrar.");
            return;
        }

        for (Category category : categorias) {
            System.out.println(category);
        }
    }

    private void buscarPorNombre() {
        System.out.print("Nombre que desea buscar: ");
        String nombre = scanner.nextLine();

        ArrayList<Category> categorias = controller.get("name", nombre);

        if (categorias.isEmpty()) {
            System.out.println("No se encontraron categorias.");
            return;
        }

        for (Category category : categorias) {
            System.out.println(category);
        }
    }

    private void actualizarCategoria() {
        System.out.print("ID de la categoria que desea actualizar: ");

        try {
            int id = Integer.parseInt(scanner.nextLine());
            Category category = controller.get(id);

            if (category == null) {
                System.out.println("Categoria no encontrada.");
                return;
            }

            System.out.print("Nuevo nombre: ");
            String nombre = scanner.nextLine().trim();

            if (nombre.isEmpty()) {
                System.out.println("El nombre no puede estar vacio.");
                return;
            }

            category.setName(nombre);

            if (controller.put(category)) {
                System.out.println("Categoria actualizada correctamente.");
            } else {
                System.out.println("No se pudo actualizar la categoria.");
            }

        } catch (NumberFormatException e) {
            System.out.println("ID no valido.");
        }
    }

    private void desactivarCategoria() {
        System.out.print("ID de la categoria que desea desactivar: ");

        try {
            int id = Integer.parseInt(scanner.nextLine());

            if (controller.delete(id)) {
                System.out.println("Categoria desactivada correctamente.");
            } else {
                System.out.println("No se pudo desactivar la categoria.");
            }

        } catch (NumberFormatException e) {
            System.out.println("ID no valido.");
        }
    }
}
