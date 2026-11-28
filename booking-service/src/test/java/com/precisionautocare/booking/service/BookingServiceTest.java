package com.precisionautocare.booking.service;

import com.precisionautocare.booking.client.RecordServiceClient;
import com.precisionautocare.booking.dto.ServiceRecordRequest;
import com.precisionautocare.booking.entity.Booking;
import com.precisionautocare.booking.repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private RecordServiceClient recordServiceClient;

    private BookingService bookingService;

    @BeforeEach
    void setUp() {
        bookingService = new BookingService(bookingRepository, recordServiceClient);
    }

    @Test
    void testCreateBookingSuccess() {
        Booking booking = new Booking(1L, 2L, LocalDate.now(), "Oil Change", "PENDING");
        Booking savedBooking = new Booking(1L, 2L, LocalDate.now(), "Oil Change", "CONFIRMED");

        when(bookingRepository.save(any(Booking.class))).thenReturn(savedBooking);

        Booking result = bookingService.createBooking(booking);

        assertNotNull(result);
        assertEquals("CONFIRMED", result.getStatus());
        verify(bookingRepository, times(1)).save(booking);

        ArgumentCaptor<ServiceRecordRequest> captor = ArgumentCaptor.forClass(ServiceRecordRequest.class);
        verify(recordServiceClient, times(1)).createRecord(captor.capture());
        assertEquals(2L, captor.getValue().getVehicleId());
    }

    @Test
    void testGetAllBookings() {
        when(bookingRepository.findAll()).thenReturn(List.of(
                new Booking(1L, 2L, LocalDate.now(), "Oil Change", "CONFIRMED")
        ));

        List<Booking> list = bookingService.getAllBookings();
        assertEquals(1, list.size());
        verify(bookingRepository, times(1)).findAll();
    }

    @Test
    void testGetBookingById() {
        Booking booking = new Booking(1L, 2L, LocalDate.now(), "Oil Change", "CONFIRMED");
        when(bookingRepository.findById(10L)).thenReturn(Optional.of(booking));
        when(bookingRepository.findById(99L)).thenReturn(Optional.empty());

        assertNotNull(bookingService.getBookingById(10L));
        assertNull(bookingService.getBookingById(99L));
    }

    @Test
    void testDeleteBooking() {
        bookingService.deleteBooking(5L);
        verify(bookingRepository, times(1)).deleteById(5L);
    }
}
