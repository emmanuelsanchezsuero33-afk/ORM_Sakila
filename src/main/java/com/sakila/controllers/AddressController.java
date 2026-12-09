package com.sakila.controllers;

import com.sakila.data.DataContext;
import com.sakila.data.DatabaseConnection;
import com.sakila.models.Address;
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
 * Controlador encargado de administrar las direcciones.
 */
public final class AddressController extends DataContext<Address, Integer> {

    @Override
    protected boolean guardar(Address address) {
        String sql = "INSERT INTO address " +
                "(address, address2, district, city_id, postal_code, phone, location) " +
                "VALUES (?, ?, ?, ?, ?, ?, ST_GeomFromText(?))";
        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, address.getAddress());
            ps.setString(2, address.getAddress2());
            ps.setString(3, address.getDistrict());
            ps.setInt(4, address.getCity().getId());
            ps.setString(5, address.getPostalCode());
            ps.setString(6, address.getPhone());
            ps.setString(7, address.getLocation());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al registrar dirección: " + e.getMessage());
            return false;
        }
    }

    @Override
    protected Address buscarPorId(Integer id) {
        String sql = "SELECT a.*, c.city, c.country_id, p.country " +
                "FROM address a " +
                "INNER JOIN city c ON a.city_id = c.city_id " +
                "INNER JOIN country p ON c.country_id = p.country_id " +
                "WHERE a.address_id = ? " +
                "AND NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'address' " +
                "AND ir.record_id = CAST(a.address_id AS CHAR))";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirAddress(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar dirección: " + e.getMessage());
        }

        return null;
    }

    @Override
    protected ArrayList<Address> listarTodos() {
        ArrayList<Address> lista = new ArrayList<>();

        String sql = "SELECT a.*, c.city, c.country_id, p.country " +
                "FROM address a " +
                "INNER JOIN city c ON a.city_id = c.city_id " +
                "INNER JOIN country p ON c.country_id = p.country_id " +
                "WHERE NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'address' " +
                "AND ir.record_id = CAST(a.address_id AS CHAR)) " +
                "ORDER BY a.address_id";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(convertirAddress(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar direcciones: " + e.getMessage());
        }

        registros = lista;
        return lista;
    }

    @Override
    protected ArrayList<Address> buscarPorCampo(String campo, String valor) {
        ArrayList<Address> lista = new ArrayList<>();

        if (!"address".equalsIgnoreCase(campo)
                && !"district".equalsIgnoreCase(campo)
                && !"postal_code".equalsIgnoreCase(campo)
                && !"phone".equalsIgnoreCase(campo)) {
            return lista;
        }

        String sql = "SELECT a.*, c.city, c.country_id, p.country " +
                "FROM address a " +
                "INNER JOIN city c ON a.city_id = c.city_id " +
                "INNER JOIN country p ON c.country_id = p.country_id " +
                "WHERE a." + campo + " LIKE ? " +
                "AND NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'address' " +
                "AND ir.record_id = CAST(a.address_id AS CHAR))";
        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, "%" + valor + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(convertirAddress(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar direcciones: " + e.getMessage());
        }

        return lista;
    }

    @Override
    protected boolean actualizar(Address address) {
        String sql = "UPDATE address SET address = ?, address2 = ?, " +
                "district = ?, city_id = ?, postal_code = ?, phone = ?, " +
                "last_update = CURRENT_TIMESTAMP WHERE address_id = ?";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, address.getAddress());
            ps.setString(2, address.getAddress2());
            ps.setString(3, address.getDistrict());
            ps.setInt(4, address.getCity().getId());
            ps.setString(5, address.getPostalCode());
            ps.setString(6, address.getPhone());
            ps.setInt(7, address.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar dirección: " + e.getMessage());
            return false;
        }
    }

    @Override
    protected boolean desactivar(Integer id) {
        String sql = "INSERT IGNORE INTO orm_inactive_records " +
                "(table_name, record_id) VALUES ('address', ?)";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, String.valueOf(id));
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("Error al desactivar dirección: " + e.getMessage());
            return false;
        }
    }

    private Address convertirAddress(ResultSet rs) throws SQLException {
        Timestamp fecha = rs.getTimestamp("last_update");

        LocalDateTime lastUpdate = fecha != null
                ? fecha.toLocalDateTime()
                : null;

        Country country = new Country(
                rs.getInt("country_id"),
                rs.getString("country"),
                null);

        City city = new City(
                rs.getInt("city_id"),
                rs.getString("city"),
                country,
                null);

        return new Address(
                rs.getInt("address_id"),
                rs.getString("address"),
                rs.getString("address2"),
                rs.getString("district"),
                city,
                rs.getString("postal_code"),
                rs.getString("phone"),
                null,
                lastUpdate);
    }
}
