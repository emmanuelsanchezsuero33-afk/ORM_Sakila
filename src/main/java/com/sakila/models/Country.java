package com.sakila.models;

import java.time.LocalDateTime;

/**
 * Representa un país de la base de datos Sakila.
 */
public final class Country extends Entity<Integer> {

    private String country;
    private LocalDateTime lastUpdate;

    public Country(Integer countryId, String country,
            LocalDateTime lastUpdate) {

        super(countryId);
        this.country = country;
        this.lastUpdate = lastUpdate;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public String toString() {
        return "Country{" +
                "countryId=" + getId() +
                ", country='" + country + '\'' +
                ", lastUpdate=" + lastUpdate +
                '}';
    }
}
