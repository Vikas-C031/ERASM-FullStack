package com.erasm.dto.request;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SkillRequestDTO {

    @NotBlank
    @Size(max = 100)
    private String skillName;
    @NotBlank
    @Size(max = 50)
    private String category;
}
