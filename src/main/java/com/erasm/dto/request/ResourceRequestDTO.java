package com.erasm.dto.request;

import jakarta.validation.constraints.*;

import com.erasm.enums.RequestPriority;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResourceRequestDTO {

    @NotNull
    private Long projectId;
    @NotNull
    private Long skillId;
    @NotBlank
    @Size(max = 100)
    private String requestedRole;
    @NotNull
    @PositiveOrZero
    private Double experienceRequired;
    @NotNull
    @Positive
    @Max(100000)
    private Integer numberOfResources;
    @NotNull
    private RequestPriority priority;
    @NotNull
    private Long requestedByEmployeeId;

    public record Requirement(@NotNull Long skillId, @NotBlank @Size(max=100) String requestedRole,
                              @NotNull @PositiveOrZero Double experienceRequired,
                              @NotNull @Positive @Max(100000) Integer numberOfResources) {}

    @NotNull @Size(max=49)
    private java.util.List<@NotNull @jakarta.validation.Valid Requirement> additionalSkills = new java.util.ArrayList<>();
}
