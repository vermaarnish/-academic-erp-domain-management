package com.academic.erp.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DomainResponse {

    private Long domainId;

    private String program;

    private Integer batch;

    private Integer capacity;

    private String qualification;

    private Long enrolledStudents;

    private Long availableSeats;
}