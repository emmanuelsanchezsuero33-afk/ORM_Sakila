package com.sakila.controllers;

import com.sakila.data.DataContext;
import com.sakila.data.DatabaseConnection;
import com.sakila.models.Actor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Controlador encargado de administrar los actores.
 */
public final class ActorController
        extends DataContext<Actor, Integer> {

    public ActorController() {
        crearTablaInactivos();
    }

    private void crearTablaInactivos() {
        String sql = "CREATE TABLE IF NOT EXISTS orm_inactive_records (" +
                "table_name VARCHAR(64) NOT NULL, " +
                "record_id VARCHAR(100) NOT NULL, " +
                "PRIMARY KEY (table_name, record_id))";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "No se pudo preparar el control de registros inactivos.", e);
        }
    }

    @Override
    protected boolean guardar(Actor actor) {
        String sql = "INSERT INTO actor (first_name, last_name) VALUES (?, ?)";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, actor.getFirstName());
            ps.setString(2, actor.getLastName());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al registrar actor: " + e.getMessage());
            return false;
        }
    }

    @Override
    protected Actor buscarPorId(Integer id) {
        String sql = "SELECT a.* FROM actor a " +
                "WHERE a.actor_id = ? " +
                "AND NOT EXISTS (SELECT 1 FROM orm_inactive_records i " +
                "WHERE i.table_name = 'actor' " +
                "AND i.record_id = CAST(a.actor_id AS CHAR))";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirActor(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar actor: " + e.getMessage());
        }

        return null;
    }

    @Override
    protected ArrayList<Actor> listarTodos() {
        ArrayList<Actor> lista = new ArrayList<>();

        String sql = "SELECT a.* FROM actor a " +
                "WHERE NOT EXISTS (SELECT 1 FROM orm_inactive_records i " +
                "WHERE i.table_name = 'actor' " +
                "AND i.record_id = CAST(a.actor_id AS CHAR))";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(convertirActor(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar actores: " + e.getMessage());
        }

        registros = lista;
        return lista;
    }

    @Override
    protected ArrayList<Actor> buscarPorCampo(String campo, String valor) {
        ArrayList<Actor> lista = new ArrayList<>();

        String columna;

        if ("first_name".equalsIgnoreCase(campo)) {
            columna = "first_name";
        } else if ("last_name".equalsIgnoreCase(campo)) {
            columna = "last_name";
        } else {
            return lista;
        }

        String sql = "SELECT a.* FROM actor a WHERE a." + columna + " LIKE ? " +
                "AND NOT EXISTS (SELECT 1 FROM orm_inactive_records i " +
                "WHERE i.table_name = 'actor' " +
                "AND i.record_id = CAST(a.actor_id AS CHAR))";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, "%" + valor + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(convertirActor(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar actores: " + e.getMessage());
        }

        return lista;
    }

    @Override
    protected boolean actualizar(Actor actor) {
        String sql = "UPDATE actor SET first_name = ?, " +
                "last_name = ?, last_update = CURRENT_TIMESTAMP " +
                "WHERE actor_id = ?";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, actor.getFirstName());
            ps.setString(2, actor.getLastName());
            ps.setInt(3, actor.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar actor: " + e.getMessage());
            return false;
        }
    }

    @Override
    protected boolean desactivar(Integer id) {
        String sql = "INSERT IGNORE INTO orm_inactive_records " +
                "(table_name, record_id) VALUES ('actor', ?)";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, String.valueOf(id));

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al desactivar actor: " + e.getMessage());
            return false;
        }
    }

    private Actor convertirActor(ResultSet rs) throws SQLException {
        Timestamp fecha = rs.getTimestamp("last_update");

        LocalDateTime lastUpdate = fecha != null
                ? fecha.toLocalDateTime()
                : null;

        return new Actor(
                rs.getInt("actor_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                lastUpdate);
    }
}
