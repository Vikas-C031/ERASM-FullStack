package com.erasm.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterResponseDTO implements Identified {

    private Long id;

    private String username;

    private String email;

    private Long employeeId;

    private String employeeCode;

    private String employeeName;

    private String role;

    private Boolean enabled;

}