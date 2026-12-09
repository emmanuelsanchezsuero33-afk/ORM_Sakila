package com.sakila.controllers;

import com.sakila.data.DataContext;
import com.sakila.data.DatabaseConnection;
import com.sakila.models.City;
import com.sakila.models.Country;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Controlador encargado de administrar las ciudades.
 */
public final class CityController extends DataContext<City, Integer> {

    @Override
    protected boolean guardar(City city) {
        String sql = "INSERT INTO city (city, country_id) VALUES (?, ?)";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, city.getCity());
            ps.setInt(2, city.getCountry().getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al registrar ciudad: " + e.getMessage());
            return false;
        }
    }

    @Override
    protected City buscarPorId(Integer id) {
        String sql = "SELECT c.*, p.country FROM city c " +
                "INNER JOIN country p ON c.country_id = p.country_id " +
                "WHERE c.city_id = ? " +
                "AND NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'city' " +
                "AND ir.record_id = CAST(c.city_id AS CHAR))";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirCity(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar ciudad: " + e.getMessage());
        }

        return null;
    }

    @Override
    protected ArrayList<City> listarTodos() {
        ArrayList<City> lista = new ArrayList<>();

        String sql = "SELECT c.*, p.country FROM city c " +
                "INNER JOIN country p ON c.country_id = p.country_id " +
                "WHERE NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'city' " +
                "AND ir.record_id = CAST(c.city_id AS CHAR)) " +
                "ORDER BY c.city_id";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(convertirCity(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar ciudades: " + e.getMessage());
        }

        registros = lista;
        return lista;
    }

    @Override
    protected ArrayList<City> buscarPorCampo(String campo, String valor) {
        ArrayList<City> lista = new ArrayList<>();

        if (!"city".equalsIgnoreCase(campo)) {
            return lista;
        }

        String sql = "SELECT c.*, p.country FROM city c " +
                "INNER JOIN country p ON c.country_id = p.country_id " +
                "WHERE c.city LIKE ? " +
                "AND NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'city' " +
                "AND ir.record_id = CAST(c.city_id AS CHAR))";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, "%" + valor + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(convertirCity(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar ciudades: " + e.getMessage());
        }

        return lista;
    }

    @Override
    protected boolean actualizar(City city) {
        String sql = "UPDATE city SET city = ?, country_id = ?, " +
                "last_update = CURRENT_TIMESTAMP WHERE city_id = ?";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, city.getCity());
            ps.setInt(2, city.getCountry().getId());
            ps.setInt(3, city.getId());

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("Error al actualizar ciudad: " + e.getMessage());
            return false;
        }
    }

    @Override
    protected boolean desactivar(Integer id) {
        String sql = "INSERT IGNORE INTO orm_inactive_records " +
                "(table_name, record_id) VALUES ('city', ?)";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, String.valueOf(id));
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al desactivar ciudad: " + e.getMessage());
            return false;
        }
    }

    private City convertirCity(ResultSet rs) throws SQLException {
        Timestamp fecha = rs.getTimestamp("last_update");

        LocalDateTime lastUpdate = fecha != null
                ? fecha.toLocalDateTime()
                : null;

        Country country = new Country(
                rs.getInt("country_id"),
                rs.getString("country"),
                null);

        return new City(
                rs.getInt("city_id"),
                rs.getString("city"),
                country,
                lastUpdate);
    }
}
