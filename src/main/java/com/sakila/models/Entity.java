package com.sakila.models;

/**
 * Clase abstracta que representa la estructura
 * general de las entidades del sistema Sakila.
 *
 * @param <K> tipo de dato del identificador.
 */
public abstract class Entity<K> {

    private K id;

    public Entity(K id) {
        this.id = id;
    }

    public K getId() {
        return id;
    }

    public void setId(K id) {
        this.id = id;
    }

}
