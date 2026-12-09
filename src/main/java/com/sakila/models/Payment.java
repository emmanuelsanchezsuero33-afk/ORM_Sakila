package com.sakila.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representa un pago realizado por un cliente.
 */
public final class Payment extends Entity<Integer> {

    private Customer customer;
    private Staff staff;
    private Rental rental;
    private BigDecimal amount;
    private LocalDateTime paymentDate;

    public Payment(Integer paymentId, Customer customer,
            Staff staff, Rental rental,
            BigDecimal amount,
            LocalDateTime paymentDate) {

        super(paymentId);
        this.customer = customer;
        this.staff = staff;
        this.rental = rental;
        this.amount = amount;
        this.paymentDate = paymentDate;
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

    public Rental getRental() {
        return rental;
    }

    public void setRental(Rental rental) {
        this.rental = rental;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    @Override
    public String toString() {
        return "Payment{" +
                "paymentId=" + getId() +
                ", customer=" + customer +
                ", amount=" + amount +
                ", paymentDate=" + paymentDate +
                '}';
    }
}
