package com.erasm.dto.request;

import jakarta.validation.constraints.*;

import com.erasm.enums.SkillLevel;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeSkillRequestDTO {
	
    @NotNull(groups = AssignedEmployee.class)
    private Long employeeId;
    @NotNull
    private Long skillId;
    @NotNull
    private SkillLevel skillLevel;
    @NotNull
    @PositiveOrZero
    private Double yearsOfExperience;

}
