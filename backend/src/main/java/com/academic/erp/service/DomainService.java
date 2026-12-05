
package com.academic.erp.service;

import com.academic.erp.dto.DomainRequest;
import com.academic.erp.dto.DomainResponse;
import com.academic.erp.dto.StudentResponse;

import com.academic.erp.entity.Domain;
import com.academic.erp.entity.Student;

import com.academic.erp.repository.DomainRepository;
import com.academic.erp.repository.StudentRepository;

import com.academic.erp.exception.ConflictException;
import com.academic.erp.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DomainService {

    private final DomainRepository domainRepository;
    private final StudentRepository studentRepository;


    // 1. Find domain or throw exception

    private Domain findDomain(Long id) {

        return domainRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Domain not found with ID: " + id
                        )
                );
    }


    // 2. Convert Domain entity into DTO

    private DomainResponse toResponse(Domain domain) {

        long enrolledStudents =
                studentRepository.countByDomain_DomainId(
                        domain.getDomainId());

        return DomainResponse.builder()
                .domainId(domain.getDomainId())
                .program(domain.getProgram())
                .batch(domain.getBatch())
                .capacity(domain.getCapacity())
                .qualification(domain.getQualification())
                .enrolledStudents(enrolledStudents)
                .availableSeats(
                        domain.getCapacity() - enrolledStudents)
                .build();
    }


    // 3. Convert Student entity into DTO

    private StudentResponse toStudentResponse(Student student) {

        return StudentResponse.builder()
                .studentId(student.getStudentId())
                .rollNumber(student.getRollNumber())
                .firstName(student.getFirstName())
                .lastName(student.getLastName())
                .email(student.getEmail())
                .cgpa(student.getCgpa())
                .totalCredits(student.getTotalCredits())
                .graduationYear(student.getGraduationYear())
                .build();
    }


    // 4. Get all domains

    @Transactional(readOnly = true)
    public List<DomainResponse> getAllDomains() {

        List<Domain> domains = domainRepository.findAll();

        List<DomainResponse> response = new ArrayList<>();

        for (Domain domain : domains) {
            response.add(toResponse(domain));
        }

        return response;
    }


    // 5. Get a domain by ID

    @Transactional(readOnly = true)
    public DomainResponse getDomainById(Long id) {

        Domain domain = findDomain(id);

        return toResponse(domain);
    }


    // 6. Create domain

    @Transactional
    public DomainResponse createDomain(DomainRequest request) {

        String program = request.getProgram().trim();

        if (domainRepository
                .existsByProgramIgnoreCaseAndBatch(
                        program, request.getBatch())) {

            throw new ConflictException(
                    "Domain with this program and batch already exists");
        }

        Domain domain = Domain.builder()
                .program(program)
                .batch(request.getBatch())
                .capacity(request.getCapacity())
                .qualification(request.getQualification().trim())
                .build();

        Domain savedDomain = domainRepository.save(domain);

        return toResponse(savedDomain);
    }


    // 7. Update domain

    @Transactional
    public DomainResponse updateDomain(
            Long id, DomainRequest request) {

        Domain domain = findDomain(id);

        String program = request.getProgram().trim();

        if (domainRepository
                .existsByProgramIgnoreCaseAndBatchAndDomainIdNot(
                        program,
                        request.getBatch(),
                        id)) {

            throw new ConflictException(
                    "Another domain with this program and batch already exists");
        }

        long enrolledStudents =
                studentRepository.countByDomain_DomainId(id);

        if (request.getCapacity() < enrolledStudents) {

            throw new ConflictException(
                    "Capacity cannot be less than enrolled students: "
                            + enrolledStudents);
        }

        domain.setProgram(program);
        domain.setBatch(request.getBatch());
        domain.setCapacity(request.getCapacity());
        domain.setQualification(
                request.getQualification().trim());

        Domain updatedDomain = domainRepository.save(domain);

        return toResponse(updatedDomain);
    }


    // 8. Delete domain

    @Transactional
    public void deleteDomain(Long id) {

        Domain domain = findDomain(id);

        long enrolledStudents =
                studentRepository.countByDomain_DomainId(id);

        if (enrolledStudents > 0) {

            throw new ConflictException(
                    "Cannot delete domain. "
                            + enrolledStudents
                            + " students are enrolled");
        }

        domainRepository.delete(domain);
    }


    // 9. View students belonging to a domain

    @Transactional(readOnly = true)
    public List<StudentResponse> getStudentsByDomain(Long id) {

        findDomain(id);

        List<Student> students =
                studentRepository
                        .findAllByDomain_DomainIdOrderByRollNumberAsc(id);

        List<StudentResponse> response = new ArrayList<>();

        for (Student student : students) {

            response.add(toStudentResponse(student));
        }

        return response;
    }
}

