
package com.job_portal.job.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.job_portal.job.dto.CompanyManagementResponse;
import com.job_portal.job.dto.CreateCompanyRequest;
import com.job_portal.job.model.Company;
import com.job_portal.job.model.Job;
import com.job_portal.job.model.User;
import com.job_portal.job.repository.CompanyRepository;
import com.job_portal.job.repository.JobRepository;
import com.job_portal.job.repository.UserRepository;

@Service
@Transactional
public class CompanyManagementService {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final JobRepository jobRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    public CompanyManagementService(
            CompanyRepository companyRepository,
            UserRepository userRepository,
            JobRepository jobRepository) {

        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
    }

    // =====================================================
    // CREATE COMPANY
    // =====================================================

    public CompanyManagementResponse createCompany(
            String email,
            CreateCompanyRequest request) {

        User employer = getUserByEmail(email);
        validateEmployer(employer);

        if (employer.getCompany() != null ||
                companyRepository.existsByOwnerId(employer.getId())) {

            throw new IllegalArgumentException(
                    "You already belong to a company or own one"
            );
        }

        Company company = new Company();

        company.setCompanyName(request.getCompanyName().trim());
        company.setCompanyDescription(request.getCompanyDescription());
        company.setCompanyWebsite(request.getCompanyWebsite());
        company.setCompanyLogo(request.getCompanyLogo());
        company.setCompanyAddress(request.getCompanyAddress());
        company.setContactNumber(request.getContactNumber());
        company.setOwner(employer);

        String invitationCode = generateUniqueInvitationCode();

        company.setInvitationCodeHash(
                hashInvitationCode(invitationCode)
        );

        company = companyRepository.save(company);

        // Attach employer to company.
        employer.setCompany(company);

        // Synchronize legacy employer profile fields.
        synchronizeEmployerProfile(employer, company);

        userRepository.save(employer);

        // Migrate existing jobs created by this employer.
        List<Job> existingJobs =
                jobRepository.findByEmployerId(employer.getId());

        for (Job job : existingJobs) {

            if (job.getCompanyEntity() == null) {
                job.setCompanyEntity(company);
                job.setCompany(company.getCompanyName());
            }
        }

        jobRepository.saveAll(existingJobs);

        // Return invitation code only during creation.
        return buildResponse(company, invitationCode);
    }

    // =====================================================
    // GET MY COMPANY
    // =====================================================

    @Transactional(readOnly = true)
    public CompanyManagementResponse getMyCompany(String email) {

        User user = getUserByEmail(email);

        Company company = user.getCompany();

        if (company == null) {

            company = companyRepository
                    .findByOwnerId(user.getId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "You are not associated with a company"
                            )
                    );
        }

        // Never expose the invitation code here.
        return buildResponse(company, null);
    }

    // =====================================================
    // UPDATE MY COMPANY
    // =====================================================

    public CompanyManagementResponse updateMyCompany(
            String email,
            CreateCompanyRequest request) {

        User employer = getUserByEmail(email);
        validateEmployer(employer);

        if (request == null) {
            throw new IllegalArgumentException(
                    "Company details are required"
            );
        }

        Company company = companyRepository
                .findByOwnerId(employer.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "You have not created a company"
                        )
                );

        // Update shared company details.
        company.setCompanyName(request.getCompanyName().trim());

        company.setCompanyDescription(
                request.getCompanyDescription()
        );

        company.setCompanyWebsite(
                request.getCompanyWebsite()
        );

        company.setCompanyLogo(
                request.getCompanyLogo()
        );

        company.setCompanyAddress(
                request.getCompanyAddress()
        );

        company.setContactNumber(
                request.getContactNumber()
        );

        companyRepository.save(company);

        // Keep employer's legacy profile fields synchronized.
        synchronizeEmployerProfile(employer, company);

        userRepository.save(employer);

        // Keep existing company jobs synchronized.
        List<Job> companyJobs =
                jobRepository.findByCompanyEntityId(company.getId());

        for (Job job : companyJobs) {
            job.setCompany(company.getCompanyName());
        }

        jobRepository.saveAll(companyJobs);

        // Do not expose invitation code during ordinary updates.
        return buildResponse(company, null);
    }

    // =====================================================
    // REGENERATE INVITATION CODE
    // =====================================================

    public CompanyManagementResponse regenerateInvitationCode(
            String email) {

        User employer = getUserByEmail(email);
        validateEmployer(employer);

        Company company = companyRepository
                .findByOwnerId(employer.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "You have not created a company"
                        )
                );

        String newInvitationCode =
                generateUniqueInvitationCode();

        company.setInvitationCodeHash(
                hashInvitationCode(newInvitationCode)
        );

        companyRepository.save(company);

        // Previous invitation code becomes invalid.
        return buildResponse(company, newInvitationCode);
    }

    // =====================================================
    // SYNCHRONIZE EMPLOYER PROFILE
    // =====================================================

    private void synchronizeEmployerProfile(
            User employer,
            Company company) {

        employer.setCompanyDescription(
                company.getCompanyDescription()
        );

        employer.setCompanyWebsite(
                company.getCompanyWebsite()
        );

        employer.setCompanyLogo(
                company.getCompanyLogo()
        );

        employer.setCompanyAddress(
                company.getCompanyAddress()
        );

        employer.setContactNumber(
                company.getContactNumber()
        );
    }

    // =====================================================
    // FIND AUTHENTICATED USER
    // =====================================================

    private User getUserByEmail(String email) {

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Authenticated user email is required"
            );
        }

        User user = userRepository.findByEmail(
                email.trim().toLowerCase(Locale.ROOT)
        );

        if (user == null) {
            throw new IllegalArgumentException(
                    "Authenticated user not found"
            );
        }

        return user;
    }

    // =====================================================
    // VALIDATE EMPLOYER
    // =====================================================

    private void validateEmployer(User user) {

        if (!"ROLE_EMPLOYER".equals(user.getRole())) {
            throw new IllegalArgumentException(
                    "Only employers can perform this operation"
            );
        }
    }

    // =====================================================
    // GENERATE SECURE INVITATION CODE
    // =====================================================

    private String generateUniqueInvitationCode() {

        for (int attempt = 0; attempt < 5; attempt++) {

            byte[] randomBytes = new byte[32];

            secureRandom.nextBytes(randomBytes);

            String code = Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(randomBytes);

            String hash = hashInvitationCode(code);

            if (companyRepository
                    .findByInvitationCodeHash(hash)
                    .isEmpty()) {

                return code;
            }
        }

        throw new IllegalStateException(
                "Unable to generate a unique invitation code"
        );
    }

    // =====================================================
    // SHA-256 HASH
    // =====================================================

    private String hashInvitationCode(String invitationCode) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    invitationCode.getBytes(StandardCharsets.UTF_8)
            );

            return java.util.HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "Unable to hash invitation code",
                    exception
            );
        }
    }

    // =====================================================
    // BUILD RESPONSE
    // =====================================================

    private CompanyManagementResponse buildResponse(
            Company company,
            String invitationCode) {

        CompanyManagementResponse response =
                new CompanyManagementResponse();

        response.setCompanyId(company.getId());
        response.setCompanyName(company.getCompanyName());

        response.setCompanyDescription(
                company.getCompanyDescription()
        );

        response.setCompanyWebsite(
                company.getCompanyWebsite()
        );

        response.setCompanyLogo(company.getCompanyLogo());

        response.setCompanyAddress(
                company.getCompanyAddress()
        );

        response.setContactNumber(company.getContactNumber());

        response.setInvitationCode(invitationCode);

        response.setCreatedAt(company.getCreatedAt());

        return response;
    }
}
