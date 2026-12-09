package com.sakila.reports;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/**
 * Permite exportar información a archivos CSV.
 */
public final class CsvExporter {

    private CsvExporter() {
    }

    public static void exportar(
            String nombreArchivo,
            List<String[]> datos) {

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(nombreArchivo))) {

            for (String[] fila : datos) {
                for (int i = 0; i < fila.length; i++) {

                    String valor = fila[i] == null ? "" : fila[i];

                    valor = valor.replace("\"", "\"\"");

                    writer.write("\"" + valor + "\"");

                    if (i < fila.length - 1) {
                        writer.write(",");
                    }
                }

                writer.newLine();
            }

        } catch (IOException e) {
            throw new RuntimeException(
                    "Error al exportar el archivo CSV", e);
        }
    }
}