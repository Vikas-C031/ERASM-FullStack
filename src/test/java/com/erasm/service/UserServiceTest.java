package com.erasm.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Collections;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.erasm.dto.request.ChangePasswordRequestDTO;
import com.erasm.dto.request.UserRequestDTO;
import com.erasm.dto.response.UserResponseDTO;
import com.erasm.entity.Employee;
import com.erasm.entity.Role;
import com.erasm.entity.User;
import com.erasm.enums.RoleType;
import com.erasm.exception.UserNotFoundException;
import com.erasm.mapper.UserMapper;
import com.erasm.repository.EmployeeRepository;
import com.erasm.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private UserService userService;

    private User user;
    private Employee employee;
    private Role role;

    private UserRequestDTO requestDTO;
    private UserResponseDTO responseDTO;

    @BeforeEach
    void setUp() {

        role = new Role();
        role.setRoleName(RoleType.ADMIN);

        employee = new Employee();
        ReflectionTestUtils.setField(employee, "id", 1L);
        employee.setEmployeeCode("EMP001");
        employee.setRole(role);

        user = new User();
        ReflectionTestUtils.setField(user, "id", 1L);
        user.setUsername("admin");
        user.setPassword("encodedPassword");
        user.setEmail("admin@erasm.com");
        user.setEmployee(employee);

        requestDTO = new UserRequestDTO();
        requestDTO.setUsername("admin");
        requestDTO.setPassword("admin123");
        requestDTO.setEmail("admin@erasm.com");
        requestDTO.setEmployeeId(1L);

        responseDTO = new UserResponseDTO();
        responseDTO.setUsername("admin");
        responseDTO.setEmail("admin@erasm.com");
    }

    @Test
    void testCreateUserSuccess() {

        when(userRepository.existsByUsername("admin")).thenReturn(false);
        when(userRepository.existsByEmail("admin@erasm.com")).thenReturn(false);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(userRepository.existsByEmployee(employee)).thenReturn(false);
        when(userMapper.toEntity(requestDTO, employee)).thenReturn(user);
        when(passwordEncoder.encode("admin123")).thenReturn("encodedPassword");
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toResponseDTO(user)).thenReturn(responseDTO);

        UserResponseDTO result = userService.createUser(requestDTO);

        assertNotNull(result);
        assertEquals("admin", result.getUsername());

        verify(userRepository).save(user);
    }

    @Test
    void testCreateUserDuplicateUsername() {

        when(userRepository.existsByUsername("admin")).thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(requestDTO));

        verify(userRepository, never()).save(any());
    }

    @Test
    void testGetUserByIdSuccess() {

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userMapper.toResponseDTO(user)).thenReturn(responseDTO);

        UserResponseDTO result = userService.getUserById(1L);

        assertNotNull(result);
        assertEquals("admin", result.getUsername());
    }

    @Test
    void testGetUserByIdNotFound() {

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> userService.getUserById(1L));
    }

    @Test
    void testGetAllUsers() {

        when(userRepository.findAll())
                .thenReturn(Collections.singletonList(user));

        when(userMapper.toResponseDTOList(anyList()))
                .thenReturn(Collections.singletonList(responseDTO));

        assertEquals(1, userService.getAllUsers().size());

        verify(userRepository).findAll();
    }

    @Test
    void testUpdateUserSuccess() {

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByUsername("admin")).thenReturn(false);
        when(userRepository.existsByEmail("admin@erasm.com")).thenReturn(false);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(userRepository.existsByEmployee(employee)).thenReturn(false);
        when(passwordEncoder.encode("admin123")).thenReturn("encodedPassword");
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toResponseDTO(user)).thenReturn(responseDTO);

        UserResponseDTO result = userService.updateUser(1L, requestDTO);

        assertNotNull(result);

        verify(userRepository).save(user);
    }

    @Test
    void testDeleteUserSuccess() {

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.deleteUser(1L);

        verify(userRepository).delete(user);
    }

    @Test
    void testChangePasswordSuccess() {

        ChangePasswordRequestDTO dto = new ChangePasswordRequestDTO();

        dto.setCurrentPassword("admin123");
        dto.setNewPassword("newPassword");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "admin123",
                "encodedPassword")).thenReturn(true);

        when(passwordEncoder.matches(
                "newPassword",
                "encodedPassword")).thenReturn(false);

        when(passwordEncoder.encode("newPassword"))
                .thenReturn("newEncodedPassword");

        userService.changePassword(1L, dto);

        verify(userRepository).save(user);

        verify(auditLogService).recordAction(
                any(),
                any(),
                anyString(),
                anyLong(),
                anyString());
    }

}