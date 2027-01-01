package com.erasm.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.*;

@Entity
@Getter
@Setter
@Table(name = "time_entries", uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id","work_date"}),
        indexes = @Index(name="idx_work_date",columnList="work_date"))
public class TimeEntry extends BaseEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "employee_id")
    private Employee employee;
    @Column(name="work_date",nullable=false)
    private LocalDate workDate;
    @Column(precision=4,scale=2,nullable=false)
    private BigDecimal totalHours;
    @Column(precision=4,scale=2,nullable=false)
    private BigDecimal billableHours;
    @Column(precision=4,scale=2,nullable=false)
    private BigDecimal benchHours;
}
