package com.precisionautocare.booking.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "userId is required")
    @Column(nullable = false)
    private Long userId;

    @NotNull(message = "vehicleId is required")
    @Column(nullable = false)
    private Long vehicleId;

    @NotNull(message = "serviceDate is required")
    @Column(nullable = false)
    private LocalDate serviceDate;

    @NotBlank(message = "serviceType is required")
    @Column(nullable = false)
    private String serviceType;

    @Column(nullable = false)
    private String status = "CONFIRMED";

    public Booking() {
    }

    public Booking(
            Long userId,
            Long vehicleId,
            LocalDate serviceDate,
            String serviceType,
            String status) {

        this.userId = userId;
        this.vehicleId = vehicleId;
        this.serviceDate = serviceDate;
        this.serviceType = serviceType;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public LocalDate getServiceDate() {
        return serviceDate;
    }

    public void setServiceDate(LocalDate serviceDate) {
        this.serviceDate = serviceDate;
    }

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}