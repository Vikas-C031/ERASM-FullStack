package com.erasm.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.erasm.dto.request.LoginRequestDTO;
import com.erasm.dto.request.RegisterRequestDTO;
import com.erasm.dto.response.LoginResponseDTO;
import com.erasm.dto.response.RegisterResponseDTO;
import com.erasm.entity.Employee;
import com.erasm.entity.Role;
import com.erasm.entity.User;
import com.erasm.enums.RoleType;
import com.erasm.exception.EmployeeNotFoundException;
import com.erasm.repository.EmployeeRepository;
import com.erasm.repository.UserRepository;
import com.erasm.security.CustomUserDetails;
import com.erasm.security.JwtUtil;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthenticationService authenticationService;

    private User user;
    private Employee employee;
    private Role role;

    @BeforeEach
    void setUp() {

        role = new Role();
        role.setRoleName(RoleType.ADMIN);

        employee = new Employee();
        ReflectionTestUtils.setField(employee, "id", 1L);
        employee.setEmployeeCode("EMP001");
        employee.setFirstName("Vikas");
        employee.setLastName("C");
        employee.setRole(role);

        user = new User();
        ReflectionTestUtils.setField(user, "id", 1L);

        user.setUsername("admin");
        user.setPassword("encodedPassword");
        user.setEmail("admin@erasm.com");
        user.setEnabled(true);
        user.setEmployee(employee);
    }

    @Test
    void testLogin_Success() {

        LoginRequestDTO dto = new LoginRequestDTO();

        dto.setUsername("admin");
        dto.setPassword("admin123");

        CustomUserDetails userDetails =
                new CustomUserDetails(user);

        when(authenticationManager.authenticate(any()))
                .thenReturn(authentication);

        when(authentication.getPrincipal())
                .thenReturn(userDetails);

        when(jwtUtil.generateToken(userDetails))
                .thenReturn("jwt-token");

        LoginResponseDTO response =
                authenticationService.login(dto);

        assertNotNull(response);

        assertEquals("admin",
                response.getUsername());

        assertEquals("jwt-token",
                response.getToken());

        assertEquals("ADMIN",
                response.getRole());

        assertEquals(1L,
                response.getEmployeeId());
    }

    @Test
    void testRegister_Success() {

        RegisterRequestDTO dto =
                new RegisterRequestDTO();

        dto.setUsername("admin");
        dto.setPassword("admin123");
        dto.setEmail("admin@erasm.com");
        dto.setEmployeeId(1L);

        when(userRepository.existsByUsername("admin"))
                .thenReturn(false);

        when(userRepository.existsByEmail("admin@erasm.com"))
                .thenReturn(false);

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(userRepository.existsByEmployee(employee))
                .thenReturn(false);

        when(passwordEncoder.encode("admin123"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenReturn(user);

        RegisterResponseDTO response =
                authenticationService.register(dto);

        assertNotNull(response);

        assertEquals("admin",
                response.getUsername());

        assertEquals("admin@erasm.com",
                response.getEmail());

        verify(auditLogService)
                .recordAction(any(),
                        any(),
                        anyString(),
                        anyLong(),
                        anyString());
    }

    @Test
    void testRegister_DuplicateUsername() {

        RegisterRequestDTO dto =
                new RegisterRequestDTO();

        dto.setUsername("admin");

        when(userRepository.existsByUsername("admin"))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.register(dto));
    }

    @Test
    void testRegister_DuplicateEmail() {

        RegisterRequestDTO dto =
                new RegisterRequestDTO();

        dto.setUsername("admin");

        dto.setEmail("admin@erasm.com");

        when(userRepository.existsByUsername("admin"))
                .thenReturn(false);

        when(userRepository.existsByEmail("admin@erasm.com"))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.register(dto));
    }

    @Test
    void testRegister_EmployeeNotFound() {

        RegisterRequestDTO dto =
                new RegisterRequestDTO();

        dto.setUsername("admin");
        dto.setEmail("admin@erasm.com");
        dto.setEmployeeId(1L);

        when(userRepository.existsByUsername(anyString()))
                .thenReturn(false);

        when(userRepository.existsByEmail(anyString()))
                .thenReturn(false);

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                EmployeeNotFoundException.class,
                () -> authenticationService.register(dto));
    }

    @Test
    void testRegister_EmployeeAlreadyHasAccount() {

        RegisterRequestDTO dto =
                new RegisterRequestDTO();

        dto.setUsername("admin");
        dto.setEmail("admin@erasm.com");
        dto.setEmployeeId(1L);

        when(userRepository.existsByUsername(anyString()))
                .thenReturn(false);

        when(userRepository.existsByEmail(anyString()))
                .thenReturn(false);

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(userRepository.existsByEmployee(employee))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.register(dto));
    }

}