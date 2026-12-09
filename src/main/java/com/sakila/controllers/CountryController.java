package com.sakila.controllers;

import com.sakila.data.DataContext;
import com.sakila.data.DatabaseConnection;
import com.sakila.models.Country;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Controlador encargado de administrar los paises.
 */
public final class CountryController
        extends DataContext<Country, Integer> {

    @Override
    protected boolean guardar(Country country) {
        String sql = "INSERT INTO country (country) VALUES (?)";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, country.getCountry());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al registrar pais: " + e.getMessage());
            return false;
        }
    }

    @Override
    protected Country buscarPorId(Integer id) {
        String sql = "SELECT c.* FROM country c " +
                "WHERE c.country_id = ? " +
                "AND NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'country' " +
                "AND ir.record_id = CAST(c.country_id AS CHAR))";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirCountry(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar pais: " + e.getMessage());
        }

        return null;
    }

    @Override
    protected ArrayList<Country> listarTodos() {
        ArrayList<Country> lista = new ArrayList<>();

        String sql = "SELECT c.* FROM country c " +
                "WHERE NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'country' " +
                "AND ir.record_id = CAST(c.country_id AS CHAR)) " +
                "ORDER BY c.country_id";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(convertirCountry(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar paises: " + e.getMessage());
        }

        registros = lista;
        return lista;
    }

    @Override
    protected ArrayList<Country> buscarPorCampo(String campo, String valor) {
        ArrayList<Country> lista = new ArrayList<>();

        if (!"country".equalsIgnoreCase(campo)) {
            return lista;
        }

        String sql = "SELECT c.* FROM country c " +
                "WHERE c.country LIKE ? " +
                "AND NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'country' " +
                "AND ir.record_id = CAST(c.country_id AS CHAR))";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, "%" + valor + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(convertirCountry(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar paises: " + e.getMessage());
        }

        return lista;
    }

    @Override
    protected boolean actualizar(Country country) {
        String sql = "UPDATE country SET country = ?, " +
                "last_update = CURRENT_TIMESTAMP WHERE country_id = ?";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, country.getCountry());
            ps.setInt(2, country.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar pais: " + e.getMessage());
            return false;
        }
    }

    @Override
    protected boolean desactivar(Integer id) {
        String sql = "INSERT IGNORE INTO orm_inactive_records " +
                "(table_name, record_id) VALUES ('country', ?)";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, String.valueOf(id));
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("Error al desactivar pais: " + e.getMessage());
            return false;
        }
    }

    private Country convertirCountry(ResultSet rs) throws SQLException {
        Timestamp fecha = rs.getTimestamp("last_update");

        LocalDateTime lastUpdate = fecha != null
                ? fecha.toLocalDateTime()
                : null;

        return new Country(
                rs.getInt("country_id"),
                rs.getString("country"),
                lastUpdate);
    }
}
