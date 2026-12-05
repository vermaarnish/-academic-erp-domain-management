
package com.academic.erp.controller;

import com.academic.erp.dto.DomainRequest;
import com.academic.erp.dto.DomainResponse;
import com.academic.erp.dto.StudentResponse;

import com.academic.erp.service.DomainService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/domains")
@RequiredArgsConstructor
public class DomainController {

    private final DomainService domainService;


    // 1. Get all domains

    @GetMapping
    public ResponseEntity<List<DomainResponse>> getAllDomains() {

        List<DomainResponse> response =
                domainService.getAllDomains();

        return ResponseEntity.ok(response);
    }


    // 2. Get domain by ID

    @GetMapping("/{id}")
    public ResponseEntity<DomainResponse> getDomainById(
            @PathVariable Long id) {

        DomainResponse response =
                domainService.getDomainById(id);

        return ResponseEntity.ok(response);
    }


    // 3. Create a new domain

    @PostMapping
    public ResponseEntity<DomainResponse> createDomain(
            @Valid @RequestBody DomainRequest request) {

        DomainResponse response =
                domainService.createDomain(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // 4. Update a domain

    @PutMapping("/{id}")
    public ResponseEntity<DomainResponse> updateDomain(
            @PathVariable Long id,
            @Valid @RequestBody DomainRequest request) {

        DomainResponse response =
                domainService.updateDomain(id, request);

        return ResponseEntity.ok(response);
    }


    // 5. Delete a domain

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDomain(
            @PathVariable Long id) {

        domainService.deleteDomain(id);

        return ResponseEntity.noContent().build();
    }


    // 6. Get students belonging to a domain

    @GetMapping("/{id}/students")
    public ResponseEntity<List<StudentResponse>> getStudentsByDomain(
            @PathVariable Long id) {

        List<StudentResponse> response =
                domainService.getStudentsByDomain(id);

        return ResponseEntity.ok(response);
    }
}

