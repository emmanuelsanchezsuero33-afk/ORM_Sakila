
package com.sakila.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Establece la conexión entre Java y la base de datos Sakila.
 */
public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/sakila";

    private static final String USER = "root";

    private static final String PASSWORD = System.getenv("SAKILA_DB_PASSWORD");

    /**
     * Obtiene una conexión con MySQL.
     *
     * @return conexión activa con la base de datos.
     * @throws SQLException si ocurre un error de conexión.
     */
    public static Connection getConnection() throws SQLException {

        if (PASSWORD == null || PASSWORD.isBlank()) {
            throw new SQLException(
                    "No se ha configurado la variable SAKILA_DB_PASSWORD.");
        }

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
