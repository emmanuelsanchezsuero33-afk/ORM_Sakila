package com.sakila.models;

import java.time.LocalDateTime;

/**
 * Representa una categoría de películas de Sakila.
 */
public final class Category extends Entity<Integer> {

    private String name;
    private LocalDateTime lastUpdate;

    public Category(Integer categoryId, String name,
            LocalDateTime lastUpdate) {

        super(categoryId);
        this.name = name;
        this.lastUpdate = lastUpdate;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public String toString() {
        return "Category{" +
                "categoryId=" + getId() +
                ", name='" + name + '\'' +
                ", lastUpdate=" + lastUpdate +
                '}';
    }
}
