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

import com.erasm.dto.request.SkillRequestDTO;
import com.erasm.dto.response.SkillResponseDTO;
import com.erasm.entity.Skill;
import com.erasm.exception.SkillNotFoundException;
import com.erasm.mapper.SkillMapper;
import com.erasm.repository.SkillRepository;

@ExtendWith(MockitoExtension.class)
class SkillServiceTest {

    @Mock
    private SkillRepository skillRepository;

    @Mock
    private SkillMapper skillMapper;

    @InjectMocks
    private SkillService skillService;

    private Skill skill;
    private SkillRequestDTO requestDTO;
    private SkillResponseDTO responseDTO;

    @BeforeEach
    void setUp() {

        skill = new Skill();
        skill.setSkillName("Java");

        requestDTO = new SkillRequestDTO();
        requestDTO.setSkillName("Java");

        responseDTO = new SkillResponseDTO();
        responseDTO.setSkillName("Java");
    }

    @Test
    void testCreateSkillSuccess() {

        when(skillRepository.existsBySkillName("Java"))
                .thenReturn(false);

        when(skillMapper.toEntity(requestDTO))
                .thenReturn(skill);

        when(skillRepository.save(skill))
                .thenReturn(skill);

        when(skillMapper.toResponseDTO(skill))
                .thenReturn(responseDTO);

        SkillResponseDTO result = skillService.createSkill(requestDTO);

        assertNotNull(result);
        assertEquals("Java", result.getSkillName());

        verify(skillRepository).save(skill);
    }

    @Test
    void testCreateSkillDuplicate() {

        when(skillRepository.existsBySkillName("Java"))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> skillService.createSkill(requestDTO));

        verify(skillRepository, never()).save(any());
    }

    @Test
    void testGetSkillByIdSuccess() {

        when(skillRepository.findById(1L))
                .thenReturn(Optional.of(skill));

        when(skillMapper.toResponseDTO(skill))
                .thenReturn(responseDTO);

        SkillResponseDTO result =
                skillService.getSkillById(1L);

        assertNotNull(result);
        assertEquals("Java", result.getSkillName());
    }

    @Test
    void testGetSkillByIdNotFound() {

        when(skillRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                SkillNotFoundException.class,
                () -> skillService.getSkillById(1L));
    }

    @Test
    void testGetAllSkills() {

        when(skillRepository.findAll())
                .thenReturn(Collections.singletonList(skill));

        when(skillMapper.toResponseDTOList(anyList()))
                .thenReturn(Collections.singletonList(responseDTO));

        assertEquals(
                1,
                skillService.getAllSkill().size());

        verify(skillRepository).findAll();
    }

    @Test
    void testUpdateSkillSuccess() {

        when(skillRepository.findById(1L))
                .thenReturn(Optional.of(skill));

        when(skillRepository.existsBySkillName("Java"))
                .thenReturn(false);

        when(skillRepository.save(skill))
                .thenReturn(skill);

        when(skillMapper.toResponseDTO(skill))
                .thenReturn(responseDTO);

        SkillResponseDTO result =
                skillService.updateSkill(1L, requestDTO);

        assertNotNull(result);

        verify(skillRepository).save(skill);
    }

    @Test
    void testDeleteSkillSuccess() {

        when(skillRepository.findById(1L))
                .thenReturn(Optional.of(skill));

        skillService.deleteSkill(1L);

        verify(skillRepository).delete(skill);
    }
}