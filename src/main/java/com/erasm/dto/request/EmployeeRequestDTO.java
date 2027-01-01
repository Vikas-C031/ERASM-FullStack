package com.erasm.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeRequestDTO {
	
	@NotBlank(message="Employee code is required")
    @Size(max = 20)
    private String employeeCode;
	
	@NotBlank(message="First name is required")
    @Size(max = 50)
    private String firstName;
	
	@NotBlank(message="Last name is required")
    @Size(max = 50)
    private String lastName;
	
	@Email(message="Invalid email format")
	@NotBlank(message="Email is required")
    @Size(max = 100)
    private String email;
	
	@NotBlank(message="Phone number is required")
    @Size(max = 10)
    @Pattern(regexp = "[0-9]{10}", message = "Enter a 10-digit phone number.")
    private String phone;
	
	@NotBlank(message="Department is required")
    @Size(max = 100)
    private String department;
	
	@NotBlank(message="Designation is required")
    @Size(max = 100)
    private String designation;
	
	@NotNull(message="Experience is required")
	@PositiveOrZero(message="Experience cannot be negative")
    private Double experience;
	
	@NotNull(message="Joining date is required")
    private LocalDate joiningDate;
	
	@NotNull(message="Role is required")
    private Long roleId;

}
