package com.sakila.controllers;

import com.sakila.data.DataContext;
import com.sakila.data.DatabaseConnection;
import com.sakila.models.Customer;
import com.sakila.models.Payment;
import com.sakila.models.Rental;
import com.sakila.models.Staff;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Controlador para administrar los pagos de Sakila.
 */
public class PaymentController extends DataContext<Payment, Integer> {

    public PaymentController() {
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
    protected boolean guardar(Payment pago) {
        String sql = "INSERT INTO payment (customer_id, staff_id, rental_id, amount) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, pago.getCustomer().getId());
            ps.setInt(2, pago.getStaff().getId());
            ps.setInt(3, pago.getRental().getId());
            ps.setBigDecimal(4, pago.getAmount());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar el pago", e);
        }
    }

    @Override
    protected Payment buscarPorId(Integer id) {
        String sql = consultaBase() +
                " WHERE p.payment_id = ? " +
                "AND NOT EXISTS (SELECT 1 FROM orm_inactive_records i " +
                "WHERE i.table_name = 'payment' " +
                "AND i.record_id = p.payment_id)";
        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirPayment(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar el pago", e);
        }

        return null;
    }

    @Override
    protected ArrayList<Payment> listarTodos() {
        ArrayList<Payment> pagos = new ArrayList<>();
        String sql = consultaBase() +
                " WHERE NOT EXISTS (SELECT 1 FROM orm_inactive_records i " +
                "WHERE i.table_name = 'payment' " +
                "AND i.record_id = p.payment_id) " +
                "ORDER BY p.payment_id";
        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                pagos.add(convertirPayment(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar pagos", e);
        }

        return pagos;
    }

    @Override
    protected ArrayList<Payment> buscarPorCampo(String campo, String valor) {
        if (!campo.equals("customer_id") && !campo.equals("staff_id")
                && !campo.equals("rental_id") && !campo.equals("payment_id")) {
            throw new IllegalArgumentException("Campo de búsqueda no permitido");
        }

        ArrayList<Payment> pagos = new ArrayList<>();
        String sql = consultaBase() +
                " WHERE p." + campo + " = ? " +
                "AND NOT EXISTS (SELECT 1 FROM orm_inactive_records i " +
                "WHERE i.table_name = 'payment' " +
                "AND i.record_id = p.payment_id)";
        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, valor);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pagos.add(convertirPayment(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar pagos", e);
        }

        return pagos;
    }

    @Override
    protected boolean actualizar(Payment pago) {
        String sql = "UPDATE payment SET customer_id = ?, staff_id = ?, " +
                "rental_id = ?, amount = ? WHERE payment_id = ?";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, pago.getCustomer().getId());
            ps.setInt(2, pago.getStaff().getId());
            ps.setInt(3, pago.getRental().getId());
            ps.setBigDecimal(4, pago.getAmount());
            ps.setInt(5, pago.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar el pago", e);
        }
    }

    @Override
    protected boolean desactivar(Integer id) {
        String sql = "INSERT IGNORE INTO orm_inactive_records (table_name, record_id) " +
                "VALUES ('payment', ?)";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al desactivar el pago", e);
        }
    }

    private String consultaBase() {
        return "SELECT p.payment_id, p.customer_id, p.staff_id, " +
                "p.rental_id, p.amount, p.payment_date " +
                "FROM payment p";
    }

    private Payment convertirPayment(ResultSet rs) throws SQLException {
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

        Rental rental = new Rental(
                rs.getInt("rental_id"),
                null,
                null,
                null,
                null,
                null,
                null);

        BigDecimal amount = rs.getBigDecimal("amount");

        Timestamp fecha = rs.getTimestamp("payment_date");
        LocalDateTime paymentDate = fecha != null
                ? fecha.toLocalDateTime()
                : null;

        return new Payment(
                rs.getInt("payment_id"),
                customer,
                staff,
                rental,
                amount,
                paymentDate);
    }
}
