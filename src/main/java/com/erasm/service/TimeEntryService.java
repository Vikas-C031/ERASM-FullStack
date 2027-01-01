package com.erasm.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.erasm.dto.request.HoursRequest;
import com.erasm.dto.response.Identified;
import com.erasm.entity.TimeEntry;
import com.erasm.repository.TimeEntryRepository;
import com.erasm.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class TimeEntryService {
    private final TimeEntryRepository entries;
    private final EmployeeRepository employees;

    public record Entry(Long id, LocalDate workDate, BigDecimal totalHours, BigDecimal billableHours,
                        BigDecimal benchHours) implements Identified {
        public Long getId() { return id; }
        Entry(TimeEntry t) {
            this(t.getId(), t.getWorkDate(), t.getTotalHours(), t.getBillableHours(), t.getBenchHours());
        }
    }

    public record Summary(String employeeCode, String employeeName, BigDecimal totalHours,
                          BigDecimal billableHours, BigDecimal benchHours,
                          BigDecimal billablePercentage, BigDecimal benchPercentage) {}

    public List<Entry> list(Long employeeId) {
        return entries.findByEmployeeIdOrderByWorkDateDesc(employeeId).stream().map(Entry::new).toList();
    }

    private TimeEntry own(Long id, Long employeeId) {
        return entries.findByIdAndEmployeeId(id, employeeId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Time entry not found"));
    }

    private Entry save(TimeEntry entry, HoursRequest dto) {
        if (dto.billableHours().add(dto.benchHours()).compareTo(dto.totalHours()) > 0)
            throw new IllegalArgumentException("Billable and bench hours cannot exceed the daily total");
        entry.setWorkDate(dto.workDate());
        entry.setTotalHours(dto.totalHours());
        entry.setBillableHours(dto.billableHours());
        entry.setBenchHours(dto.benchHours());
        try {
            return new Entry(entries.saveAndFlush(entry));
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("You already logged this date. Edit the existing entry.");
        }
    }

    public Entry createEntry(Long employeeId, HoursRequest dto) {
        var entry = new TimeEntry();
        entry.setEmployee(employees.getReferenceById(employeeId));
        return save(entry, dto);
    }

    public Entry updateEntry(Long id, Long employeeId, HoursRequest dto) {
        return save(own(id,employeeId), dto);
    }

    public void deleteEntry(Long id, Long employeeId) {
        entries.delete(own(id,employeeId));
    }

    private BigDecimal percentage(BigDecimal hours, BigDecimal total) {
        return hours.movePointRight(2).divide(total, 2, RoundingMode.HALF_UP);
    }

    public List<Summary> report(LocalDate start, LocalDate end) {
        if (start.isAfter(end)) throw new IllegalArgumentException("Start must precede or equal end");
        return entries.totals(start, end).stream().map(t -> new Summary(t.getCode(), t.getName(), t.getTotal(),
                t.getBillable(), t.getBench(), percentage(t.getBillable(), t.getTotal()),
                percentage(t.getBench(),t.getTotal()))).toList();
    }
}
