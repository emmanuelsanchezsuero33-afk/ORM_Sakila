package com.sakila.models;

import java.time.LocalDateTime;

/**
 * Representa una ciudad de la base de datos Sakila.
 * Cada ciudad está relacionada con un país.
 */
public final class City extends Entity<Integer> {

    private String city;
    private Country country;
    private LocalDateTime lastUpdate;

    public City(Integer cityId, String city,
            Country country, LocalDateTime lastUpdate) {

        super(cityId);
        this.city = city;
        this.country = country;
        this.lastUpdate = lastUpdate;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Country getCountry() {
        return country;
    }

    public void setCountry(Country country) {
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
        return "City{" +
                "cityId=" + getId() +
                ", city='" + city + '\'' +
                ", country=" + country +
                ", lastUpdate=" + lastUpdate +
                '}';
    }
}
