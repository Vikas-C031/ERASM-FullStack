package com.erasm.service;

import com.erasm.entity.*;
import com.erasm.enums.*;
import com.erasm.exception.AllocationException;
import com.erasm.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.util.*;

@Component
@RequiredArgsConstructor
public class Staffing {
    private final AllocationRepository allocations;
    private final EmployeeSkillRepository skills;
    private final ResourceRequestRepository requests;
    private final AuditLogService audit;

    // Inclusive ranges. Compute peak load, not the sum of all assignments touching the window.
    static int peak(List<Allocation> jobs, LocalDate start, LocalDate end, Long ignoreId, Long projectId) {
        return peak(jobs, start, end, ignoreId, projectId, false);
    }

    private static int peak(List<Allocation> jobs, LocalDate start, LocalDate end, Long ignoreId,
                            Long projectId, boolean countPeople) {
        var changes = new TreeMap<Long, Integer>();
        for (var a : jobs) {
            if (a.getStatus() != AllocationStatus.ACTIVE || (ignoreId != null && Objects.equals(a.getId(), ignoreId))
                    || a.getStartDate().isAfter(end) || a.getEndDate().isBefore(start)) continue;
            if (a.getProject().getId().equals(projectId))
                throw new AllocationException("This employee already has an overlapping assignment on this project");
            int weight = countPeople ? 1 : a.getAllocationPercentage();
            changes.merge(Math.max(start.toEpochDay(), a.getStartDate().toEpochDay()), weight, Integer::sum);
            changes.merge(Math.min(end.toEpochDay(), a.getEndDate().toEpochDay()) + 1, -weight, Integer::sum);
        }
        int load = 0, peak = 0;
        for (int delta : changes.values()) {
            load += delta;
            peak = Math.max(peak, load);
        }
        return peak;
    }

    private void qualify(Employee employee, SkillRequirement line, String role) {
        if (!line.getRole().strip().equalsIgnoreCase(role.strip()))
            throw new AllocationException("Project role must match " + line.getRole());
        var proof = skills.findByEmployeeAndSkill(employee, line.getSkill())
                .orElseThrow(() -> new AllocationException("Employee needs " + line.getSkill().getSkillName()));
        if (proof.getYearsOfExperience() < line.getExperience() || employee.getExperience() < line.getExperience())
            throw new AllocationException("Insufficient experience for " + line.getSkill().getSkillName()
                    + ". Check both the employee profile and the skill record.");
    }

    // Callers hold the employee and project locks before assigning a request slot.
    public void link(Allocation a, Long requestId, Long skillId) {
        if (requestId == null) {
            if (skillId != null) throw new AllocationException("Choose a request for this skill");
            a.setRequest(null);
            a.setSkill(null);
            return;
        }
        var request = requests.findLockedById(requestId)
                .orElseThrow(() -> new AllocationException("Request not found"));
        if (request.getStatus() != RequestStatus.APPROVED && request.getStatus() != RequestStatus.ALLOCATED)
            throw new AllocationException("Only approved or allocated requests accept assignments");
        if (!request.getProject().getId().equals(a.getProject().getId()))
            throw new AllocationException("Request belongs to a different project");
        var line = request.requirements().stream().filter(r -> r.getSkill().getId().equals(skillId))
                .findFirst().orElseThrow(() -> new AllocationException("Select a skill required by this request"));
        qualify(a.getEmployee(), line, a.getProjectRole());
        var others = allocations.findByRequest(request).stream()
                .filter(x -> !x.getId().equals(a.getId()) && x.getSkill().getId().equals(skillId)).toList();
        if (peak(others, a.getStartDate(), a.getEndDate(), a.getId(), null, true) >= line.getCount())
            throw new AllocationException("This skill is already staffed for the requested dates");
        a.setRequest(request);
        a.setSkill(line.getSkill());
    }

    public void requireStaffed(ResourceRequest request) {
        var today = LocalDate.now();
        var assigned = allocations.findByRequest(request).stream().filter(a -> a.covers(today)).toList();
        var employees = new HashSet<Long>();
        for (var line : request.requirements()) {
            int count = 0;
            for (var a : assigned) {
                if (!a.getSkill().getId().equals(line.getSkill().getId())) continue;
                qualify(a.getEmployee(), line, a.getProjectRole());
                if (!employees.add(a.getEmployee().getId())) throw new AllocationException("Each position requires a distinct employee");
                count++;
            }
            if (count < line.getCount()) throw new AllocationException("Request #" + request.getId() + " needs "
                    + (line.getCount() - count) + " more current assignment(s) for " + line.getSkill().getSkillName());
        }
    }

    public void reconcile(ResourceRequest previous) {
        if (previous == null) return;
        var request = requests.findLockedById(previous.getId()).orElseThrow();
        if (request.getStatus() != RequestStatus.ALLOCATED) return;
        try {
            requireStaffed(request);
        } catch (AllocationException vacancy) {
            request.setStatus(RequestStatus.APPROVED);
            audit.recordAction(request.getRequestedBy(), AuditAction.UPDATE, "Resource Request",
                    request.getId(), "Returned to approved after staffing changed");
        }
    }
}
