package com.sakila.controllers;

import com.sakila.data.DataContext;
import com.sakila.data.DatabaseConnection;
import com.sakila.models.Actor;
import com.sakila.models.Film;
import com.sakila.models.FilmActor;
import com.sakila.models.FilmActorId;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Controlador para administrar las relaciones entre películas y actores.
 */
public class FilmActorController
        extends DataContext<FilmActor, FilmActorId> {

    public FilmActorController() {
        crearTablaInactivos();
    }

    private void crearTablaInactivos() {
        String sql = "CREATE TABLE IF NOT EXISTS orm_inactive_film_actor (" +
                "actor_id INT NOT NULL, " +
                "film_id INT NOT NULL, " +
                "PRIMARY KEY (actor_id, film_id))";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al crear tabla de relaciones inactivas", e);
        }
    }

    @Override
    protected boolean guardar(FilmActor relacion) {
        String sql = "INSERT INTO film_actor (actor_id, film_id) " +
                "VALUES (?, ?)";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, relacion.getId().getActorId());
            ps.setInt(2, relacion.getId().getFilmId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar la relación", e);
        }
    }

    @Override
    protected FilmActor buscarPorId(FilmActorId id) {
        String sql = consultaBase() +
                " AND fa.actor_id = ? AND fa.film_id = ?";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id.getActorId());
            ps.setInt(2, id.getFilmId());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirFilmActor(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar la relación", e);
        }

        return null;
    }

    @Override
    protected ArrayList<FilmActor> listarTodos() {
        ArrayList<FilmActor> relaciones = new ArrayList<>();

        String sql = consultaBase() +
                " ORDER BY fa.actor_id, fa.film_id";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                relaciones.add(convertirFilmActor(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar las relaciones", e);
        }

        return relaciones;
    }

    @Override
    protected ArrayList<FilmActor> buscarPorCampo(
            String campo, String valor) {

        if (!campo.equals("actor_id") && !campo.equals("film_id")) {
            throw new IllegalArgumentException(
                    "Campo de búsqueda no permitido");
        }

        ArrayList<FilmActor> relaciones = new ArrayList<>();

        String sql = consultaBase() + "AND fa." + campo + " = ?";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, valor);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    relaciones.add(convertirFilmActor(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar las relaciones", e);
        }

        return relaciones;
    }

    @Override
    protected boolean actualizar(FilmActor relacion) {
        String sql = "UPDATE film_actor SET last_update = ? " +
                "WHERE actor_id = ? AND film_id = ?";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setTimestamp(1,
                    Timestamp.valueOf(relacion.getLastUpdate()));

            ps.setInt(2, relacion.getId().getActorId());
            ps.setInt(3, relacion.getId().getFilmId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar la relación", e);
        }
    }

    @Override
    protected boolean desactivar(FilmActorId id) {
        String sql = "INSERT IGNORE INTO orm_inactive_film_actor " +
                "(actor_id, film_id) VALUES (?, ?)";

        try (Connection cn = DatabaseConnection.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id.getActorId());
            ps.setInt(2, id.getFilmId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al desactivar la relación", e);
        }
    }

    private String consultaBase() {
        return "SELECT fa.actor_id, fa.film_id, fa.last_update " +
                "FROM film_actor fa " +
                "WHERE NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_film_actor ia " +
                "WHERE ia.actor_id = fa.actor_id " +
                "AND ia.film_id = fa.film_id)";
    }

    private FilmActor convertirFilmActor(ResultSet rs)
            throws SQLException {

        Timestamp fecha = rs.getTimestamp("last_update");

        LocalDateTime lastUpdate = fecha != null
                ? fecha.toLocalDateTime()
                : null;

        Actor actor = new Actor(
                rs.getInt("actor_id"),
                null,
                null,
                null);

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

        FilmActorId id = new FilmActorId(
                rs.getInt("actor_id"),
                rs.getInt("film_id"));

        return new FilmActor(id, actor, film, lastUpdate);
    }
}