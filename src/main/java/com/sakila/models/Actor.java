package com.sakila.models;

import java.time.LocalDateTime;

/**
 * Representa un actor de la base de datos Sakila.
 */
public final class Actor extends Entity<Integer> {

    private String firstName;
    private String lastName;
    private LocalDateTime lastUpdate;

    public Actor(Integer actorId, String firstName,
            String lastName, LocalDateTime lastUpdate) {

        super(actorId);
        this.firstName = firstName;
        this.lastName = lastName;
        this.lastUpdate = lastUpdate;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public String toString() {
        return "Actor{" +
                "actorId=" + getId() +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", lastUpdate=" + lastUpdate +
                '}';
    }
}
