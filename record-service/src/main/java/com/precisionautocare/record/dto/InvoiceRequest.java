package com.precisionautocare.record.dto;

import java.math.BigDecimal;

public class InvoiceRequest {

    private Long bookingId;
    private Long vehicleId;
    private BigDecimal amount;

    public InvoiceRequest() {
    }

    public InvoiceRequest(
            Long bookingId,
            Long vehicleId,
            BigDecimal amount) {

        this.bookingId = bookingId;
        this.vehicleId = vehicleId;
        this.amount = amount;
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
}