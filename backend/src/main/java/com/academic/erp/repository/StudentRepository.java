package com.academic.erp.repository;

import com.academic.erp.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository
        extends JpaRepository<Student, Long> {

    List<Student> findAllByDomain_DomainIdOrderByRollNumberAsc(
            Long domainId);

    long countByDomain_DomainId(Long domainId);
}