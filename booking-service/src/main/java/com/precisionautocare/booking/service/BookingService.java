package com.precisionautocare.booking.service;

import com.precisionautocare.booking.client.RecordServiceClient;
import com.precisionautocare.booking.dto.ServiceRecordRequest;
import com.precisionautocare.booking.entity.Booking;
import com.precisionautocare.booking.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RecordServiceClient recordServiceClient;

    public BookingService(
            BookingRepository bookingRepository,
            RecordServiceClient recordServiceClient) {

        this.bookingRepository = bookingRepository;
        this.recordServiceClient = recordServiceClient;
    }

    @Transactional
    public Booking createBooking(Booking booking) {

        // 1. Save booking
        booking.setStatus("CONFIRMED");

        Booking savedBooking = bookingRepository.save(booking);

        // 2. Create DTO for Record Service
        ServiceRecordRequest request =
                new ServiceRecordRequest(
                        savedBooking.getVehicleId(),
                        savedBooking.getId(),
                        savedBooking.getServiceDate(),
                        savedBooking.getServiceType(),
                        "Not Assigned"
                );

        // 3. Call Record Service through Feign
        recordServiceClient.createRecord(request);

        // A downstream failure raises a FeignException and rolls this save back.
        return savedBooking;
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Booking getBookingById(Long id) {

        return bookingRepository.findById(id)
                .orElse(null);
    }

    public void deleteBooking(Long id) {
        bookingRepository.deleteById(id);
    }
}
