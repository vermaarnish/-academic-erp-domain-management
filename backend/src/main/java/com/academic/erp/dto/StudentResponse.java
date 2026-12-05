package com.academic.erp.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentResponse {

    private Long studentId;

    private String rollNumber;

    private String firstName;

    private String lastName;

    private String email;

    private BigDecimal cgpa;

    private Integer totalCredits;

    private Integer graduationYear;
}
