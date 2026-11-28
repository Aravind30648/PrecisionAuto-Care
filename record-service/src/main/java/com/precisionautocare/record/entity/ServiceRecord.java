package com.precisionautocare.record.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Entity
@Table(name = "service_records")
public class ServiceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "vehicleId is required")
    @Column(nullable = false)
    private Long vehicleId;

    @NotNull(message = "bookingId is required")
    @Column(nullable = false)
    private Long bookingId;

    @NotNull(message = "serviceDate is required")
    @Column(nullable = false)
    private LocalDate serviceDate;

    @NotBlank(message = "serviceDetails is required")
    @Column(nullable = false)
    private String serviceDetails;

    @NotBlank(message = "technicianName is required")
    @Column(nullable = false)
    private String technicianName;

    public ServiceRecord() {
    }

    public ServiceRecord(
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

    public Long getId() {
        return id;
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