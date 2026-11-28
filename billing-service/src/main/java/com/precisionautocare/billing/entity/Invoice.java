package com.precisionautocare.billing.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "invoices")
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "bookingId is required")
    @Column(nullable = false)
    private Long bookingId;

    @NotNull(message = "vehicleId is required")
    @Column(nullable = false)
    private Long vehicleId;

    @NotNull(message = "amount is required")
    @Positive(message = "amount must be greater than zero")
    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate invoiceDate = LocalDate.now();

    @Column(nullable = false)
    private String status = "UNPAID";

    public Invoice() {
    }

    public Invoice(
            Long bookingId,
            Long vehicleId,
            BigDecimal amount,
            LocalDate invoiceDate,
            String status) {

        this.bookingId = bookingId;
        this.vehicleId = vehicleId;
        this.amount = amount;
        this.invoiceDate = invoiceDate;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getInvoiceDate() {
        return invoiceDate;
    }

    public void setInvoiceDate(LocalDate invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}