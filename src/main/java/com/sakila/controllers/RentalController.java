package com.sakila.controllers;

import com.sakila.data.DataContext;
import com.sakila.data.DatabaseConnection;
import com.sakila.models.Customer;
import com.sakila.models.Inventory;
import com.sakila.models.Rental;
import com.sakila.models.Staff;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Controlador para administrar los alquileres de Sakila.
 */
public class RentalController extends DataContext<Rental, Integer> {

    public RentalController() {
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
    protected boolean guardar(Rental alquiler) {
        String sql = "INSERT INTO rental (rental_date, inventory_id, customer_id, " +
                "return_date, staff_id) VALUES (?, ?, ?, ?, ?)";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(alquiler.getRentalDate()));
            ps.setInt(2, alquiler.getInventory().getId());
            ps.setInt(3, alquiler.getCustomer().getId());

            if (alquiler.getReturnDate() != null) {
                ps.setTimestamp(4, Timestamp.valueOf(alquiler.getReturnDate()));
            } else {
                ps.setNull(4, java.sql.Types.TIMESTAMP);
            }

            ps.setInt(5, alquiler.getStaff().getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar el alquiler", e);
        }
    }

    @Override
    protected Rental buscarPorId(Integer id) {
        String sql = consultaBase() +
                " WHERE r.rental_id = ? " +
                "AND NOT EXISTS (SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'rental' AND ir.record_id = r.rental_id)";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirRental(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar el alquiler", e);
        }

        return null;
    }

    @Override
    protected ArrayList<Rental> listarTodos() {
        ArrayList<Rental> alquileres = new ArrayList<>();
        String sql = consultaBase() +
                " WHERE NOT EXISTS (SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'rental' AND ir.record_id = r.rental_id) " +
                "ORDER BY r.rental_id";
        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                alquileres.add(convertirRental(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar alquileres", e);
        }

        return alquileres;
    }

    @Override
    protected ArrayList<Rental> buscarPorCampo(String campo, String valor) {
        if (!campo.equals("customer_id") && !campo.equals("inventory_id")
                && !campo.equals("staff_id") && !campo.equals("rental_id")) {
            throw new IllegalArgumentException("Campo de búsqueda no permitido");
        }

        ArrayList<Rental> alquileres = new ArrayList<>();
        String sql = consultaBase() +
                " WHERE r." + campo + " = ? " +
                "AND NOT EXISTS (SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'rental' AND ir.record_id = r.rental_id)";
        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, valor);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    alquileres.add(convertirRental(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar alquileres", e);
        }

        return alquileres;
    }

    @Override
    protected boolean actualizar(Rental alquiler) {
        String sql = "UPDATE rental SET rental_date = ?, inventory_id = ?, " +
                "customer_id = ?, return_date = ?, staff_id = ? " +
                "WHERE rental_id = ?";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(alquiler.getRentalDate()));
            ps.setInt(2, alquiler.getInventory().getId());
            ps.setInt(3, alquiler.getCustomer().getId());

            if (alquiler.getReturnDate() != null) {
                ps.setTimestamp(4, Timestamp.valueOf(alquiler.getReturnDate()));
            } else {
                ps.setNull(4, java.sql.Types.TIMESTAMP);
            }

            ps.setInt(5, alquiler.getStaff().getId());
            ps.setInt(6, alquiler.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar el alquiler", e);
        }
    }

    @Override
    protected boolean desactivar(Integer id) {
        String sql = "INSERT IGNORE INTO orm_inactive_records (table_name, record_id) " +
                "VALUES ('rental', ?)";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al desactivar el alquiler", e);
        }
    }

    private String consultaBase() {
        return "SELECT r.rental_id, r.rental_date, r.inventory_id, " +
                "r.customer_id, r.return_date, r.staff_id, r.last_update " +
                "FROM rental r";
    }

    private Rental convertirRental(ResultSet rs) throws SQLException {
        Timestamp fechaAlquiler = rs.getTimestamp("rental_date");
        LocalDateTime rentalDate = fechaAlquiler != null
                ? fechaAlquiler.toLocalDateTime()
                : null;

        Timestamp fechaDevolucion = rs.getTimestamp("return_date");
        LocalDateTime returnDate = fechaDevolucion != null
                ? fechaDevolucion.toLocalDateTime()
                : null;

        Timestamp fechaActualizacion = rs.getTimestamp("last_update");
        LocalDateTime lastUpdate = fechaActualizacion != null
                ? fechaActualizacion.toLocalDateTime()
                : null;

        Inventory inventory = new Inventory(
                rs.getInt("inventory_id"),
                null,
                null,
                null);

        Customer customer = new Customer(
                rs.getInt("customer_id"),
                null,
                null,
                null,
                null,
                null,
                false,
                null,
                null);

        Staff staff = new Staff(
                rs.getInt("staff_id"),
                null,
                null,
                null,
                null,
                null,
                false,
                null,
                null,
                null);

        return new Rental(
                rs.getInt("rental_id"),
                rentalDate,
                inventory,
                customer,
                staff,
                returnDate,
                lastUpdate);
    }
}
