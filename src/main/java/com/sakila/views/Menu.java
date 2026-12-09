package com.sakila.views;

import java.util.Scanner;

/**
 * Presenta el menú principal del sistema ORM Sakila.
 */
public final class Menu {

    private final Scanner scanner;

    public Menu() {
        scanner = new Scanner(System.in);
    }

    public Scanner getScanner() {
        return scanner;
    }

    public int mostrarMenuPrincipal() {

        System.out.println("\n================================");
        System.out.println("       SISTEMA ORM SAKILA");
        System.out.println("================================");
        System.out.println("1. Administrar actores");
        System.out.println("2. Administrar películas");
        System.out.println("3. Administrar categorías");
        System.out.println("4. Administrar clientes");
        System.out.println("5. Administrar países");
        System.out.println("6. Administrar ciudades");
        System.out.println("7. Administrar direcciones");
        System.out.println("8. Administrar idiomas");
        System.out.println("9. Administrar tiendas");
        System.out.println("10. Administrar empleados");
        System.out.println("11. Administrar inventario");
        System.out.println("12. Administrar alquileres");
        System.out.println("13. Administrar pagos");
        System.out.println("14. Administrar películas y actores");
        System.out.println("15. Administrar películas y categorías");
        System.out.println("16. Administrar textos de películas");
        System.out.println("17. Exportar datos CSV y JSON");
        System.out.println("18. Estadisticas del sistema");
        System.out.println("0. Salir");
        System.out.println("================================");
        System.out.print("Seleccione una opción: ");

        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}