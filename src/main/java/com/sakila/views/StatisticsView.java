package com.sakila.views;

import com.sakila.controllers.StatisticsController;

import java.util.Scanner;

/**
 * Vista encargada de mostrar las estadísticas generales
 * del sistema ORM Sakila.
 */
public class StatisticsView {

    private final Scanner scanner;
    private final StatisticsController controller;

    public StatisticsView(Scanner scanner) {
        this.scanner = scanner;
        this.controller = new StatisticsController();
    }

    public void mostrarEstadisticas() {

        System.out.println("\n===== ESTADISTICAS DEL SISTEMA SAKILA =====");

        System.out.println("Total de actores: "
                + controller.totalActores());

        System.out.println("Total de peliculas: "
                + controller.totalPeliculas());

        System.out.println("Total de clientes: "
                + controller.totalClientes());

        System.out.println("Total de alquileres: "
                + controller.totalAlquileres());

        System.out.println("Total de empleados: "
                + controller.totalEmpleados());

        System.out.println("Total de tiendas: "
                + controller.totalTiendas());

        System.out.printf("Ingresos totales: RD$ %.2f%n",
                controller.totalIngresos());

        System.out.println("==========================================");

        System.out.println("\nPresione ENTER para continuar...");
        scanner.nextLine();
    }
}
