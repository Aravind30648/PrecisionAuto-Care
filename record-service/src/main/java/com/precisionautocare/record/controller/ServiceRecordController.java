package com.precisionautocare.record.controller;

import com.precisionautocare.record.entity.ServiceRecord;
import com.precisionautocare.record.service.ServiceRecordService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/records")
public class ServiceRecordController {

    private final ServiceRecordService serviceRecordService;

    public ServiceRecordController(
            ServiceRecordService serviceRecordService) {

        this.serviceRecordService = serviceRecordService;
    }

    @PostMapping
    public ResponseEntity<ServiceRecord> createRecord(
            @jakarta.validation.Valid @RequestBody ServiceRecord record) {

        return ResponseEntity.ok(
                serviceRecordService.createRecord(record)
        );
    }

    @GetMapping
    public ResponseEntity<List<ServiceRecord>> getAllRecords() {

        return ResponseEntity.ok(
                serviceRecordService.getAllRecords()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceRecord> getRecordById(
            @PathVariable Long id) {

        ServiceRecord record =
                serviceRecordService.getRecordById(id);

        if (record == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(record);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecord(
            @PathVariable Long id) {

        serviceRecordService.deleteRecord(id);

        return ResponseEntity.noContent().build();
    }
}