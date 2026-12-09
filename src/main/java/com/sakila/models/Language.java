package com.sakila.models;

import java.time.LocalDateTime;

/**
 * Representa un idioma de la base de datos Sakila.
 */
public final class Language extends Entity<Integer> {

    private String name;
    private LocalDateTime lastUpdate;

    public Language(Integer languageId, String name,
            LocalDateTime lastUpdate) {

        super(languageId);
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
        return "Language{" +
                "languageId=" + getId() +
                ", name='" + name + '\'' +
                ", lastUpdate=" + lastUpdate +
                '}';
    }
}
