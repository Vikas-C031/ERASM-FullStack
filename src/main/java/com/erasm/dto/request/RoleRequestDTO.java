package com.erasm.dto.request;

import jakarta.validation.constraints.*;

import com.erasm.enums.RoleType;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoleRequestDTO {

    @NotNull
    private RoleType roleName;
	

}
