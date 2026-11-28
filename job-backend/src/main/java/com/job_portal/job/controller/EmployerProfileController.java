
package com.job_portal.job.controller;

import com.job_portal.job.model.User;
import com.job_portal.job.service.EmployerProfileService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/employer")
@CrossOrigin(origins = "*")
public class EmployerProfileController {

    private final EmployerProfileService employerProfileService;

    public EmployerProfileController(
            EmployerProfileService employerProfileService) {
        this.employerProfileService = employerProfileService;
    }

    // ==========================================
    // Get Own Profile
    // GET /employer/{id}
    // ==========================================
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYER', 'RECRUITER')")
    public ResponseEntity<?> getEmployerProfile(
            @PathVariable Long id,
            Authentication authentication) {

        User employer = employerProfileService.getEmployerProfile(
                id,
                authentication.getName()
        );

        return ResponseEntity.ok(employer);
    }

    // ==========================================
    // Update Own Employer Profile
    // PUT /employer/{id}
    // ==========================================
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<?> updateEmployerProfile(
            @PathVariable Long id,
            @RequestBody User user,
            Authentication authentication) {

        User updatedEmployer =
                employerProfileService.updateEmployerProfile(
                        id,
                        authentication.getName(),
                        user
                );

        return ResponseEntity.ok(updatedEmployer);
    }
}
