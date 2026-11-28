
package com.job_portal.job.service;

import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.job_portal.job.model.Company;
import com.job_portal.job.model.User;
import com.job_portal.job.repository.CompanyRepository;
import com.job_portal.job.repository.UserRepository;

@Service
@Transactional
public class EmployerProfileService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;

    public EmployerProfileService(
            UserRepository userRepository,
            CompanyRepository companyRepository) {

        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
    }

    // =====================================================
    // GET OWN PROFILE
    // =====================================================

    @Transactional(readOnly = true)
    public User getEmployerProfile(
            Long employerId,
            String email) {

        User authenticatedUser = getAuthenticatedUser(email);

        if (!authenticatedUser.getId().equals(employerId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot access another user's profile"
            );
        }

        return authenticatedUser;
    }

    // =====================================================
    // UPDATE OWN EMPLOYER PROFILE
    // =====================================================

    public User updateEmployerProfile(
            Long employerId,
            String email,
            User updatedUser) {

        User employer = getAuthenticatedUser(email);

        if (!employer.getId().equals(employerId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot update another user's profile"
            );
        }

        if (!"ROLE_EMPLOYER".equals(employer.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only employers can update this profile"
            );
        }

        if (updatedUser == null) {
            throw new IllegalArgumentException(
                    "Profile details are required"
            );
        }

        // ================================================
        // UPDATE USER PROFILE
        // ================================================

        if (updatedUser.getName() != null) {
            employer.setName(updatedUser.getName().trim());
        }

        employer.setCompanyDescription(
                updatedUser.getCompanyDescription()
        );

        employer.setCompanyWebsite(
                updatedUser.getCompanyWebsite()
        );

        employer.setCompanyLogo(
                updatedUser.getCompanyLogo()
        );

        employer.setCompanyAddress(
                updatedUser.getCompanyAddress()
        );

        employer.setContactNumber(
                updatedUser.getContactNumber()
        );

        // ================================================
        // SYNCHRONIZE COMPANY PROFILE
        // ================================================

        Company company = employer.getCompany();

        if (company != null) {

            company.setCompanyDescription(
                    employer.getCompanyDescription()
            );

            company.setCompanyWebsite(
                    employer.getCompanyWebsite()
            );

            company.setCompanyLogo(
                    employer.getCompanyLogo()
            );

            company.setCompanyAddress(
                    employer.getCompanyAddress()
            );

            company.setContactNumber(
                    employer.getContactNumber()
            );

            companyRepository.save(company);
        }

        // ================================================
        // SAVE EMPLOYER
        // ================================================

        return userRepository.save(employer);
    }

    // =====================================================
    // GET AUTHENTICATED USER
    // =====================================================

    private User getAuthenticatedUser(String email) {

        if (email == null || email.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication is required"
            );
        }

        User user = userRepository.findByEmail(
                email.trim().toLowerCase(Locale.ROOT)
        );

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            );
        }

        return user;
    }
}
