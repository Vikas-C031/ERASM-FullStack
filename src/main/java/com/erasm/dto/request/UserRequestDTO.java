package com.erasm.dto.request;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRequestDTO {
	
	@NotBlank(message="Username is required")
    @Size(max = 50)
    private String username;
	
	@Email(message="Invalid email format")
	@NotBlank(message="email is required")
    @Size(max = 100)
    private String email;
	@Size(min=8,message="Password must contain at least 8 characters")
    private String password;
	
	@NotNull(message="Employee is required")
    private Long employeeId;

}
