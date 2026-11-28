package com.precisionautocare.booking.dto;

import java.time.LocalDate;

public class ServiceRecordRequest {

    private Long vehicleId;
    private Long bookingId;
    private LocalDate serviceDate;
    private String serviceDetails;
    private String technicianName;

    public ServiceRecordRequest() {
    }

    public ServiceRecordRequest(
            Long vehicleId,
            Long bookingId,
            LocalDate serviceDate,
            String serviceDetails,
            String technicianName) {

        this.vehicleId = vehicleId;
        this.bookingId = bookingId;
        this.serviceDate = serviceDate;
        this.serviceDetails = serviceDetails;
        this.technicianName = technicianName;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public LocalDate getServiceDate() {
        return serviceDate;
    }

    public void setServiceDate(LocalDate serviceDate) {
        this.serviceDate = serviceDate;
    }

    public String getServiceDetails() {
        return serviceDetails;
    }

    public void setServiceDetails(String serviceDetails) {
        this.serviceDetails = serviceDetails;
    }

    public String getTechnicianName() {
        return technicianName;
    }

    public void setTechnicianName(String technicianName) {
        this.technicianName = technicianName;
    }
}