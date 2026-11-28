
package com.job_portal.job.service;

import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.job_portal.job.dto.CreateJobRequest;
import com.job_portal.job.model.Job;
import com.job_portal.job.model.User;
import com.job_portal.job.repository.JobRepository;
import com.job_portal.job.repository.UserRepository;
import com.job_portal.job.specifications.JobSpecification;

@Service
@Transactional
public class JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public JobService(
            JobRepository jobRepository,
            UserRepository userRepository) {

        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }

    // =====================================================
    // GET ALL JOBS
    // =====================================================

    @Transactional(readOnly = true)
    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    // =====================================================
    // GET ALL JOBS - PAGINATED
    // =====================================================

    @Transactional(readOnly = true)
    public Page<Job> getAllJobs(Pageable pageable) {

        if (pageable == null) {
            throw new IllegalArgumentException(
                    "Page information is required"
            );
        }

        return jobRepository.findAll(pageable);
    }

    // =====================================================
    // GET JOB BY ID
    // =====================================================

    @Transactional(readOnly = true)
    public Job getJobById(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Job ID is required"
            );
        }

        return jobRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Job not found with ID: " + id
                        )
                );
    }

    // =====================================================
    // CREATE JOB
    // =====================================================

    public Job createJob(
            CreateJobRequest request,
            String employerEmail) {

        validateJobRequest(request);

        User employer = findUserByEmail(employerEmail);

        validateEmployerRole(employer);

        Job job = new Job();

        job.setTitle(request.getTitle().trim());

        job.setLocation(request.getLocation().trim());

        job.setDescription(request.getDescription().trim());

        job.setSalary(request.getSalary());

        job.setCategory(
                cleanOptionalValue(request.getCategory())
        );

        job.setJobType(
                cleanOptionalValue(request.getJobType())
        );

        job.setExperienceLevel(
                cleanOptionalValue(request.getExperienceLevel())
        );

        // Preserve the original job creator.
        job.setEmployer(employer);

        // Associate the job with the employer's company.
        if (employer.getCompany() != null) {

            job.setCompanyEntity(employer.getCompany());

            // Company entity is the source of truth.
            job.setCompany(
                    employer.getCompany().getCompanyName()
            );

        } else {

            // Backward compatibility for accounts
            // that have not created/joined a company yet.
            job.setCompany(request.getCompany().trim());
        }

        return jobRepository.save(job);
    }

    // =====================================================
    // GET JOBS BY EMPLOYER / COMPANY
    // =====================================================

    @Transactional(readOnly = true)
    public List<Job> getJobsByEmployer(Long employerId) {

        if (employerId == null) {
            throw new IllegalArgumentException(
                    "Employer ID is required"
            );
        }

        User employer = userRepository.findById(employerId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Employer not found"
                        )
                );

        // Return all jobs belonging to the employer's company.
        if (employer.getCompany() != null) {

            return jobRepository.findByCompanyEntityId(
                    employer.getCompany().getId()
            );
        }

        // Legacy fallback for users without company membership.
        return jobRepository.findByEmployerId(employerId);
    }

    // =====================================================
    // GET PAGINATED JOBS BY EMPLOYER / COMPANY
    // =====================================================

    @Transactional(readOnly = true)
    public Page<Job> getJobsByEmployer(
            Long employerId,
            Pageable pageable) {

        if (employerId == null) {
            throw new IllegalArgumentException(
                    "Employer ID is required"
            );
        }

        if (pageable == null) {
            throw new IllegalArgumentException(
                    "Page information is required"
            );
        }

        User employer = userRepository.findById(employerId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Employer not found"
                        )
                );

        if (employer.getCompany() != null) {

            Long companyId = employer.getCompany().getId();

            Specification<Job> specification =
                    (root, query, criteriaBuilder) ->
                            criteriaBuilder.equal(
                                    root.get("companyEntity").get("id"),
                                    companyId
                            );

            return jobRepository.findAll(
                    specification,
                    pageable
            );
        }

        // Legacy fallback.
        return jobRepository.findAll(
                JobSpecification.employerIdEquals(employerId),
                pageable
        );
    }

    // =====================================================
    // GET ORIGINAL JOB CREATOR ID
    // =====================================================

    @Transactional(readOnly = true)
    public Long getJobOwnerId(Long jobId) {

        if (jobId == null) {
            return null;
        }

        Job job = jobRepository.findById(jobId)
                .orElse(null);

        if (job == null || job.getEmployer() == null) {
            return null;
        }

        return job.getEmployer().getId();
    }

    // =====================================================
    // CHECK COMPANY JOB ACCESS
    // =====================================================

    @Transactional(readOnly = true)
    public boolean isJobOwnedBy(
            Long jobId,
            String employerEmail) {

        if (jobId == null ||
                employerEmail == null ||
                employerEmail.trim().isEmpty()) {

            return false;
        }

        User user = findUserByEmail(employerEmail);

        if (user == null) {
            return false;
        }

        Job job = jobRepository.findById(jobId)
                .orElse(null);

        return isOwnedByUser(job, user);
    }

    // =====================================================
    // UPDATE JOB
    // =====================================================

    public Job updateJob(
            Long id,
            CreateJobRequest request,
            String employerEmail) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Job ID is required"
            );
        }

        validateJobRequest(request);

        Job job = jobRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Job not found with ID: " + id
                        )
                );

        User employer = findUserByEmail(employerEmail);

        validateEmployerRole(employer);

        if (!isOwnedByUser(job, employer)) {
            throw new IllegalArgumentException(
                    "You are not authorized to modify this job"
            );
        }

        updateJobFields(job, request);

        return jobRepository.save(job);
    }

    // =====================================================
    // DELETE JOB
    // =====================================================

    public boolean deleteJob(
            Long id,
            String employerEmail) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Job ID is required"
            );
        }

        Job job = jobRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Job not found with ID: " + id
                        )
                );

        User employer = findUserByEmail(employerEmail);

        validateEmployerRole(employer);

        if (!isOwnedByUser(job, employer)) {
            throw new IllegalArgumentException(
                    "You are not authorized to delete this job"
            );
        }

        jobRepository.delete(job);

        return true;
    }

    // =====================================================
    // TOTAL JOB COUNT
    // =====================================================

    @Transactional(readOnly = true)
    public long getJobCount() {
        return jobRepository.count();
    }

    // =====================================================
    // ADVANCED JOB SEARCH
    // =====================================================

    @Transactional(readOnly = true)
    public Page<Job> searchJobs(
            String title,
            String location,
            String category,
            String jobType,
            String experienceLevel,
            Double minSalary,
            Double maxSalary,
            Pageable pageable) {

        if (pageable == null) {
            throw new IllegalArgumentException(
                    "Page information is required"
            );
        }

        validateSalaryRange(minSalary, maxSalary);

        Specification<Job> specification =
                Specification.where(null);

        specification = specification.and(
                JobSpecification.titleContains(title)
        );

        specification = specification.and(
                JobSpecification.locationContains(location)
        );

        specification = specification.and(
                JobSpecification.categoryContains(category)
        );

        specification = specification.and(
                JobSpecification.jobTypeContains(jobType)
        );

        specification = specification.and(
                JobSpecification.experienceLevelContains(
                        experienceLevel
                )
        );

        specification = specification.and(
                JobSpecification.salaryGreaterThanOrEqual(
                        minSalary
                )
        );

        specification = specification.and(
                JobSpecification.salaryLessThanOrEqual(
                        maxSalary
                )
        );

        return jobRepository.findAll(
                specification,
                pageable
        );
    }

    // =====================================================
    // FIND USER BY EMAIL
    // =====================================================

    private User findUserByEmail(String email) {

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Authenticated employer or recruiter is required"
            );
        }

        String normalizedEmail = email.trim()
                .toLowerCase(Locale.ROOT);

        return userRepository.findByEmail(normalizedEmail);
    }

    // =====================================================
    // VALIDATE EMPLOYER / RECRUITER ROLE
    // =====================================================

    private void validateEmployerRole(User user) {

        if (user == null || user.getRole() == null) {
            throw new IllegalArgumentException(
                    "Only employers or recruiters can manage jobs"
            );
        }

        String role = user.getRole()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!role.equals("ROLE_EMPLOYER")
                && !role.equals("EMPLOYER")
                && !role.equals("ROLE_RECRUITER")
                && !role.equals("RECRUITER")) {

            throw new IllegalArgumentException(
                    "Only employers or recruiters can manage jobs"
            );
        }
    }

    // =====================================================
    // CHECK COMPANY MEMBERSHIP / LEGACY OWNERSHIP
    // =====================================================

    private boolean isOwnedByUser(
            Job job,
            User user) {

        if (job == null ||
                user == null ||
                user.getId() == null) {

            return false;
        }

        // Company-based authorization.
        if (job.getCompanyEntity() != null &&
                user.getCompany() != null) {

            return job.getCompanyEntity().getId() != null
                    && job.getCompanyEntity().getId()
                            .equals(user.getCompany().getId());
        }

        // Legacy jobs without a company association:
        // only their original creator can manage them.
        return job.getCompanyEntity() == null
                && job.getEmployer() != null
                && job.getEmployer().getId() != null
                && job.getEmployer().getId().equals(user.getId());
    }

    // =====================================================
    // UPDATE JOB FIELDS
    // =====================================================

    private void updateJobFields(
            Job job,
            CreateJobRequest request) {

        job.setTitle(request.getTitle().trim());

        job.setLocation(request.getLocation().trim());

        job.setDescription(request.getDescription().trim());

        job.setSalary(request.getSalary());

        job.setCategory(
                cleanOptionalValue(request.getCategory())
        );

        job.setJobType(
                cleanOptionalValue(request.getJobType())
        );

        job.setExperienceLevel(
                cleanOptionalValue(request.getExperienceLevel())
        );

        // Do not allow a job update to change its company.
        // The company profile is the source of truth.
        if (job.getCompanyEntity() == null) {
            job.setCompany(request.getCompany().trim());
        } else {
            job.setCompany(
                    job.getCompanyEntity().getCompanyName()
            );
        }
    }

    // =====================================================
    // VALIDATE JOB REQUEST
    // =====================================================

    private void validateJobRequest(CreateJobRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Job details are required"
            );
        }

        if (!hasText(request.getTitle())) {
            throw new IllegalArgumentException(
                    "Job title is required"
            );
        }

        if (!hasText(request.getCompany())) {
            throw new IllegalArgumentException(
                    "Company name is required"
            );
        }

        if (!hasText(request.getLocation())) {
            throw new IllegalArgumentException(
                    "Location is required"
            );
        }

        if (!hasText(request.getDescription())) {
            throw new IllegalArgumentException(
                    "Job description is required"
            );
        }

        if (request.getSalary() == null) {
            throw new IllegalArgumentException(
                    "Salary is required"
            );
        }

        if (request.getSalary() < 0) {
            throw new IllegalArgumentException(
                    "Salary cannot be negative"
            );
        }
    }

    // =====================================================
    // VALIDATE SALARY RANGE
    // =====================================================

    private void validateSalaryRange(
            Double minSalary,
            Double maxSalary) {

        if (minSalary != null && minSalary < 0) {
            throw new IllegalArgumentException(
                    "Minimum salary cannot be negative"
            );
        }

        if (maxSalary != null && maxSalary < 0) {
            throw new IllegalArgumentException(
                    "Maximum salary cannot be negative"
            );
        }

        if (minSalary != null &&
                maxSalary != null &&
                minSalary > maxSalary) {

            throw new IllegalArgumentException(
                    "Minimum salary cannot be greater than maximum salary"
            );
        }
    }

    // =====================================================
    // OPTIONAL VALUE CLEANUP
    // =====================================================

    private String cleanOptionalValue(String value) {

        if (!hasText(value)) {
            return null;
        }

        return value.trim();
    }

    // =====================================================
    // TEXT CHECK
    // =====================================================

    private boolean hasText(String value) {

        return value != null &&
                !value.trim().isEmpty();
    }
}
