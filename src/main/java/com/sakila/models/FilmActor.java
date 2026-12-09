package com.sakila.models;

import java.time.LocalDateTime;

/**
 * Representa la relación entre una película y un actor.
 */
public final class FilmActor {

    private final FilmActorId id;
    private Actor actor;
    private Film film;
    private LocalDateTime lastUpdate;

    public FilmActor(FilmActorId id, Actor actor,
            Film film, LocalDateTime lastUpdate) {

        this.id = id;
        this.actor = actor;
        this.film = film;
        this.lastUpdate = lastUpdate;
    }

    public FilmActorId getId() {
        return id;
    }

    public Actor getActor() {
        return actor;
    }

    public void setActor(Actor actor) {
        this.actor = actor;
    }

    public Film getFilm() {
        return film;
    }

    public void setFilm(Film film) {
        this.film = film;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public String toString() {
        return "FilmActor{" +
                "actor=" + actor +
                ", film=" + film +
                ", lastUpdate=" + lastUpdate +
                '}';
    }
}
