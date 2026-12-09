package com.sakila.controllers;

import com.sakila.data.DataContext;
import com.sakila.data.DatabaseConnection;
import com.sakila.models.Film;
import com.sakila.models.Inventory;
import com.sakila.models.Store;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Controlador para administrar el inventario de películas.
 */
public class InventoryController extends DataContext<Inventory, Integer> {

    public InventoryController() {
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
    protected boolean guardar(Inventory inventario) {
        String sql = "INSERT INTO inventory (film_id, store_id) VALUES (?, ?)";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, inventario.getFilm().getId());
            ps.setInt(2, inventario.getStore().getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar el inventario", e);
        }
    }

    @Override
    protected Inventory buscarPorId(Integer id) {
        String sql = consultaBase() +
                " WHERE i.inventory_id = ? " +
                "AND NOT EXISTS (SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'inventory' AND ir.record_id = i.inventory_id)";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirInventory(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar el inventario", e);
        }

        return null;
    }

    @Override
    protected ArrayList<Inventory> listarTodos() {
        ArrayList<Inventory> inventarios = new ArrayList<>();
        String sql = consultaBase() +
                " WHERE NOT EXISTS (SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'inventory' AND ir.record_id = i.inventory_id) " +
                "ORDER BY i.inventory_id";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                inventarios.add(convertirInventory(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar el inventario", e);
        }

        return inventarios;
    }

    @Override
    protected ArrayList<Inventory> buscarPorCampo(String campo, String valor) {
        if (!campo.equals("film_id") && !campo.equals("store_id")
                && !campo.equals("inventory_id")) {
            throw new IllegalArgumentException("Campo de búsqueda no permitido");
        }

        ArrayList<Inventory> inventarios = new ArrayList<>();
        String sql = consultaBase() +
                " WHERE i." + campo + " = ? " +
                "AND NOT EXISTS (SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'inventory' AND ir.record_id = i.inventory_id)";
        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, valor);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    inventarios.add(convertirInventory(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar inventario", e);
        }

        return inventarios;
    }

    @Override
    protected boolean actualizar(Inventory inventario) {
        String sql = "UPDATE inventory SET film_id = ?, store_id = ? " +
                "WHERE inventory_id = ?";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, inventario.getFilm().getId());
            ps.setInt(2, inventario.getStore().getId());
            ps.setInt(3, inventario.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar el inventario", e);
        }
    }

    @Override
    protected boolean desactivar(Integer id) {
        String sql = "INSERT IGNORE INTO orm_inactive_records (table_name, record_id) " +
                "VALUES ('inventory', ?)";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al desactivar el inventario", e);
        }
    }

    private String consultaBase() {
        return "SELECT i.inventory_id, i.film_id, i.store_id, i.last_update, " +
                "f.title, f.description, f.release_year, f.language_id, " +
                "f.original_language_id, f.rental_duration, f.rental_rate, " +
                "f.length, f.replacement_cost, f.rating, f.special_features, " +
                "f.last_update AS film_last_update " +
                "FROM inventory i " +
                "INNER JOIN film f ON i.film_id = f.film_id";
    }

    private Inventory convertirInventory(ResultSet rs) throws SQLException {
        Timestamp fechaInventario = rs.getTimestamp("last_update");
        LocalDateTime inventoryUpdate = fechaInventario != null
                ? fechaInventario.toLocalDateTime()
                : null;

        Timestamp fechaFilm = rs.getTimestamp("film_last_update");
        LocalDateTime filmUpdate = fechaFilm != null
                ? fechaFilm.toLocalDateTime()
                : null;

        Film film = new Film(
                rs.getInt("film_id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getObject("release_year", Integer.class),
                null,
                null,
                rs.getInt("rental_duration"),
                rs.getBigDecimal("rental_rate"),
                rs.getObject("length", Integer.class),
                rs.getBigDecimal("replacement_cost"),
                rs.getString("rating"),
                null,
                filmUpdate);

        Store store = new Store(
                rs.getInt("store_id"),
                null,
                null,
                null);

        return new Inventory(
                rs.getInt("inventory_id"),
                film,
                store,
                inventoryUpdate);
    }
}
