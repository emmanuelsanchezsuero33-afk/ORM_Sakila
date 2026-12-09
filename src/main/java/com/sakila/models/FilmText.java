package com.sakila.models;

/**
 * Representa el texto descriptivo de una película.
 */
public final class FilmText extends Entity<Integer> {

    private String title;
    private String description;
    private Film film;

    public FilmText(Integer filmId, String title,
            String description, Film film) {

        super(filmId);
        this.title = title;
        this.description = description;
        this.film = film;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Film getFilm() {
        return film;
    }

    public void setFilm(Film film) {
        this.film = film;
    }

    @Override
    public String toString() {
        return "FilmText{" +
                "filmId=" + getId() +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}
