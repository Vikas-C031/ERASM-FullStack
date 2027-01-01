package com.erasm.repository;

import com.erasm.entity.TimeEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.*;
import java.time.LocalDate;

public interface TimeEntryRepository extends JpaRepository<TimeEntry,Long> {
    List<TimeEntry> findByEmployeeIdOrderByWorkDateDesc(Long employeeId);
    Optional<TimeEntry> findByIdAndEmployeeId(Long id, Long employeeId);

    @Query("""
        select e.employeeCode as code, concat(e.firstName,' ',e.lastName) as name,
        sum(t.totalHours) as total, sum(t.billableHours) as billable, sum(t.benchHours) as bench
        from TimeEntry t join t.employee e where t.workDate between :start and :end
        group by e.id,e.employeeCode,e.firstName,e.lastName order by e.employeeCode
        """)
    List<Totals> totals(LocalDate start, LocalDate end);

    interface Totals {
        String getCode();
        String getName();
        java.math.BigDecimal getTotal();
        java.math.BigDecimal getBillable();
        java.math.BigDecimal getBench();
    }
}
