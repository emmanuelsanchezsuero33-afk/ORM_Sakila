package com.sakila.data;

import java.util.ArrayList;

/**
 * Clase abstracta que establece las operaciones
 * generales para administrar los datos de Sakila.
 *
 * @param <T> tipo de entidad.
 * @param <K> tipo de identificador.
 */
public abstract class DataContext<T, K> implements iDatapost<T, K> {

    protected ArrayList<T> registros = new ArrayList<>();

    /**
     * Registra una entidad.
     */
    @Override
    public final boolean post(T entidad) {
        if (entidad == null) {
            return false;
        }

        return guardar(entidad);
    }

    /**
     * Busca una entidad por su identificador.
     */
    @Override
    public final T get(K id) {
        if (id == null) {
            return null;
        }

        return buscarPorId(id);
    }

    /**
     * Obtiene todas las entidades.
     */
    @Override
    public final ArrayList<T> get() {
        return new ArrayList<>(listarTodos());
    }

    /**
     * Busca entidades por un campo y su valor.
     */
    @Override
    public final ArrayList<T> get(String campo, String valor) {
        if (campo == null || valor == null) {
            return new ArrayList<>();
        }

        return buscarPorCampo(campo, valor);
    }

    /**
     * Actualiza una entidad.
     */
    @Override
    public final boolean put(T entidad) {
        if (entidad == null) {
            return false;
        }

        return actualizar(entidad);
    }

    /**
     * Marca una entidad como inactiva.
     */
    @Override
    public final boolean delete(K id) {
        if (id == null) {
            return false;
        }

        return desactivar(id);
    }

    protected abstract boolean guardar(T entidad);

    protected abstract T buscarPorId(K id);

    protected abstract ArrayList<T> listarTodos();

    protected abstract ArrayList<T> buscarPorCampo(
            String campo, String valor);

    protected abstract boolean actualizar(T entidad);

    protected abstract boolean desactivar(K id);
}
