package com.example.main.controllerTest;

import com.example.main.controller.VillageProjectServiceController;
import com.example.main.payload.VillageProjectDto;
import com.example.main.service.Interface.VillageProjectService;
import com.example.main.Excepction.ResourceNotFound;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VillageProjectServiceControllerTest {

    @Mock
    private VillageProjectService villageProjectService;

    @InjectMocks
    private VillageProjectServiceController controller;

    private VillageProjectDto villageProjectDto;

    @BeforeEach
    void setUp() {
        villageProjectDto = new VillageProjectDto();
    }

    @Test
    void createAboutVillage_Success() {

        when(villageProjectService.createVillageProject(villageProjectDto))
                .thenReturn(villageProjectDto);

        ResponseEntity<VillageProjectDto> response =
                controller.createAboutVillage(villageProjectDto);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());

        verify(villageProjectService).createVillageProject(villageProjectDto);
    }

    @Test
    void getAboutVillage_Success() {

        List<VillageProjectDto> projects =
                List.of(villageProjectDto);

        when(villageProjectService.getAllVillageProjects())
                .thenReturn(projects);

        ResponseEntity<List<VillageProjectDto>> response =
                controller.getAboutVillage();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());

        verify(villageProjectService).getAllVillageProjects();
    }

    @Test
    void getAboutVillage_EmptyList() {

        when(villageProjectService.getAllVillageProjects())
                .thenReturn(List.of());

        ResponseEntity<List<VillageProjectDto>> response =
                controller.getAboutVillage();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void getAboutVillageById_Success() {

        long id = 1L;

        when(villageProjectService.getVillageProjectById(id))
                .thenReturn(villageProjectDto);

        ResponseEntity<VillageProjectDto> response =
                controller.getAboutVillageById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        verify(villageProjectService).getVillageProjectById(id);
    }

    @Test
    void getAboutVillageById_NotFound() {

        long id = 100L;

        when(villageProjectService.getVillageProjectById(id))
                .thenThrow(new ResourceNotFound("Village project not found"));

        assertThrows(ResourceNotFound.class, () ->
                controller.getAboutVillageById(id));
    }

    @Test
    void updateAboutVillage_Success() {

        long id = 1L;

        when(villageProjectService.updateVillageProject(villageProjectDto, id))
                .thenReturn(villageProjectDto);

        ResponseEntity<VillageProjectDto> response =
                controller.updateAboutVillage(id, villageProjectDto);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        verify(villageProjectService)
                .updateVillageProject(villageProjectDto, id);
    }

    @Test
    void updateAboutVillage_NotFound() {

        long id = 100L;

        when(villageProjectService.updateVillageProject(villageProjectDto, id))
                .thenThrow(new ResourceNotFound("Village project not found"));

        assertThrows(ResourceNotFound.class, () ->
                controller.updateAboutVillage(id, villageProjectDto));
    }

    @Test
    void deleteAboutVillage_Success() {

        long id = 1L;

        doNothing().when(villageProjectService)
                .deleteVillageProject(id);

        ResponseEntity<String> response =
                controller.deleteAboutVillage(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("item deleted", response.getBody());

        verify(villageProjectService).deleteVillageProject(id);
    }

    @Test
    void deleteAboutVillage_NotFound() {

        long id = 100L;

        doThrow(new ResourceNotFound("Village project not found"))
                .when(villageProjectService).deleteVillageProject(id);

        assertThrows(ResourceNotFound.class, () ->
                controller.deleteAboutVillage(id));
    }
}
