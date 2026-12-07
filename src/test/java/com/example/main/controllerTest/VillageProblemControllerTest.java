package com.example.main.controllerTest;

import com.example.main.Excepction.ResourceNotFound;
import com.example.main.controller.VillageProblemController;
import com.example.main.payload.VillageProblemDto;
import com.example.main.service.VillageProblemServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VillageProblemControllerTest {

    @Mock
    private VillageProblemServiceImpl villageProblemService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private VillageProblemController controller;

    private VillageProblemDto villageProblemDto;

    @BeforeEach
    void setUp() {
        villageProblemDto = new VillageProblemDto();
    }

    @Test
    void createProblem_Success() {

        when(villageProblemService.createVillageProblem(villageProblemDto))
                .thenReturn(villageProblemDto);

        ResponseEntity<VillageProblemDto> response =
                controller.createProblem(villageProblemDto);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());

        verify(villageProblemService).createVillageProblem(villageProblemDto);
    }

    @Test
    void getAllProblems_Success() {

        when(villageProblemService.getAllVillageProblems())
                .thenReturn(List.of(villageProblemDto));

        ResponseEntity<List<VillageProblemDto>> response =
                controller.getAllProblems();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getAllProblems_EmptyList() {

        when(villageProblemService.getAllVillageProblems())
                .thenReturn(List.of());

        ResponseEntity<List<VillageProblemDto>> response =
                controller.getAllProblems();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void getProblemById_Success() {

        long id = 1L;
        String username = "testuser";

        when(authentication.getName()).thenReturn(username);

        when(villageProblemService.getVillageProblemById(id, username))
                .thenReturn(villageProblemDto);

        ResponseEntity<VillageProblemDto> response =
                controller.getProblemById(id, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        verify(villageProblemService).getVillageProblemById(id, username);
    }

    @Test
    void getProblemById_NotFound() {

        long id = 100L;
        String username = "testuser";

        when(authentication.getName()).thenReturn(username);

        when(villageProblemService.getVillageProblemById(id, username))
                .thenThrow(new ResourceNotFound("Problem not found"));

        assertThrows(ResourceNotFound.class, () ->
                controller.getProblemById(id, authentication));
    }

    @Test
    void updateProblem_Success() {

        long id = 1L;

        when(villageProblemService.updateVillageProblem(villageProblemDto, id))
                .thenReturn(villageProblemDto);

        ResponseEntity<VillageProblemDto> response =
                controller.updateProblem(id, villageProblemDto);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        verify(villageProblemService)
                .updateVillageProblem(villageProblemDto, id);
    }

    @Test
    void updateProblem_NotFound() {

        long id = 100L;

        when(villageProblemService.updateVillageProblem(villageProblemDto, id))
                .thenThrow(new ResourceNotFound("Problem not found"));

        assertThrows(ResourceNotFound.class, () ->
                controller.updateProblem(id, villageProblemDto));
    }

    @Test
    void deleteProblem_Success() {

        long id = 1L;

        doNothing().when(villageProblemService)
                .deleteVillageProblem(id);

        ResponseEntity<String> response =
                controller.deleteProblem(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Problem deleted successfully", response.getBody());

        verify(villageProblemService).deleteVillageProblem(id);
    }

    @Test
    void deleteProblem_NotFound() {

        long id = 100L;

        doThrow(new ResourceNotFound("Problem not found"))
                .when(villageProblemService).deleteVillageProblem(id);

        assertThrows(ResourceNotFound.class, () ->
                controller.deleteProblem(id));
    }

    @Test
    void getMyProblems_Success() {

        String username = "testuser";

        when(authentication.getName()).thenReturn(username);

        when(villageProblemService.getMyVillageProblems(username))
                .thenReturn(List.of(villageProblemDto));

        ResponseEntity<List<VillageProblemDto>> response =
                controller.getMyProblems(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());

        verify(villageProblemService).getMyVillageProblems(username);
    }

    @Test
    void getMyProblems_EmptyList() {

        String username = "testuser";

        when(authentication.getName()).thenReturn(username);

        when(villageProblemService.getMyVillageProblems(username))
                .thenReturn(List.of());

        ResponseEntity<List<VillageProblemDto>> response =
                controller.getMyProblems(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
    }
}
