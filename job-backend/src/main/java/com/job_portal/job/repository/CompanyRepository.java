package com.job_portal.job.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.job_portal.job.model.Company;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findByOwnerId(Long ownerId);

    Optional<Company> findByInvitationCodeHash(String invitationCodeHash);

    boolean existsByOwnerId(Long ownerId);
}
