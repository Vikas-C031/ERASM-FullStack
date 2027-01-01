package com.erasm.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.erasm.enums.ProjectStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProjectRequestDTO {
	
    @NotBlank
    @Size(max = 20)
    private String projectCode;
    @NotBlank
    @Size(max = 100)
    private String projectName;
    @NotBlank
    @Size(max = 100)
    private String clientName;
    @NotBlank
    @Size(max = 500)
    private String technologyStack;
    @NotNull
    @Positive
    @Digits(integer = 13, fraction = 2)
    private BigDecimal budget;
    @NotNull
    private LocalDate startDate;
    @NotNull
    private LocalDate endDate;
    @NotNull
    private ProjectStatus status;

}
