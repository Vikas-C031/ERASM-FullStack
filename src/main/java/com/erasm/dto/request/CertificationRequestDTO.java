package com.erasm.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CertificationRequestDTO {
	
    @NotNull(groups = AssignedEmployee.class)
    private Long employeeId;
    @NotBlank
    @Size(max = 150)
    private String certificationName;
    @NotBlank
    @Size(max = 100)
    private String issuingOrganization;
    @NotNull
    private LocalDate issueDate;
    private LocalDate expiryDate;
    @Size(max = 100)
    private String certificateNumber;
    @Size(max = 255)
    private String certificateUrl;

}
