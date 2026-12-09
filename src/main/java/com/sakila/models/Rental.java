package com.sakila.models;

import java.time.LocalDateTime;

/**
 * Representa un alquiler de películas en Sakila.
 */
public final class Rental extends Entity<Integer> {

    private LocalDateTime rentalDate;
    private Inventory inventory;
    private Customer customer;
    private Staff staff;
    private LocalDateTime returnDate;
    private LocalDateTime lastUpdate;

    public Rental(Integer rentalId, LocalDateTime rentalDate,
            Inventory inventory, Customer customer,
            Staff staff, LocalDateTime returnDate,
            LocalDateTime lastUpdate) {

        super(rentalId);
        this.rentalDate = rentalDate;
        this.inventory = inventory;
        this.customer = customer;
        this.staff = staff;
        this.returnDate = returnDate;
        this.lastUpdate = lastUpdate;
    }

    public LocalDateTime getRentalDate() {
        return rentalDate;
    }

    public void setRentalDate(LocalDateTime rentalDate) {
        this.rentalDate = rentalDate;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Staff getStaff() {
        return staff;
    }

    public void setStaff(Staff staff) {
        this.staff = staff;
    }

    public LocalDateTime getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDateTime returnDate) {
        this.returnDate = returnDate;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public String toString() {
        return "Rental{" +
                "rentalId=" + getId() +
                ", rentalDate=" + rentalDate +
                ", customer=" + customer +
                ", returnDate=" + returnDate +
                '}';
    }
}
