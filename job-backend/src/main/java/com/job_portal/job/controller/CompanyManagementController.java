
package com.job_portal.job.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.job_portal.job.dto.CompanyManagementResponse;
import com.job_portal.job.dto.CreateCompanyRequest;
import com.job_portal.job.service.CompanyManagementService;

@RestController
@RequestMapping("/companies")
@CrossOrigin(origins = "*")
public class CompanyManagementController {

    private final CompanyManagementService companyManagementService;

    public CompanyManagementController(
            CompanyManagementService companyManagementService) {

        this.companyManagementService = companyManagementService;
    }

    // =====================================================
    // CREATE COMPANY
    // POST /companies
    // =====================================================

    @PostMapping
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<CompanyManagementResponse> createCompany(
            @Valid @RequestBody CreateCompanyRequest request,
            Authentication authentication) {

        CompanyManagementResponse response =
                companyManagementService.createCompany(
                        authentication.getName(),
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // =====================================================
    // GET MY COMPANY
    // GET /companies/my
    // =====================================================

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('EMPLOYER', 'RECRUITER')")
    public ResponseEntity<CompanyManagementResponse> getMyCompany(
            Authentication authentication) {

        CompanyManagementResponse response =
                companyManagementService.getMyCompany(
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }

    // =====================================================
    // UPDATE MY COMPANY
    // PUT /companies/my
    // =====================================================

    @PutMapping("/my")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<CompanyManagementResponse> updateMyCompany(
            @Valid @RequestBody CreateCompanyRequest request,
            Authentication authentication) {

        CompanyManagementResponse response =
                companyManagementService.updateMyCompany(
                        authentication.getName(),
                        request
                );

        return ResponseEntity.ok(response);
    }

    // =====================================================
    // REGENERATE INVITATION CODE
    // POST /companies/my/invitation-code/regenerate
    // =====================================================

    @PostMapping("/my/invitation-code/regenerate")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<CompanyManagementResponse>
            regenerateInvitationCode(
                    Authentication authentication) {

        CompanyManagementResponse response =
                companyManagementService.regenerateInvitationCode(
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }
}
