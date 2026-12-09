package com.sakila.controllers;

import com.sakila.data.DataContext;
import com.sakila.data.DatabaseConnection;
import com.sakila.models.Film;
import com.sakila.models.Language;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.time.LocalDateTime;

/**
 * Controlador encargado de administrar las peliculas.
 */
public final class FilmController extends DataContext<Film, Integer> {

    private String filtroActivo() {
        return " NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'film' " +
                "AND ir.record_id = CAST(f.film_id AS CHAR)) ";
    }

    @Override
    protected boolean guardar(Film film) {
        String sql = "INSERT INTO film " +
                "(title, description, release_year, language_id, " +
                "original_language_id, rental_duration, rental_rate, " +
                "length, replacement_cost, rating, special_features) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, film.getTitle());
            ps.setString(2, film.getDescription());

            if (film.getReleaseYear() == null) {
                ps.setNull(3, java.sql.Types.INTEGER);
            } else {
                ps.setInt(3, film.getReleaseYear());
            }

            ps.setInt(4, film.getLanguage().getId());

            if (film.getOriginalLanguage() == null) {
                ps.setNull(5, java.sql.Types.INTEGER);
            } else {
                ps.setInt(5, film.getOriginalLanguage().getId());
            }

            ps.setInt(6, film.getRentalDuration());
            ps.setBigDecimal(7, film.getRentalRate());

            if (film.getLength() == null) {
                ps.setNull(8, java.sql.Types.SMALLINT);
            } else {
                ps.setInt(8, film.getLength());
            }

            ps.setBigDecimal(9, film.getReplacementCost());
            ps.setString(10, film.getRating());
            ps.setString(11, film.getSpecialFeatures());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al registrar pelicula: " + e.getMessage());
            return false;
        }
    }

    @Override
    protected Film buscarPorId(Integer id) {
        String sql = "SELECT f.*, l.name AS language_name, " +
                "ol.name AS original_language_name " +
                "FROM film f " +
                "INNER JOIN language l ON f.language_id = l.language_id " +
                "LEFT JOIN language ol ON f.original_language_id = ol.language_id " +
                "WHERE f.film_id = ? AND " + filtroActivo();

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirFilm(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar pelicula: " + e.getMessage());
        }

        return null;
    }

    @Override
    protected ArrayList<Film> buscarPorCampo(String campo, String valor) {
        ArrayList<Film> lista = new ArrayList<>();

        if (!"title".equalsIgnoreCase(campo)
                && !"description".equalsIgnoreCase(campo)
                && !"rating".equalsIgnoreCase(campo)) {
            return lista;
        }

        String sql = "SELECT f.*, l.name AS language_name, " +
                "ol.name AS original_language_name " +
                "FROM film f " +
                "INNER JOIN language l ON f.language_id = l.language_id " +
                "LEFT JOIN language ol ON f.original_language_id = ol.language_id " +
                "WHERE f." + campo + " LIKE ? AND " + filtroActivo();

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, "%" + valor + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(convertirFilm(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar peliculas: " + e.getMessage());
        }

        return lista;
    }

    @Override
    protected ArrayList<Film> listarTodos() {
        ArrayList<Film> lista = new ArrayList<>();

        String sql = "SELECT f.*, l.name AS language_name, " +
                "ol.name AS original_language_name " +
                "FROM film f " +
                "INNER JOIN language l ON f.language_id = l.language_id " +
                "LEFT JOIN language ol ON f.original_language_id = ol.language_id " +
                "WHERE " + filtroActivo() +
                "ORDER BY f.film_id";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(convertirFilm(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar peliculas: " + e.getMessage());
        }

        return lista;
    }

    @Override
    protected boolean actualizar(Film film) {
        String sql = "UPDATE film SET title = ?, description = ?, " +
                "release_year = ?, language_id = ?, original_language_id = ?, " +
                "rental_duration = ?, rental_rate = ?, length = ?, " +
                "replacement_cost = ?, rating = ?, special_features = ?, " +
                "last_update = CURRENT_TIMESTAMP WHERE film_id = ?";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, film.getTitle());
            ps.setString(2, film.getDescription());

            if (film.getReleaseYear() == null) {
                ps.setNull(3, java.sql.Types.INTEGER);
            } else {
                ps.setInt(3, film.getReleaseYear());
            }

            ps.setInt(4, film.getLanguage().getId());

            if (film.getOriginalLanguage() == null) {
                ps.setNull(5, java.sql.Types.INTEGER);
            } else {
                ps.setInt(5, film.getOriginalLanguage().getId());
            }

            ps.setInt(6, film.getRentalDuration());
            ps.setBigDecimal(7, film.getRentalRate());

            if (film.getLength() == null) {
                ps.setNull(8, java.sql.Types.SMALLINT);
            } else {
                ps.setInt(8, film.getLength());
            }

            ps.setBigDecimal(9, film.getReplacementCost());
            ps.setString(10, film.getRating());
            ps.setString(11, film.getSpecialFeatures());
            ps.setInt(12, film.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar pelicula: " + e.getMessage());
            return false;
        }
    }

    @Override
    protected boolean desactivar(Integer id) {
        String sql = "INSERT IGNORE INTO orm_inactive_records " +
                "(table_name, record_id) VALUES ('film', ?)";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, String.valueOf(id));
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("Error al desactivar pelicula: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private Film convertirFilm(ResultSet rs) throws SQLException {

        int anioValor = rs.getInt("release_year");
        Integer anio = rs.wasNull() ? null : anioValor;

        Timestamp fecha = rs.getTimestamp("last_update");

        LocalDateTime lastUpdate = fecha != null
                ? fecha.toLocalDateTime()
                : null;

        Language language = new Language(
                rs.getInt("language_id"),
                rs.getString("language_name"),
                null);

        Language originalLanguage = null;

        int originalId = rs.getInt("original_language_id");

        if (!rs.wasNull()) {
            originalLanguage = new Language(
                    originalId,
                    rs.getString("original_language_name"),
                    null);
        }

        int longitud = rs.getInt("length");
        Integer length = rs.wasNull() ? null : longitud;

        return new Film(
                rs.getInt("film_id"),
                rs.getString("title"),
                rs.getString("description"),
                anio,
                language,
                originalLanguage,
                rs.getInt("rental_duration"),
                rs.getBigDecimal("rental_rate"),
                length,
                rs.getBigDecimal("replacement_cost"),
                rs.getString("rating"),
                rs.getString("special_features"),
                lastUpdate);
    }
}
