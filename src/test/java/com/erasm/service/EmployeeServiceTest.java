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
import org.springframework.test.util.ReflectionTestUtils;

import com.erasm.dto.request.EmployeeSkillRequestDTO;
import com.erasm.dto.response.EmployeeSkillResponseDTO;
import com.erasm.entity.Employee;
import com.erasm.entity.EmployeeSkill;
import com.erasm.entity.Skill;
import com.erasm.enums.SkillLevel;
import com.erasm.mapper.EmployeeSkillMapper;
import com.erasm.repository.EmployeeRepository;
import com.erasm.repository.EmployeeSkillRepository;
import com.erasm.repository.SkillRepository;

@ExtendWith(MockitoExtension.class)
class EmployeeSkillServiceTest {

    @Mock
    private EmployeeSkillRepository employeeSkillRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private SkillRepository skillRepository;

    @Mock
    private EmployeeSkillMapper employeeSkillMapper;

    @InjectMocks
    private EmployeeSkillService employeeSkillService;

    private Employee employee;
    private Skill skill;
    private EmployeeSkill employeeSkill;

    private EmployeeSkillRequestDTO requestDTO;
    private EmployeeSkillResponseDTO responseDTO;

    @BeforeEach
    void setUp() {

        employee = new Employee();
        ReflectionTestUtils.setField(employee, "id", 1L);

        skill = new Skill();
        ReflectionTestUtils.setField(skill, "id", 1L);
        skill.setSkillName("Java");

        employeeSkill = new EmployeeSkill();
        ReflectionTestUtils.setField(employeeSkill, "id", 1L);

        employeeSkill.setEmployee(employee);
        employeeSkill.setSkill(skill);
        employeeSkill.setSkillLevel(SkillLevel.EXPERT);
        employeeSkill.setYearsOfExperience(5.0);

        requestDTO = new EmployeeSkillRequestDTO();
        requestDTO.setEmployeeId(1L);
        requestDTO.setSkillId(1L);
        requestDTO.setSkillLevel(SkillLevel.EXPERT);
        requestDTO.setYearsOfExperience(5.0);

        responseDTO = new EmployeeSkillResponseDTO();
    }

    @Test
    void testCreateEmployeeSkillSuccess() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(skillRepository.findById(1L))
                .thenReturn(Optional.of(skill));

        when(employeeSkillRepository.existsByEmployeeAndSkill(employee, skill))
                .thenReturn(false);

        when(employeeSkillMapper.toEntity(requestDTO, employee, skill))
                .thenReturn(employeeSkill);

        when(employeeSkillRepository.save(employeeSkill))
                .thenReturn(employeeSkill);

        when(employeeSkillMapper.toResponseDTO(employeeSkill))
                .thenReturn(responseDTO);

        EmployeeSkillResponseDTO result =
                employeeSkillService.createEmployeeSkill(requestDTO);

        assertNotNull(result);

        verify(employeeSkillRepository).save(employeeSkill);
    }

    @Test
    void testCreateEmployeeSkillDuplicate() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(skillRepository.findById(1L))
                .thenReturn(Optional.of(skill));

        when(employeeSkillRepository.existsByEmployeeAndSkill(employee, skill))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> employeeSkillService.createEmployeeSkill(requestDTO));
    }

    @Test
    void testCreateEmployeeSkillNegativeExperience() {

        requestDTO.setYearsOfExperience(-1.0);

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(skillRepository.findById(1L))
                .thenReturn(Optional.of(skill));

        when(employeeSkillRepository.existsByEmployeeAndSkill(employee, skill))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> employeeSkillService.createEmployeeSkill(requestDTO));
    }

    @Test
    void testGetEmployeeSkillByIdSuccess() {

        when(employeeSkillRepository.findById(1L))
                .thenReturn(Optional.of(employeeSkill));

        when(employeeSkillMapper.toResponseDTO(employeeSkill))
                .thenReturn(responseDTO);

        assertNotNull(
                employeeSkillService.getEmployeeSkillById(1L));
    }

    @Test
    void testGetAllEmployeeSkills() {

        when(employeeSkillRepository.findAll())
                .thenReturn(Collections.singletonList(employeeSkill));

        when(employeeSkillMapper.toResponseDTOList(anyList()))
                .thenReturn(Collections.singletonList(responseDTO));

        assertEquals(
                1,
                employeeSkillService.getAllEmployeeSkills().size());
    }

    @Test
    void testUpdateEmployeeSkillSuccess() {

        when(employeeSkillRepository.findById(1L))
                .thenReturn(Optional.of(employeeSkill));

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(skillRepository.findById(1L))
                .thenReturn(Optional.of(skill));

        when(employeeSkillRepository.existsByEmployeeAndSkill(employee, skill))
                .thenReturn(false);

        when(employeeSkillRepository.save(employeeSkill))
                .thenReturn(employeeSkill);

        when(employeeSkillMapper.toResponseDTO(employeeSkill))
                .thenReturn(responseDTO);

        assertNotNull(
                employeeSkillService.updateEmployeeSkill(1L, requestDTO));

        verify(employeeSkillRepository).save(employeeSkill);
    }

    @Test
    void testDeleteEmployeeSkillSuccess() {

        when(employeeSkillRepository.findById(1L))
                .thenReturn(Optional.of(employeeSkill));

        employeeSkillService.deleteEmployeeSkill(1L);

        verify(employeeSkillRepository).delete(employeeSkill);
    }

    @Test
    void testGetSkillsByEmployee() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(employeeSkillRepository.findByEmployee(employee))
                .thenReturn(Collections.singletonList(employeeSkill));

        when(employeeSkillMapper.toResponseDTOList(anyList()))
                .thenReturn(Collections.singletonList(responseDTO));

        assertEquals(
                1,
                employeeSkillService.getSkillsByEmployee(1L).size());
    }

    @Test
    void testGetEmployeesBySkill() {

        when(skillRepository.findById(1L))
                .thenReturn(Optional.of(skill));

        when(employeeSkillRepository.findBySkill(skill))
                .thenReturn(Collections.singletonList(employeeSkill));

        when(employeeSkillMapper.toResponseDTOList(anyList()))
                .thenReturn(Collections.singletonList(responseDTO));

        assertEquals(
                1,
                employeeSkillService.getEmployeesBySkill(1L).size());
    }
}