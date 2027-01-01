package com.erasm.entity;

import jakarta.persistence.*;
import lombok.*;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SkillRequirement {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id")
    private Skill skill;

    @Column(name = "requested_role", length = 100, nullable = false)
    private String role;

    @Column(name = "years_required", nullable = false)
    private Double experience;

    @Column(name = "people_needed", nullable = false)
    private Integer count;
}
