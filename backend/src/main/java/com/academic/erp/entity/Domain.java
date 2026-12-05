package com.academic.erp.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "domains")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Domain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "domain_id")
    private Long domainId;

    @Column(nullable = false, length = 100)
    private String program;

    @Column(nullable = false)
    private Integer batch;

    @Column(nullable = false)
    private Integer capacity;

    @Column(nullable = false, length = 255)
    private String qualification;
}