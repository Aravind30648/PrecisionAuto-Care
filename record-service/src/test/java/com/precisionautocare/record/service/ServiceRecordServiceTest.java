package com.precisionautocare.record.service;

import com.precisionautocare.record.client.BillingServiceClient;
import com.precisionautocare.record.dto.InvoiceRequest;
import com.precisionautocare.record.entity.ServiceRecord;
import com.precisionautocare.record.repository.ServiceRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServiceRecordServiceTest {

    @Mock
    private ServiceRecordRepository serviceRecordRepository;

    @Mock
    private BillingServiceClient billingServiceClient;

    private ServiceRecordService serviceRecordService;

    @BeforeEach
    void setUp() {
        serviceRecordService = new ServiceRecordService(serviceRecordRepository, billingServiceClient);
    }

    @Test
    void testCreateRecordSuccess() {
        ServiceRecord record = new ServiceRecord(10L, 20L, LocalDate.now(), "Brake Pad Replacement", "John Technician");
        ServiceRecord saved = new ServiceRecord(10L, 20L, LocalDate.now(), "Brake Pad Replacement", "John Technician");

        when(serviceRecordRepository.save(any(ServiceRecord.class))).thenReturn(saved);

        ServiceRecord result = serviceRecordService.createRecord(record);

        assertNotNull(result);
        verify(serviceRecordRepository, times(1)).save(record);

        ArgumentCaptor<InvoiceRequest> captor = ArgumentCaptor.forClass(InvoiceRequest.class);
        verify(billingServiceClient, times(1)).createInvoice(captor.capture());
        assertEquals(20L, captor.getValue().getBookingId());
        assertEquals(10L, captor.getValue().getVehicleId());
        assertEquals(BigDecimal.valueOf(1500), captor.getValue().getAmount());
    }

    @Test
    void testGetAllRecords() {
        when(serviceRecordRepository.findAll()).thenReturn(List.of(
                new ServiceRecord(10L, 20L, LocalDate.now(), "Oil Change", "Mike")
        ));

        List<ServiceRecord> list = serviceRecordService.getAllRecords();
        assertEquals(1, list.size());
        verify(serviceRecordRepository, times(1)).findAll();
    }

    @Test
    void testGetRecordById() {
        ServiceRecord record = new ServiceRecord(10L, 20L, LocalDate.now(), "Oil Change", "Mike");
        when(serviceRecordRepository.findById(1L)).thenReturn(Optional.of(record));
        when(serviceRecordRepository.findById(999L)).thenReturn(Optional.empty());

        assertNotNull(serviceRecordService.getRecordById(1L));
        assertNull(serviceRecordService.getRecordById(999L));
    }

    @Test
    void testDeleteRecord() {
        serviceRecordService.deleteRecord(7L);
        verify(serviceRecordRepository, times(1)).deleteById(7L);
    }
}
