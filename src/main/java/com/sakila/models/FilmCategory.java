package com.sakila.models;

import java.time.LocalDateTime;

/**
 * Representa la relación entre una película y una categoría.
 */
public final class FilmCategory {

    private final FilmCategoryId id;
    private Film film;
    private Category category;
    private LocalDateTime lastUpdate;

    public FilmCategory(FilmCategoryId id, Film film,
            Category category, LocalDateTime lastUpdate) {

        this.id = id;
        this.film = film;
        this.category = category;
        this.lastUpdate = lastUpdate;
    }

    public FilmCategoryId getId() {
        return id;
    }

    public Film getFilm() {
        return film;
    }

    public void setFilm(Film film) {
        this.film = film;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public String toString() {
        return "FilmCategory{" +
                "film=" + film +
                ", category=" + category +
                ", lastUpdate=" + lastUpdate +
                '}';
    }
}
