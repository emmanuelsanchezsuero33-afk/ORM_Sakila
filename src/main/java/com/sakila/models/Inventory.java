package com.sakila.models;

import java.time.LocalDateTime;

/**
 * Representa una unidad de inventario de una película.
 */
public final class Inventory extends Entity<Integer> {

    private Film film;
    private Store store;
    private LocalDateTime lastUpdate;

    public Inventory(Integer inventoryId, Film film,
            Store store, LocalDateTime lastUpdate) {

        super(inventoryId);
        this.film = film;
        this.store = store;
        this.lastUpdate = lastUpdate;
    }

    public Film getFilm() {
        return film;
    }

    public void setFilm(Film film) {
        this.film = film;
    }

    public Store getStore() {
        return store;
    }

    public void setStore(Store store) {
        this.store = store;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public String toString() {
        return "Inventory{" +
                "inventoryId=" + getId() +
                ", film=" + film +
                ", store=" + store +
                '}';
    }
}
