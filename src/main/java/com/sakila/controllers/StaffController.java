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
 * Controlador para administrar el personal de Sakila.
 */
public class StaffController extends DataContext<Staff, Integer> {

    public StaffController() {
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
    protected boolean guardar(Staff empleado) {
        String sql = "INSERT INTO staff (first_name, last_name, address_id, " +
                "email, store_id, active, username, password) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, empleado.getFirstName());
            ps.setString(2, empleado.getLastName());
            ps.setInt(3, empleado.getAddress().getId());
            ps.setString(4, empleado.getEmail());
            ps.setInt(5, empleado.getStore().getId());
            ps.setBoolean(6, empleado.isActive());
            ps.setString(7, empleado.getUsername());
            ps.setString(8, empleado.getPassword());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar el empleado", e);
        }
    }

    @Override
    protected Staff buscarPorId(Integer id) {
        String sql = consultaBase() +
                " WHERE st.staff_id = ? " +
                "AND NOT EXISTS (SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'staff' AND ir.record_id = st.staff_id)";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirStaff(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar el empleado", e);
        }

        return null;
    }

    @Override
    protected ArrayList<Staff> listarTodos() {
        ArrayList<Staff> empleados = new ArrayList<>();
        String sql = consultaBase() +
                " WHERE NOT EXISTS (SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'staff' AND ir.record_id = st.staff_id) " +
                "ORDER BY st.staff_id";
        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                empleados.add(convertirStaff(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar empleados", e);
        }

        return empleados;
    }

    @Override
    protected ArrayList<Staff> buscarPorCampo(String campo, String valor) {
        if (!campo.equals("first_name") && !campo.equals("last_name")
                && !campo.equals("username") && !campo.equals("email")) {
            throw new IllegalArgumentException("Campo de búsqueda no permitido");
        }

        ArrayList<Staff> empleados = new ArrayList<>();
        String sql = consultaBase() +
                " WHERE st." + campo + " LIKE ? " +
                "AND NOT EXISTS (SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'staff' AND ir.record_id = st.staff_id)";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, "%" + valor + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    empleados.add(convertirStaff(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar empleados", e);
        }

        return empleados;
    }

    @Override
    protected boolean actualizar(Staff empleado) {
        String sql = "UPDATE staff SET first_name = ?, last_name = ?, " +
                "address_id = ?, email = ?, store_id = ?, active = ?, " +
                "username = ?, password = ? WHERE staff_id = ?";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, empleado.getFirstName());
            ps.setString(2, empleado.getLastName());
            ps.setInt(3, empleado.getAddress().getId());
            ps.setString(4, empleado.getEmail());
            ps.setInt(5, empleado.getStore().getId());
            ps.setBoolean(6, empleado.isActive());
            ps.setString(7, empleado.getUsername());
            ps.setString(8, empleado.getPassword());
            ps.setInt(9, empleado.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar el empleado", e);
        }
    }

    @Override
    protected boolean desactivar(Integer id) {
        String sql = "INSERT IGNORE INTO orm_inactive_records (table_name, record_id) " +
                "VALUES ('staff', ?)";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al desactivar el empleado", e);
        }
    }

    private String consultaBase() {
        return "SELECT st.*, " +
                "a.address AS related_address, a.address2, a.district, " +
                "a.city_id, a.postal_code, a.phone, " +
                "a.last_update AS address_last_update, " +
                "ci.city, ci.country_id, co.country " +
                "FROM staff st " +
                "INNER JOIN address a ON st.address_id = a.address_id " +
                "INNER JOIN city ci ON a.city_id = ci.city_id " +
                "INNER JOIN country co ON ci.country_id = co.country_id";
    }

    private Staff convertirStaff(ResultSet rs) throws SQLException {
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

        Store store = new Store(
                rs.getInt("store_id"),
                null,
                null,
                null);

        return new Staff(
                rs.getInt("staff_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                address,
                rs.getString("email"),
                store,
                rs.getBoolean("active"),
                rs.getString("username"),
                rs.getString("password"),
                lastUpdate);
    }
}
