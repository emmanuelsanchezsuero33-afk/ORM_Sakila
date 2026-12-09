package com.sakila.models;

import java.time.LocalDateTime;

/**
 * Representa una tienda de la base de datos Sakila.
 */
public final class Store extends Entity<Integer> {

    private Staff managerStaff;
    private Address address;
    private LocalDateTime lastUpdate;

    public Store(Integer storeId, Staff managerStaff,
            Address address, LocalDateTime lastUpdate) {

        super(storeId);
        this.managerStaff = managerStaff;
        this.address = address;
        this.lastUpdate = lastUpdate;
    }

    public Staff getManagerStaff() {
        return managerStaff;
    }

    public void setManagerStaff(Staff managerStaff) {
        this.managerStaff = managerStaff;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public String toString() {
        return "Store{" +
                "storeId=" + getId() +
                ", managerStaff=" + managerStaff +
                ", address=" + address +
                '}';
    }
}
