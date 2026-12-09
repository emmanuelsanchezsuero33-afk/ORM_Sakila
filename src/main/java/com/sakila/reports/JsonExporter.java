package com.sakila.reports;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/**
 * Permite exportar información a archivos JSON.
 */
public final class JsonExporter {

    private JsonExporter() {
    }

    public static void exportar(
            String nombreArchivo,
            List<String[]> datos) {

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(nombreArchivo))) {

            writer.write("[");
            writer.newLine();

            for (int i = 0; i < datos.size(); i++) {
                String[] fila = datos.get(i);

                writer.write("  {");
                writer.newLine();

                for (int j = 0; j < fila.length; j++) {
                    String clave = "columna" + (j + 1);
                    String valor = fila[j] == null ? "" : fila[j];

                    writer.write("    \"" + escapar(clave) + "\": \"" +
                            escapar(valor) + "\"");

                    if (j < fila.length - 1) {
                        writer.write(",");
                    }

                    writer.newLine();
                }

                writer.write("  }");

                if (i < datos.size() - 1) {
                    writer.write(",");
                }

                writer.newLine();
            }

            writer.write("]");

        } catch (IOException e) {
            throw new RuntimeException(
                    "Error al exportar el archivo JSON", e);
        }
    }

    private static String escapar(String texto) {
        return texto
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}