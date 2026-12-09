package com.sakila.controllers;

import com.sakila.data.DataContext;
import com.sakila.data.DatabaseConnection;
import com.sakila.models.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Controlador encargado de administrar las categorias de peliculas.
 */
public final class CategoryController
        extends DataContext<Category, Integer> {

    @Override
    protected boolean guardar(Category category) {
        String sql = "INSERT INTO category (name) VALUES (?)";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, category.getName());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al registrar categoria: " + e.getMessage());
            return false;
        }
    }

    @Override
    protected Category buscarPorId(Integer id) {
        String sql = "SELECT c.* FROM category c " +
                "WHERE c.category_id = ? " +
                "AND NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'category' " +
                "AND ir.record_id = CAST(c.category_id AS CHAR))";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirCategory(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar categoria: " + e.getMessage());
        }

        return null;
    }

    @Override
    protected ArrayList<Category> listarTodos() {
        ArrayList<Category> lista = new ArrayList<>();

        String sql = "SELECT c.* FROM category c " +
                "WHERE NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'category' " +
                "AND ir.record_id = CAST(c.category_id AS CHAR)) " +
                "ORDER BY c.category_id";
        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(convertirCategory(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar categorias: " + e.getMessage());
        }

        registros = lista;
        return lista;
    }

    @Override
    protected ArrayList<Category> buscarPorCampo(String campo, String valor) {
        ArrayList<Category> lista = new ArrayList<>();

        if (!"name".equalsIgnoreCase(campo)) {
            return lista;
        }

        String sql = "SELECT c.* FROM category c " +
                "WHERE c.name LIKE ? " +
                "AND NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'category' " +
                "AND ir.record_id = CAST(c.category_id AS CHAR))";
        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, "%" + valor + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(convertirCategory(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar categorias: " + e.getMessage());
        }

        return lista;
    }

    @Override
    protected boolean actualizar(Category category) {
        String sql = "UPDATE category SET name = ?, " +
                "last_update = CURRENT_TIMESTAMP WHERE category_id = ?";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, category.getName());
            ps.setInt(2, category.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar categoria: " + e.getMessage());
            return false;
        }
    }

    @Override
    protected boolean desactivar(Integer id) {
        String sql = "INSERT IGNORE INTO orm_inactive_records " +
                "(table_name, record_id) VALUES ('category', ?)";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, String.valueOf(id));
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al desactivar categoria: " + e.getMessage());
            return false;
        }
    }

    private Category convertirCategory(ResultSet rs) throws SQLException {
        Timestamp fecha = rs.getTimestamp("last_update");

        LocalDateTime lastUpdate = fecha != null
                ? fecha.toLocalDateTime()
                : null;

        return new Category(
                rs.getInt("category_id"),
                rs.getString("name"),
                lastUpdate);
    }
}
