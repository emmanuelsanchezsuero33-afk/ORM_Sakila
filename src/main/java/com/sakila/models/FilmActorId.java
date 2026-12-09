package com.sakila.models;

import java.util.Objects;

/**
 * Representa la clave compuesta de la relación FilmActor.
 */
public final class FilmActorId {

    private final Integer actorId;
    private final Integer filmId;

    public FilmActorId(Integer actorId, Integer filmId) {
        this.actorId = actorId;
        this.filmId = filmId;
    }

    public Integer getActorId() {
        return actorId;
    }

    public Integer getFilmId() {
        return filmId;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof FilmActorId)) {
            return false;
        }

        FilmActorId other = (FilmActorId) obj;

        return Objects.equals(actorId, other.actorId)
                && Objects.equals(filmId, other.filmId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(actorId, filmId);
    }
}
