package com.erasm.service;

import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.Semaphore;
import org.springframework.transaction.annotation.Transactional;
import com.erasm.repository.RoleRepository;
import com.erasm.enums.RoleType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.erasm.dto.request.LoginRequestDTO;
import com.erasm.dto.request.RegisterRequestDTO;
import com.erasm.dto.response.LoginResponseDTO;
import com.erasm.dto.response.RegisterResponseDTO;
import com.erasm.entity.Employee;
import com.erasm.entity.User;
import com.erasm.enums.AuditAction;
import com.erasm.exception.EmployeeNotFoundException;
import com.erasm.exception.RegistrationConflictException;
import com.erasm.repository.EmployeeRepository;
import com.erasm.repository.UserRepository;
import com.erasm.security.CustomUserDetails;
import com.erasm.security.JwtUtil;

@Service
public class AuthenticationService {

    // Bound competing BCrypt checks without reducing the password work factor.
    private final Semaphore loginSlots = new Semaphore(Runtime.getRuntime().availableProcessors(), true);
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;
    
    private static final Logger logger =LoggerFactory.getLogger(AuthenticationService.class);

    public AuthenticationService(
            AuthenticationManager authenticationManager,
            JwtUtil jwtUtil,
            UserRepository userRepository,
            EmployeeRepository employeeRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            AuditLogService auditLogService) {

        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogService = auditLogService;
    }

    public void logout(io.jsonwebtoken.Claims claims, CustomUserDetails principal) {
        jwtUtil.revoke(claims);
        auditLogService.recordAction(principal.getUser().getEmployee(), AuditAction.LOGOUT,
                "User", principal.getUser().getId(), "Signed out");
    }

    public LoginResponseDTO login(LoginRequestDTO request) {

        Authentication authentication;
        loginSlots.acquireUninterruptibly();
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        } finally {
            loginSlots.release();
        }

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        String token =
                jwtUtil.generateToken(userDetails);

        LoginResponseDTO response =
                new LoginResponseDTO();

        response.setToken(token);
        response.setUsername(userDetails.getUsername());

        response.setRole(
                userDetails.getUser()
                        .getEmployee()
                        .getRole()
                        .getRoleName()
                        .name());
        response.setEmployeeId(
                userDetails.getEmployeeId());

        auditLogService.recordAction(userDetails.getUser().getEmployee(), AuditAction.LOGIN,
                "User", userDetails.getUser().getId(), "Signed in");
        logger.debug("User signed in successfully.");
        return response;
    }

    @org.springframework.beans.factory.annotation.Value("${ERASM_SETUP_KEY:}")
    private String setupKey;

    public boolean setupAvailable() {
        return setupKey != null && setupKey.length() >= 24
                && !userRepository.existsByEmployeeRoleRoleName(RoleType.ADMIN);
    }

    private Employee createEmployee(RegisterRequestDTO request) {
        if (employeeRepository.existsByEmail(request.getEmail())
                || employeeRepository.existsByPhone(request.getPhone())) {
            throw new RegistrationConflictException(
                    "An employee already uses this email or phone. Sign in or ask your administrator to link your account.");
        }

        Employee employee = new Employee();
        employee.setRole(roleRepository.findByRoleName(request.getSetupKey() == null ? RoleType.EMPLOYEE : RoleType.ADMIN)
                .orElseThrow(() -> new RegistrationConflictException(
                        "Registration needs the Employee role. Please contact your administrator.")));
        employee.setEmployeeCode("EMP-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        employee.setFirstName(request.getFirstName().strip());
        employee.setLastName(request.getLastName().strip());
        employee.setEmail(request.getEmail());
        employee.setPhone(request.getPhone());
        employee.setDepartment("Unassigned");
        employee.setDesignation("Employee");
        employee.setExperience(0.0);
        employee.setJoiningDate(LocalDate.now());

        Employee saved = employeeRepository.save(employee);
        auditLogService.recordAction(saved, AuditAction.CREATE, "Employee", saved.getId(),
                "Employee profile created during registration");
        return saved;
    }

    @Transactional(isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public RegisterResponseDTO register(RegisterRequestDTO request) {
        if (request.getSetupKey() != null) {
            roleRepository.findLockedByRoleName(RoleType.ADMIN).orElseThrow();
            if (!setupAvailable() || !java.security.MessageDigest.isEqual(
                    setupKey.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                    request.getSetupKey().getBytes(java.nio.charset.StandardCharsets.UTF_8))) {
                throw new org.springframework.security.access.AccessDeniedException("Setup unavailable or key invalid");
            }
        }

        if (userRepository.existsByUsername(request.getUsername())) {

            logger.warn("Operation rejected due to invalid or conflicting details.");

            throw new RegistrationConflictException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {

            logger.warn("Operation rejected due to invalid or conflicting details.");

            throw new RegistrationConflictException("Email already exists");
        }

        Employee employee = request.getEmployeeId() == null
                ? createEmployee(request)
                : employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with id: "
                                        + request.getEmployeeId()));

        if (userRepository.existsByEmployee(employee)) {

            logger.warn("Operation rejected due to invalid or conflicting details.");

            throw new RegistrationConflictException(
                    "This employee already has an account. Sign in or contact your administrator for help.");
        }

        User user = new User();

        user.setUsername(request.getUsername());

        user.setPassword(
                passwordEncoder.encode(request.getPassword()));

        user.setEmail(request.getEmail());

        user.setEnabled(true);

        user.setEmployee(employee);

        User savedUser = userRepository.save(user);

        auditLogService.recordAction(
                employee,
                AuditAction.CREATE,
                "User",
                savedUser.getId(),
                "User account created");

        logger.info("User account registered.");

        RegisterResponseDTO response =
                new RegisterResponseDTO();

        response.setId(savedUser.getId());

        response.setUsername(savedUser.getUsername());

        response.setEmail(savedUser.getEmail());

        response.setEmployeeId(employee.getId());
        response.setEmployeeCode(employee.getEmployeeCode());

        response.setEmployeeName(
                employee.getFirstName() + " " + employee.getLastName());

        response.setRole(
                employee.getRole()
                        .getRoleName()
                        .name());

        response.setEnabled(savedUser.getEnabled());

        return response;
    }
    
    

}