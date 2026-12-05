package com.academic.erp.repository;

import com.academic.erp.entity.Domain;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DomainRepository
        extends JpaRepository<Domain, Long> {

    boolean existsByProgramIgnoreCaseAndBatch(
            String program, Integer batch);

    boolean existsByProgramIgnoreCaseAndBatchAndDomainIdNot(
            String program, Integer batch, Long domainId);
}