package com.erasm.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Collections;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.erasm.dto.request.RoleRequestDTO;
import com.erasm.dto.response.RoleResponseDTO;
import com.erasm.entity.Role;
import com.erasm.enums.RoleType;
import com.erasm.exception.RoleNotFoundException;
import com.erasm.mapper.RoleMapper;
import com.erasm.repository.RoleRepository;

@ExtendWith(MockitoExtension.class)
class RoleServiceTest {

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private RoleMapper roleMapper;

    @InjectMocks
    private RoleService roleService;

    private Role role;
    private RoleRequestDTO requestDTO;
    private RoleResponseDTO responseDTO;

    @BeforeEach
    void setUp() {

        role = new Role();
        role.setRoleName(RoleType.ADMIN);

        requestDTO = new RoleRequestDTO();
        requestDTO.setRoleName(RoleType.ADMIN);

        responseDTO = new RoleResponseDTO();
        responseDTO.setRoleName(RoleType.ADMIN);
    }

    @Test
    void testCreateRoleSuccess() {

        when(roleRepository.existsByRoleName(RoleType.ADMIN))
                .thenReturn(false);

        when(roleMapper.toEntity(requestDTO))
                .thenReturn(role);

        when(roleRepository.save(role))
                .thenReturn(role);

        when(roleMapper.toResponseDTO(role))
                .thenReturn(responseDTO);

        RoleResponseDTO result = roleService.createRole(requestDTO);

        assertNotNull(result);
        assertEquals(RoleType.ADMIN, result.getRoleName());

        verify(roleRepository).save(role);
    }

    @Test
    void testCreateRoleDuplicate() {

        when(roleRepository.existsByRoleName(RoleType.ADMIN))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> roleService.createRole(requestDTO));

        verify(roleRepository, never()).save(any(Role.class));
    }

    @Test
    void testGetRoleByIdSuccess() {

        when(roleRepository.findById(1L))
                .thenReturn(Optional.of(role));

        when(roleMapper.toResponseDTO(role))
                .thenReturn(responseDTO);

        RoleResponseDTO result = roleService.getRoleById(1L);

        assertNotNull(result);
        assertEquals(RoleType.ADMIN, result.getRoleName());
    }

    @Test
    void testGetRoleByIdNotFound() {

        when(roleRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                RoleNotFoundException.class,
                () -> roleService.getRoleById(1L));
    }

    @Test
    void testGetAllRoles() {

        when(roleRepository.findAll())
                .thenReturn(Collections.singletonList(role));

        when(roleMapper.toResponseDTOList(anyList()))
                .thenReturn(Collections.singletonList(responseDTO));

        assertEquals(1, roleService.getAllRoles().size());

        verify(roleRepository).findAll();
    }

    @Test
    void testUpdateRoleSuccess() {

        when(roleRepository.findById(1L))
                .thenReturn(Optional.of(role));

        when(roleRepository.existsByRoleName(RoleType.ADMIN))
                .thenReturn(false);

        when(roleRepository.save(role))
                .thenReturn(role);

        when(roleMapper.toResponseDTO(role))
                .thenReturn(responseDTO);

        RoleResponseDTO result =
                roleService.updateRole(1L, requestDTO);

        assertNotNull(result);

        verify(roleRepository).save(role);
    }

    @Test
    void testDeleteRoleSuccess() {

        when(roleRepository.findById(1L))
                .thenReturn(Optional.of(role));

        roleService.deleteRole(1L);

        verify(roleRepository).delete(role);
    }
}