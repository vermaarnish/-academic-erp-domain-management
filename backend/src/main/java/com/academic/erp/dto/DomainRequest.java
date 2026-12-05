package com.academic.erp.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DomainRequest {

    @NotBlank(message = "Program name is required")
    @Size(max = 100, message = "Program name is too long")
    private String program;

    @NotNull(message = "Batch is required")
    @Min(value = 2000, message = "Batch must be at least 2000")
    @Max(value = 2100, message = "Batch must not exceed 2100")
    private Integer batch;

    @NotNull(message = "Capacity is required")
    @Positive(message = "Capacity must be greater than zero")
    private Integer capacity;

    @NotBlank(message = "Qualification is required")
    @Size(max = 255, message = "Qualification is too long")
    private String qualification;
}