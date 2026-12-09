package com.sakila.controllers;

import com.sakila.data.DataContext;
import com.sakila.data.DatabaseConnection;
import com.sakila.models.Language;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Controlador encargado de administrar los idiomas.
 */
public final class LanguageController
        extends DataContext<Language, Integer> {

    @Override
    protected boolean guardar(Language language) {
        String sql = "INSERT INTO language (name) VALUES (?)";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, language.getName());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al registrar idioma: " + e.getMessage());
            return false;
        }
    }

    @Override
    protected Language buscarPorId(Integer id) {
        String sql = "SELECT * FROM language l " +
                "WHERE l.language_id = ? " +
                "AND NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'language' " +
                "AND ir.record_id = CAST(l.language_id AS CHAR))";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirLanguage(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar idioma: " + e.getMessage());
        }

        return null;
    }

    @Override
    protected ArrayList<Language> listarTodos() {
        ArrayList<Language> lista = new ArrayList<>();

        String sql = "SELECT l.* FROM language l " +
                "WHERE NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'language' " +
                "AND ir.record_id = CAST(l.language_id AS CHAR)) " +
                "ORDER BY l.language_id";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(convertirLanguage(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar idiomas: " + e.getMessage());
        }

        registros = lista;
        return lista;
    }

    @Override
    protected ArrayList<Language> buscarPorCampo(String campo, String valor) {
        ArrayList<Language> lista = new ArrayList<>();

        if (!"name".equalsIgnoreCase(campo)) {
            return lista;
        }

        String sql = "SELECT l.* FROM language l " +
                "WHERE l.name LIKE ? " +
                "AND NOT EXISTS (" +
                "SELECT 1 FROM orm_inactive_records ir " +
                "WHERE ir.table_name = 'language' " +
                "AND ir.record_id = CAST(l.language_id AS CHAR))";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, "%" + valor + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(convertirLanguage(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar idiomas: " + e.getMessage());
        }

        return lista;
    }

    @Override
    protected boolean actualizar(Language language) {
        String sql = "UPDATE language SET name = ?, " +
                "last_update = CURRENT_TIMESTAMP WHERE language_id = ?";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, language.getName());
            ps.setInt(2, language.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar idioma: " + e.getMessage());
            return false;
        }
    }

    @Override
    protected boolean desactivar(Integer id) {
        String sql = "INSERT IGNORE INTO orm_inactive_records " +
                "(table_name, record_id) VALUES ('language', ?)";

        try (Connection conexion = DatabaseConnection.getConnection();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, String.valueOf(id));
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("Error al desactivar idioma: " + e.getMessage());
            return false;
        }
    }

    private Language convertirLanguage(ResultSet rs) throws SQLException {
        Timestamp fecha = rs.getTimestamp("last_update");

        LocalDateTime lastUpdate = fecha != null
                ? fecha.toLocalDateTime()
                : null;

        return new Language(
                rs.getInt("language_id"),
                rs.getString("name"),
                lastUpdate);
    }
}