package com.sakila.data;

import java.util.ArrayList;

/**
 * Define las operaciones CRUD generales del proyecto ORM Sakila.
 *
 * @param <T> tipo de entidad que se va a manejar.
 * @param <K> tipo de dato utilizado como identificador.
 */
public interface iDatapost<T, K> {

    // Registrar un nuevo elemento.
    boolean post(T entidad);

    // Buscar un elemento por su identificador.
    T get(K id);

    // Obtener todos los elementos.
    ArrayList<T> get();

    // Buscar elementos por un campo y su valor.
    ArrayList<T> get(String campo, String valor);

    // Actualizar un elemento.
    boolean put(T entidad);

    // Marcar un elemento como inactivo.
    boolean delete(K id);
}
