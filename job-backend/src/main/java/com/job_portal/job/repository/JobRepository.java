package com.job_portal.job.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.job_portal.job.model.Job;

@Repository
public interface JobRepository
        extends JpaRepository<Job, Long>,
                JpaSpecificationExecutor<Job> {

    @EntityGraph(attributePaths = {"employer"})
    List<Job> findByEmployerId(Long employerId);

    long countByEmployerId(Long employerId);

    @EntityGraph(attributePaths = {"employer"})
    List<Job> findByCompanyEntityId(Long companyId);

    long countByCompanyEntityId(Long companyId);

    @EntityGraph(attributePaths = {"employer"})
    List<Job> findByCompany(String company);

    @Override
    @EntityGraph(attributePaths = {"employer"})
    Page<Job> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"employer"})
    Page<Job> findAll(
            Specification<Job> specification,
            Pageable pageable
    );
}