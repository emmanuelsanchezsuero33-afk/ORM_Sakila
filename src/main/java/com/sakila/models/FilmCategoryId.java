package com.sakila.models;

import java.util.Objects;

/**
 * Representa la clave compuesta de FilmCategory.
 */
public final class FilmCategoryId {

    private final Integer filmId;
    private final Integer categoryId;

    public FilmCategoryId(Integer filmId, Integer categoryId) {
        this.filmId = filmId;
        this.categoryId = categoryId;
    }

    public Integer getFilmId() {
        return filmId;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof FilmCategoryId)) {
            return false;
        }

        FilmCategoryId other = (FilmCategoryId) obj;

        return Objects.equals(filmId, other.filmId)
                && Objects.equals(categoryId, other.categoryId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(filmId, categoryId);
    }
}
