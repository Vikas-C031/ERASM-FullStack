package com.erasm.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

import com.erasm.enums.AllocationStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AllocationRequestDTO {

    @NotNull
    @com.fasterxml.jackson.annotation.JsonAlias("employeeId")
    private Long employeeID;
    @NotNull
    private Long projectId;
	@Min(value = 1, message = "Allocation percentage must be at least 1")
    @Max(value = 100, message = "Allocation percentage cannot exceed 100")
    @NotNull
    private Integer allocationPercentage;
    @NotBlank
    @Size(max = 100)
    private String projectRole;
    @NotNull
    private LocalDate startDate;
    @NotNull
    private LocalDate endDate;

    private Long requestId;
    private Long skillId;
}
