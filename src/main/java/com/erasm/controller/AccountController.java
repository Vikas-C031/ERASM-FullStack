package com.erasm.controller;

import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.erasm.security.CustomUserDetails;
import com.erasm.dto.request.*;
import com.erasm.dto.response.*;
import com.erasm.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/me")
@RequiredArgsConstructor
public class AccountController {
    private final EmployeeService employees;
    private final EmployeeSkillService skills;
    private final CertificationService certificates;
    private final AllocationService allocations;
    private final UserService users;

    @GetMapping
    public EmployeeResponseDTO profile(@AuthenticationPrincipal CustomUserDetails me) {
        return employees.getEmployeeById(me.getEmployeeId());
    }

    @PutMapping
    public EmployeeResponseDTO edit(@AuthenticationPrincipal CustomUserDetails me,
                                    @Valid @RequestBody ProfileRequest dto) {
        return employees.updateProfile(me.getEmployeeId(), dto);
    }

    @PutMapping("/change-password")
    public void password(@AuthenticationPrincipal CustomUserDetails me,
                         @Valid @RequestBody ChangePasswordRequestDTO dto) {
        users.changePassword(me.getUser().getId(), dto);
    }

    @GetMapping("/allocations")
    public List<AllocationResponseDTO> assignments(@AuthenticationPrincipal CustomUserDetails me) {
        return allocations.getAllocationsByEmployee(me.getEmployeeId());
    }

    @GetMapping("/employee-skills")
    public List<EmployeeSkillResponseDTO> skills(@AuthenticationPrincipal CustomUserDetails me) {
        return skills.getSkillsByEmployee(me.getEmployeeId());
    }

    @PostMapping("/employee-skills")
    public EmployeeSkillResponseDTO addSkill(@AuthenticationPrincipal CustomUserDetails me,
                                             @Valid @RequestBody EmployeeSkillRequestDTO dto) {
        dto.setEmployeeId(me.getEmployeeId());
        return skills.createEmployeeSkill(dto);
    }

    @PutMapping("/employee-skills/{id}")
    public EmployeeSkillResponseDTO editSkill(@AuthenticationPrincipal CustomUserDetails me,
            @PathVariable Long id, @Valid @RequestBody EmployeeSkillRequestDTO dto) {
        dto.setEmployeeId(me.getEmployeeId());
        return skills.updatePersonalSkill(id, dto);
    }

    @GetMapping("/certifications")
    public List<CertificationResponseDTO> certificates(@AuthenticationPrincipal CustomUserDetails me) {
        return certificates.getCertificationsByEmployee(me.getEmployeeId());
    }

    @PostMapping("/certifications")
    public CertificationResponseDTO addCertificate(@AuthenticationPrincipal CustomUserDetails me,
            @Valid @RequestBody CertificationRequestDTO dto) {
        dto.setEmployeeId(me.getEmployeeId());
        return certificates.createCertification(dto);
    }

    @PutMapping("/certifications/{id}")
    public CertificationResponseDTO editCertificate(@AuthenticationPrincipal CustomUserDetails me,
            @PathVariable Long id, @Valid @RequestBody CertificationRequestDTO dto) {
        dto.setEmployeeId(me.getEmployeeId());
        return certificates.updatePersonalCertification(id, dto);
    }
}
