package com.sakila.controllers;

import com.sakila.data.DataContext;
import com.sakila.data.DatabaseConnection;
import com.sakila.models.Category;
import com.sakila.models.Film;
import com.sakila.models.FilmCategory;
import com.sakila.models.FilmCategoryId;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Controlador para administrar las relaciones entre películas y categorías.
 */
public class FilmCategoryController
        extends DataContext<FilmCategory, FilmCategoryId> {

    public FilmCategoryController() {
        crearTablaInactivos();
    }

    private void crearTablaInactivos() {
        String sql = "CREATE TABLE IF NOT EXISTS orm_inactive_film_category (" +
                "film_id INT NOT NULL, " +
                "category_id INT NOT NULL, " +
                "PRIMARY KEY (film_id, category_id))";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al crear tabla de categorías inactivas", e);
        }
    }

    @Override
    protected boolean guardar(FilmCategory relacion) {
        String sql = "INSERT INTO film_category (film_id, category_id) " +
                "VALUES (?, ?)";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, relacion.getId().getFilmId());
            ps.setInt(2, relacion.getId().getCategoryId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar la relación", e);
        }
    }

    @Override
    protected FilmCategory buscarPorId(FilmCategoryId id) {
        String sql = consultaBase() +
                " AND fc.film_id = ? AND fc.category_id = ?";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id.getFilmId());
            ps.setInt(2, id.getCategoryId());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirFilmCategory(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar la relación", e);
        }

        return null;
    }

    @Override
    protected ArrayList<FilmCategory> listarTodos() {
        ArrayList<FilmCategory> relaciones = new ArrayList<>();

        String sql = consultaBase() +
                " ORDER BY fc.film_id, fc.category_id";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                relaciones.add(convertirFilmCategory(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar las relaciones", e);
        }

        return relaciones;
    }

    @Override
    protected ArrayList<FilmCategory> buscarPorCampo(
            String campo, String valor) {

        if (!campo.equals("film_id") && !campo.equals("category_id")) {
            throw new IllegalArgumentException(
                    "Campo de búsqueda no permitido");
        }

        ArrayList<FilmCategory> relaciones = new ArrayList<>();

        String sql = consultaBase() + "AND fc." + campo + " = ?";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, valor);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    relaciones.add(convertirFilmCategory(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar las relaciones", e);
        }

        return relaciones;
    }

    @Override
    protected boolean actualizar(FilmCategory relacion) {
        String sql = "UPDATE film_category SET last_update = ? " +
                "WHERE film_id = ? AND category_id = ?";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setTimestamp(1,
                    Timestamp.valueOf(relacion.getLastUpdate()));

            ps.setInt(2, relacion.getId().getFilmId());
            ps.setInt(3, relacion.getId().getCategoryId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar la relación", e);
        }
    }

    @Override
    protected boolean desactivar(FilmCategoryId id) {
        String sql = "INSERT IGNORE INTO orm_inactive_film_category " +
                "(film_id, category_id) VALUES (?, ?)";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id.getFilmId());
            ps.setInt(2, id.getCategoryId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al desactivar la relación", e);
        }
    }

    private String consultaBase() {

        return "SELECT fc.film_id, fc.category_id, fc.last_update " +
                "FROM film_category fc " +
                "WHERE NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_film_category ia " +
                "WHERE ia.film_id = fc.film_id " +
                "AND ia.category_id = fc.category_id)";
    }

    private FilmCategory convertirFilmCategory(ResultSet rs)
            throws SQLException {

        Timestamp fecha = rs.getTimestamp("last_update");

        LocalDateTime lastUpdate = fecha != null
                ? fecha.toLocalDateTime()
                : null;

        Film film = new Film(
                rs.getInt("film_id"),
                null,
                null,
                null,
                null,
                null,
                0,
                null,
                null,
                null,
                null,
                null,
                null);

        Category category = new Category(
                rs.getInt("category_id"),
                null,
                null);

        FilmCategoryId id = new FilmCategoryId(
                rs.getInt("film_id"),
                rs.getInt("category_id"));

        return new FilmCategory(id, film, category, lastUpdate);
    }
}