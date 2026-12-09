package com.sakila.controllers;

import com.sakila.data.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Controlador encargado de consultar las estadísticas
 * generales de la base de datos Sakila.
 */
public class StatisticsController {

    private int contarRegistros(String tabla) {

        String sql = "SELECT COUNT(*) FROM " + tabla;

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement consulta = conexion.prepareStatement(sql);
                ResultSet resultado = consulta.executeQuery()) {

            if (resultado.next()) {
                return resultado.getInt(1);
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar " + tabla + ": "
                    + e.getMessage());
        }

        return 0;
    }

    public int totalActores() {
        return contarRegistros("actor");
    }

    public int totalPeliculas() {
        return contarRegistros("film");
    }

    public int totalClientes() {
        return contarRegistros("customer");
    }

    public int totalAlquileres() {
        return contarRegistros("rental");
    }

    public int totalEmpleados() {
        return contarRegistros("staff");
    }

    public int totalTiendas() {
        return contarRegistros("store");
    }

    public double totalIngresos() {

        String sql = "SELECT COALESCE(SUM(amount), 0) FROM payment";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement consulta = conexion.prepareStatement(sql);
                ResultSet resultado = consulta.executeQuery()) {

            if (resultado.next()) {
                return resultado.getDouble(1);
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar ingresos: "
                    + e.getMessage());
        }

        return 0.0;
    }
}
