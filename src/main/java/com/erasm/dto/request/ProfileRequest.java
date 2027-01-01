package com.erasm.dto.request;

import jakarta.validation.constraints.*;

public record ProfileRequest(
        @NotBlank @Size(max = 50) String firstName,
        @NotBlank @Size(max = 50) String lastName,
        @NotBlank @Pattern(regexp = "[0-9]{10}") String phone,
        @NotNull @PositiveOrZero Double experience) {}
