package com.sakila.controllers;

import com.sakila.data.DataContext;
import com.sakila.data.DatabaseConnection;
import com.sakila.models.Film;
import com.sakila.models.FilmText;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Controlador para administrar los textos descriptivos de las películas.
 */
public class FilmTextController extends DataContext<FilmText, Integer> {

    public FilmTextController() {
        crearTablaInactivos();
    }

    private void crearTablaInactivos() {
        String sql = "CREATE TABLE IF NOT EXISTS orm_inactive_film_text (" +
                "film_id INT NOT NULL PRIMARY KEY)";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al crear tabla de textos inactivos", e);
        }
    }

    @Override
    protected boolean guardar(FilmText texto) {
        String sql = "INSERT INTO film_text " +
                "(film_id, title, description) VALUES (?, ?, ?)";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, texto.getId());
            ps.setString(2, texto.getTitle());
            ps.setString(3, texto.getDescription());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar el texto", e);
        }
    }

    @Override
    protected FilmText buscarPorId(Integer id) {
        String sql = consultaBase() + " AND ft.film_id = ?";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirFilmText(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar el texto", e);
        }

        return null;
    }

    @Override
    protected ArrayList<FilmText> listarTodos() {
        ArrayList<FilmText> textos = new ArrayList<>();

        String sql = consultaBase() + " ORDER BY ft.film_id";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                textos.add(convertirFilmText(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar los textos", e);
        }

        return textos;
    }

    @Override
    protected ArrayList<FilmText> buscarPorCampo(
            String campo, String valor) {

        if (!campo.equals("film_id") &&
                !campo.equals("title") &&
                !campo.equals("description")) {

            throw new IllegalArgumentException(
                    "Campo de búsqueda no permitido");
        }

        ArrayList<FilmText> textos = new ArrayList<>();

        String sql = consultaBase() + " AND ft." + campo + " LIKE ?";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, "%" + valor + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    textos.add(convertirFilmText(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar los textos", e);
        }

        return textos;
    }

    @Override
    protected boolean actualizar(FilmText texto) {
        String sql = "UPDATE film_text SET title = ?, description = ? " +
                "WHERE film_id = ?";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, texto.getTitle());
            ps.setString(2, texto.getDescription());
            ps.setInt(3, texto.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar el texto", e);
        }
    }

    @Override
    protected boolean desactivar(Integer id) {
        String sql = "INSERT IGNORE INTO orm_inactive_film_text " +
                "(film_id) VALUES (?)";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al desactivar el texto", e);
        }
    }

    private String consultaBase() {
        return "SELECT ft.film_id, ft.title, ft.description " +
                "FROM film_text ft " +
                "WHERE NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_film_text i " +
                "WHERE i.film_id = ft.film_id)";
    }

    private FilmText convertirFilmText(ResultSet rs)
            throws SQLException {

        int filmId = rs.getInt("film_id");

        Film film = new Film(
                filmId,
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

        return new FilmText(
                filmId,
                rs.getString("title"),
                rs.getString("description"),
                film);
    }
}