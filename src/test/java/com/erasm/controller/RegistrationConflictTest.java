package com.erasm.controller;

import com.erasm.entity.Employee;
import com.erasm.entity.Role;
import com.erasm.entity.User;
import com.erasm.enums.RoleType;
import com.erasm.exception.GlobalExceptionHandler;
import com.erasm.repository.EmployeeRepository;
import com.erasm.repository.RoleRepository;
import com.erasm.repository.UserRepository;
import com.erasm.service.AuditLogService;
import com.erasm.service.AuthenticationService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class RegistrationConflictTest {
    @Mock EmployeeRepository employees;
    @Mock UserRepository users;
    @Mock RoleRepository roles;
    @Mock AuditLogService audit;
    @Mock PasswordEncoder encoder;
    @InjectMocks AuthenticationService service;
    private MockMvc mvc;
    private static final String PROFILE = """
            {"firstName":"Test","lastName":"Name","phone":"1234567890",
            "username":"test","email":"test@example.org","password":"example123"}
            """;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.standaloneSetup(new AuthController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    void existingProfileReturnsConflictWithoutSaving() throws Exception {
        when(employees.existsByEmail("test@example.org")).thenReturn(true);
        mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(PROFILE))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("already uses")));
        verify(employees, never()).save(any());
        verify(users, never()).save(any());
    }

    @Test
    void createsEmployeeAndIgnoresSuppliedIdentityAndRole() throws Exception {
        Role role = new Role();
        role.setRoleName(RoleType.EMPLOYEE);
        when(roles.findByRoleName(RoleType.EMPLOYEE)).thenReturn(Optional.of(role));
        when(employees.save(any(Employee.class))).thenAnswer(call -> {
            Employee employee = call.getArgument(0);
            ReflectionTestUtils.setField(employee, "id", 42L);
            return employee;
        });
        when(encoder.encode("example123")).thenReturn("encoded");
        when(users.save(any(User.class))).thenAnswer(call -> call.getArgument(0));
        mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(PROFILE.replace("{", "{\"employeeId\":1111,\"role\":\"ADMIN\",")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeId").value(42))
                .andExpect(jsonPath("$.employeeCode").isNotEmpty())
                .andExpect(jsonPath("$.role").value("EMPLOYEE"));
        verify(employees, never()).findById(anyLong());
    }

    @Test
    void invalidPhoneDoesNotCreateRecords() throws Exception {
        mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(PROFILE.replace("1234567890", "1111")))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(employees, users);
    }
}
