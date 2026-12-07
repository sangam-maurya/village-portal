package com.example.main.serviceTest;

import com.example.main.Excepction.ResourceNotFound;
import com.example.main.entity.VillageProject;
import com.example.main.payload.VillageProjectDto;
import com.example.main.reposetry.VillageProjectRepository;
import com.example.main.service.VillageProjectServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VillageProjectServiceImplTest {

    @Mock
    private VillageProjectRepository villageProjectRepository;

    @Mock
    private ModelMapper mapper;

    @InjectMocks
    private VillageProjectServiceImpl villageProjectService;

    private VillageProject villageProject;
    private VillageProjectDto villageProjectDto;

    @BeforeEach
    void setUp() {
        villageProject = new VillageProject();
        villageProjectDto = new VillageProjectDto();
    }

    @Test
    void createVillageProject_Success() {

        when(mapper.map(villageProjectDto, VillageProject.class))
                .thenReturn(villageProject);

        when(villageProjectRepository.save(villageProject))
                .thenReturn(villageProject);

        when(mapper.map(villageProject, VillageProjectDto.class))
                .thenReturn(villageProjectDto);

        VillageProjectDto result =
                villageProjectService.createVillageProject(villageProjectDto);

        assertNotNull(result);

        verify(villageProjectRepository, times(1))
                .save(villageProject);
    }

    @Test
    void getAllVillageProjects_Success() {

        List<VillageProject> projects = List.of(villageProject);

        when(villageProjectRepository.findAll())
                .thenReturn(projects);

        when(mapper.map(villageProject, VillageProjectDto.class))
                .thenReturn(villageProjectDto);

        List<VillageProjectDto> result =
                villageProjectService.getAllVillageProjects();

        assertEquals(1, result.size());

        verify(villageProjectRepository, times(1)).findAll();
    }

    @Test
    void getAllVillageProjects_EmptyList() {

        when(villageProjectRepository.findAll())
                .thenReturn(List.of());

        List<VillageProjectDto> result =
                villageProjectService.getAllVillageProjects();

        assertTrue(result.isEmpty());
    }

    @Test
    void getVillageProjectById_Success() {

        long id = 1L;

        when(villageProjectRepository.findById(id))
                .thenReturn(Optional.of(villageProject));

        when(mapper.map(villageProject, VillageProjectDto.class))
                .thenReturn(villageProjectDto);

        VillageProjectDto result =
                villageProjectService.getVillageProjectById(id);

        assertNotNull(result);

        verify(villageProjectRepository).findById(id);
    }

    @Test
    void getVillageProjectById_NotFound() {

        long id = 100L;

        when(villageProjectRepository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFound.class, () ->
                villageProjectService.getVillageProjectById(id));
    }

    @Test
    void updateVillageProject_Success() {

        long id = 1L;

        villageProjectDto.setTitle("New Village Project");

        when(villageProjectRepository.findById(id))
                .thenReturn(Optional.of(villageProject));

        when(villageProjectRepository.save(villageProject))
                .thenReturn(villageProject);

        when(mapper.map(villageProject, VillageProjectDto.class))
                .thenReturn(villageProjectDto);

        VillageProjectDto result =
                villageProjectService.updateVillageProject(villageProjectDto, id);

        assertNotNull(result);
        assertEquals("New Village Project", villageProject.getTitle());

        verify(villageProjectRepository).save(villageProject);
    }

    @Test
    void updateVillageProject_NotFound() {

        long id = 100L;

        when(villageProjectRepository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFound.class, () ->
                villageProjectService.updateVillageProject(villageProjectDto, id));

        verify(villageProjectRepository, never()).save(any());
    }

    @Test
    void deleteVillageProject_Success() {

        long id = 1L;

        when(villageProjectRepository.findById(id))
                .thenReturn(Optional.of(villageProject));

        doNothing().when(villageProjectRepository)
                .delete(villageProject);

        assertDoesNotThrow(() ->
                villageProjectService.deleteVillageProject(id));

        verify(villageProjectRepository).delete(villageProject);
    }

    @Test
    void deleteVillageProject_NotFound() {

        long id = 100L;

        when(villageProjectRepository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFound.class, () ->
                villageProjectService.deleteVillageProject(id));

        verify(villageProjectRepository, never()).delete(any());
    }

    @Test
    void getProjectCount_Success() {

        when(villageProjectRepository.count()).thenReturn(5L);

        long result = villageProjectService.getProjectCount();

        assertEquals(5L, result);

        verify(villageProjectRepository).count();
    }
}
