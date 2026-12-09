package com.sakila.controllers;

import com.sakila.data.DataContext;
import com.sakila.data.DatabaseConnection;
import com.sakila.models.Address;
import com.sakila.models.City;
import com.sakila.models.Country;
import com.sakila.models.Customer;
import com.sakila.models.Store;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Controlador encargado de administrar los clientes.
 */
public final class CustomerController
        extends DataContext<Customer, Integer> {

    @Override
    protected boolean guardar(Customer customer) {
        String sql = "INSERT INTO customer " +
                "(store_id, first_name, last_name, email, address_id, active) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, customer.getStore().getId());
            ps.setString(2, customer.getFirstName());
            ps.setString(3, customer.getLastName());
            ps.setString(4, customer.getEmail());
            ps.setInt(5, customer.getAddress().getId());
            ps.setBoolean(6, customer.isActive());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al registrar cliente: " + e.getMessage());
            return false;
        }
    }

    @Override
    protected Customer buscarPorId(Integer id) {
        String sql = consultaBase() +
                " WHERE cu.customer_id = ? " +
                "AND NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'customer' " +
                "AND ir.record_id = CAST(cu.customer_id AS CHAR))";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirCustomer(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar cliente: " + e.getMessage());
        }

        return null;
    }

    @Override
    protected ArrayList<Customer> listarTodos() {
        ArrayList<Customer> lista = new ArrayList<>();

        String sql = consultaBase() +
                " WHERE NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'customer' " +
                "AND ir.record_id = CAST(cu.customer_id AS CHAR)) " +
                "ORDER BY cu.customer_id";
        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(convertirCustomer(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar clientes: " + e.getMessage());
        }

        registros = lista;
        return lista;
    }

    @Override
    protected ArrayList<Customer> buscarPorCampo(String campo, String valor) {
        ArrayList<Customer> lista = new ArrayList<>();

        if (!"first_name".equalsIgnoreCase(campo)
                && !"last_name".equalsIgnoreCase(campo)
                && !"email".equalsIgnoreCase(campo)) {
            return lista;
        }

        String sql = consultaBase() +
                " WHERE cu." + campo + " LIKE ? " +
                "AND NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'customer' " +
                "AND ir.record_id = CAST(cu.customer_id AS CHAR))";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, "%" + valor + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(convertirCustomer(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar clientes: " + e.getMessage());
        }

        return lista;
    }

    @Override
    protected boolean actualizar(Customer customer) {
        String sql = "UPDATE customer SET store_id = ?, first_name = ?, " +
                "last_name = ?, email = ?, address_id = ?, active = ?, " +
                "last_update = CURRENT_TIMESTAMP WHERE customer_id = ?";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, customer.getStore().getId());
            ps.setString(2, customer.getFirstName());
            ps.setString(3, customer.getLastName());
            ps.setString(4, customer.getEmail());
            ps.setInt(5, customer.getAddress().getId());
            ps.setBoolean(6, customer.isActive());
            ps.setInt(7, customer.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar cliente: " + e.getMessage());
            return false;
        }
    }

    @Override
    protected boolean desactivar(Integer id) {
        String sql = "INSERT IGNORE INTO orm_inactive_records " +
                "(table_name, record_id) VALUES ('customer', ?)";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, String.valueOf(id));
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al desactivar cliente: " + e.getMessage());
            return false;
        }
    }

    private String consultaBase() {
        return "SELECT cu.*, s.store_id AS related_store_id, " +
                "a.address AS related_address, a.address2, a.district, " +
                "a.city_id, a.postal_code, a.phone, a.location, " +
                "a.last_update AS address_last_update, " +
                "ci.city, ci.country_id, co.country " +
                "FROM customer cu " +
                "INNER JOIN store s ON cu.store_id = s.store_id " +
                "INNER JOIN address a ON cu.address_id = a.address_id " +
                "INNER JOIN city ci ON a.city_id = ci.city_id " +
                "INNER JOIN country co ON ci.country_id = co.country_id";
    }

    private Customer convertirCustomer(ResultSet rs) throws SQLException {

        Timestamp fecha = rs.getTimestamp("last_update");

        LocalDateTime lastUpdate = fecha != null
                ? fecha.toLocalDateTime()
                : null;

        Timestamp fechaDireccion = rs.getTimestamp("address_last_update");

        LocalDateTime addressUpdate = fechaDireccion != null
                ? fechaDireccion.toLocalDateTime()
                : null;

        Timestamp fechaCreacion = rs.getTimestamp("create_date");

        LocalDateTime createDate = fechaCreacion != null
                ? fechaCreacion.toLocalDateTime()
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

        Store store = new Store(
                rs.getInt("related_store_id"),
                null,
                null,
                null);

        return new Customer(
                rs.getInt("customer_id"),
                store,
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                address,
                rs.getBoolean("active"),
                createDate,
                lastUpdate);
    }
}
