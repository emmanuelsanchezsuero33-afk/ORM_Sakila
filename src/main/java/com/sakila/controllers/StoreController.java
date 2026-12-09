package com.sakila.controllers;

import com.sakila.data.DataContext;
import com.sakila.data.DatabaseConnection;
import com.sakila.models.Address;
import com.sakila.models.City;
import com.sakila.models.Country;
import com.sakila.models.Staff;
import com.sakila.models.Store;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Controlador para administrar las tiendas de Sakila.
 */
public class StoreController extends DataContext<Store, Integer> {

    public StoreController() {
        crearTablaInactivos();
    }

    private void crearTablaInactivos() {
        String sql = "CREATE TABLE IF NOT EXISTS orm_inactive_records (" +
                "table_name VARCHAR(100) NOT NULL, " +
                "record_id INT NOT NULL, " +
                "PRIMARY KEY (table_name, record_id))";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al crear tabla de registros inactivos", e);
        }
    }

    @Override
    protected boolean guardar(Store tienda) {
        String sql = "INSERT INTO store (manager_staff_id, address_id) VALUES (?, ?)";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, tienda.getManagerStaff().getId());
            ps.setInt(2, tienda.getAddress().getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar la tienda", e);
        }
    }

    @Override
    protected Store buscarPorId(Integer id) {
        String sql = consultaBase() +
                " WHERE s.store_id = ? " +
                "AND NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'store' " +
                "AND ir.record_id = s.store_id)";
        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirStore(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar la tienda", e);
        }

        return null;
    }

    @Override
    protected ArrayList<Store> listarTodos() {
        ArrayList<Store> tiendas = new ArrayList<>();
        String sql = consultaBase() +
                " WHERE NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'store' " +
                "AND ir.record_id = s.store_id ) " +
                "ORDER BY s.store_id";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                tiendas.add(convertirStore(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar las tiendas", e);
        }

        return tiendas;
    }

    @Override
    protected ArrayList<Store> buscarPorCampo(String campo, String valor) {
        ArrayList<Store> tiendas = new ArrayList<>();

        if (!campo.equals("store_id") && !campo.equals("manager_staff_id")
                && !campo.equals("address_id")) {
            throw new IllegalArgumentException("Campo de búsqueda no permitido");
        }

        String sql = consultaBase() +
                " WHERE s." + campo + " = ? " +
                "AND NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'store' " +
                "AND ir.record_id = s.store_id )";
        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, valor);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tiendas.add(convertirStore(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar tiendas", e);
        }

        return tiendas;
    }

    @Override
    protected boolean actualizar(Store tienda) {
        String sql = "UPDATE store SET manager_staff_id = ?, address_id = ? " +
                "WHERE store_id = ?";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, tienda.getManagerStaff().getId());
            ps.setInt(2, tienda.getAddress().getId());
            ps.setInt(3, tienda.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar la tienda", e);
        }
    }

    @Override
    protected boolean desactivar(Integer id) {
        String sql = "INSERT IGNORE INTO orm_inactive_records (table_name, record_id) " +
                "VALUES ('store', ?)";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            throw new RuntimeException("Error al desactivar la tienda", e);
        }
    }

    private String consultaBase() {
        return "SELECT s.store_id, s.manager_staff_id, s.address_id, " +
                "s.last_update, " +
                "a.address AS related_address, a.address2, a.district, " +
                "a.city_id, a.postal_code, a.phone, " +
                "a.last_update AS address_last_update, " +
                "ci.city, ci.country_id, co.country " +
                "FROM store s " +
                "LEFT JOIN address a ON s.address_id = a.address_id " +
                "LEFT JOIN city ci ON a.city_id = ci.city_id " +
                "LEFT JOIN country co ON ci.country_id = co.country_id";
    }

    private Store convertirStore(ResultSet rs) throws SQLException {
        Timestamp fecha = rs.getTimestamp("last_update");
        LocalDateTime lastUpdate = fecha != null
                ? fecha.toLocalDateTime()
                : null;

        Timestamp fechaDireccion = rs.getTimestamp("address_last_update");
        LocalDateTime addressUpdate = fechaDireccion != null
                ? fechaDireccion.toLocalDateTime()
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

        Address address = new Address(
                rs.getInt("address_id"),
                rs.getString("related_address"),
                rs.getString("address2"),
                rs.getString("district"),
                city,
                rs.getString("postal_code"),
                rs.getString("phone"),
                null,
                addressUpdate);

        Staff manager = new Staff(
                rs.getInt("manager_staff_id"),
                null,
                null,
                null,
                null,
                null,
                false,
                null,
                null,
                null);
        return new Store(
                rs.getInt("store_id"),
                manager,
                address,
                lastUpdate);
    }
}
