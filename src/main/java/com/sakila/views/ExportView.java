package com.sakila.views;

import com.sakila.controllers.ActorController;
import com.sakila.models.Actor;
import com.sakila.reports.CsvExporter;
import com.sakila.reports.JsonExporter;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Vista encargada de exportar información del sistema Sakila.
 */
public final class ExportView {

    private final Scanner scanner;
    private final ActorController actorController;

    public ExportView(Scanner scanner) {
        this.scanner = scanner;
        this.actorController = new ActorController();
    }

    public void mostrarMenu() {
        int opcion;

        do {
            System.out.println("\n===== EXPORTACION DE DATOS =====");
            System.out.println("1. Exportar actores a CSV");
            System.out.println("2. Exportar actores a JSON");
            System.out.println("0. Volver al menu principal");
            System.out.print("Seleccione una opcion: ");

            while (!scanner.hasNextInt()) {
                System.out.print("Introduzca un numero valido: ");
                scanner.next();
            }

            opcion = scanner.nextInt();
            scanner.nextLine();

            switch (opcion) {
                case 1:
                    exportarCSV();
                    break;

                case 2:
                    exportarJSON();
                    break;

                case 0:
                    System.out.println("Regresando al menu principal.");
                    break;

                default:
                    System.out.println("Opcion no valida.");
                    break;
            }

        } while (opcion != 0);
    }

    private void exportarCSV() {
        ArrayList<Actor> actores = actorController.get();
        List<String[]> datos = new ArrayList<>();

        datos.add(new String[] {
                "ID", "Nombre", "Apellido", "Ultima actualizacion"
        });

        for (Actor actor : actores) {
            datos.add(new String[] {
                    String.valueOf(actor.getId()),
                    actor.getFirstName(),
                    actor.getLastName(),
                    String.valueOf(actor.getLastUpdate())
            });
        }

        CsvExporter.exportar("actores.csv", datos);

        System.out.println("Archivo actores.csv exportado correctamente.");
    }

    private void exportarJSON() {
        ArrayList<Actor> actores = actorController.get();
        List<String[]> datos = new ArrayList<>();

        for (Actor actor : actores) {
            datos.add(new String[] {
                    String.valueOf(actor.getId()),
                    actor.getFirstName(),
                    actor.getLastName(),
                    String.valueOf(actor.getLastUpdate())
            });
        }

        JsonExporter.exportar("actores.json", datos);

        System.out.println("Archivo actores.json exportado correctamente.");
    }
}
