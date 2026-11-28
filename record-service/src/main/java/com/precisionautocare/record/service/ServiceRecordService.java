package com.precisionautocare.record.service;

import com.precisionautocare.record.client.BillingServiceClient;
import com.precisionautocare.record.dto.InvoiceRequest;
import com.precisionautocare.record.entity.ServiceRecord;
import com.precisionautocare.record.repository.ServiceRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ServiceRecordService {

    private final ServiceRecordRepository serviceRecordRepository;
    private final BillingServiceClient billingServiceClient;

    public ServiceRecordService(
            ServiceRecordRepository serviceRecordRepository,
            BillingServiceClient billingServiceClient) {

        this.serviceRecordRepository = serviceRecordRepository;
        this.billingServiceClient = billingServiceClient;
    }

    @Transactional
    public ServiceRecord createRecord(ServiceRecord record) {

        // 1. Save service record
        ServiceRecord savedRecord =
                serviceRecordRepository.save(record);

        // 2. Create invoice request
        InvoiceRequest invoiceRequest =
                new InvoiceRequest(
                        savedRecord.getBookingId(),
                        savedRecord.getVehicleId(),
                        BigDecimal.valueOf(1500)
                );

        // 3. Call Billing Service through Feign
        billingServiceClient.createInvoice(invoiceRequest);

        // A downstream failure raises a FeignException and rolls this save back.
        return savedRecord;
    }

    public List<ServiceRecord> getAllRecords() {
        return serviceRecordRepository.findAll();
    }

    public ServiceRecord getRecordById(Long id) {

        return serviceRecordRepository.findById(id)
                .orElse(null);
    }

    public void deleteRecord(Long id) {
        serviceRecordRepository.deleteById(id);
    }
}
