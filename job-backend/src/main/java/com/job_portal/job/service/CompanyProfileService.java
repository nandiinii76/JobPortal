
package com.job_portal.job.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.job_portal.job.dto.CompanyProfileResponse;
import com.job_portal.job.model.Company;
import com.job_portal.job.model.Job;
import com.job_portal.job.model.User;
import com.job_portal.job.repository.JobRepository;
import com.job_portal.job.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class CompanyProfileService {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;

    public CompanyProfileService(
            UserRepository userRepository,
            JobRepository jobRepository) {

        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
    }

    public CompanyProfileResponse getCompany(Long employerId) {

        User employer = userRepository
                .findById(employerId)
                .orElse(null);

        if (employer == null) {
            return null;
        }

        Company company = employer.getCompany();

        List<Job> jobs;

        if (company != null) {

            jobs = jobRepository.findByCompanyEntityId(
                    company.getId()
            );

        } else {

            jobs = jobRepository.findByEmployerId(employerId);
        }

        CompanyProfileResponse response =
                new CompanyProfileResponse();

        response.setEmployerId(employer.getId());

        response.setCompanyName(
                company != null
                        ? company.getCompanyName()
                        : employer.getName()
        );

        response.setCompanyDescription(
                company != null
                        ? company.getCompanyDescription()
                        : employer.getCompanyDescription()
        );

        response.setCompanyWebsite(
                company != null
                        ? company.getCompanyWebsite()
                        : employer.getCompanyWebsite()
        );

        response.setCompanyLogo(
                company != null
                        ? company.getCompanyLogo()
                        : employer.getCompanyLogo()
        );

        response.setCompanyAddress(
                company != null
                        ? company.getCompanyAddress()
                        : employer.getCompanyAddress()
        );

        response.setContactNumber(
                company != null
                        ? company.getContactNumber()
                        : employer.getContactNumber()
        );

        response.setJobs(jobs);

        return response;
    }
}
