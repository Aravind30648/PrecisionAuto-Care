package com.precisionautocare.billing.service;

import com.precisionautocare.billing.entity.Invoice;
import com.precisionautocare.billing.repository.InvoiceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
class InvoiceServiceTest {

    @Mock
    private InvoiceRepository invoiceRepository;

    private InvoiceService invoiceService;

    @BeforeEach
    void setUp() {
        invoiceService = new InvoiceService(invoiceRepository);
    }

    @Test
    void testCreateInvoiceSetsDateAndStatus() {
        Invoice invoice = new Invoice(1L, 2L, BigDecimal.valueOf(1500), null, null);

        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Invoice result = invoiceService.createInvoice(invoice);

        assertNotNull(result);
        assertEquals("UNPAID", result.getStatus());
        assertEquals(LocalDate.now(), result.getInvoiceDate());
        verify(invoiceRepository, times(1)).save(invoice);
    }

    @Test
    void testGetAllInvoices() {
        when(invoiceRepository.findAll()).thenReturn(List.of(
                new Invoice(1L, 2L, BigDecimal.valueOf(500), LocalDate.now(), "UNPAID")
        ));

        List<Invoice> list = invoiceService.getAllInvoices();
        assertEquals(1, list.size());
        verify(invoiceRepository, times(1)).findAll();
    }

    @Test
    void testGetInvoiceById() {
        Invoice invoice = new Invoice(1L, 2L, BigDecimal.valueOf(500), LocalDate.now(), "PAID");
        when(invoiceRepository.findById(10L)).thenReturn(Optional.of(invoice));
        when(invoiceRepository.findById(99L)).thenReturn(Optional.empty());

        assertNotNull(invoiceService.getInvoiceById(10L));
        assertNull(invoiceService.getInvoiceById(99L));
    }

    @Test
    void testDeleteInvoice() {
        invoiceService.deleteInvoice(3L);
        verify(invoiceRepository, times(1)).deleteById(3L);
    }
}
