
package com.example.main.controllerTest;

import com.example.main.Excepction.ResourceNotFound;
import com.example.main.controller.VillageProblemController;
import com.example.main.payload.VillageProblemDto;
import com.example.main.payload.VillageProblemUpdateDto;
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
    private VillageProblemUpdateDto villageProblemUpdateDto;

    @BeforeEach
    void setUp() {

        villageProblemDto = new VillageProblemDto();
        villageProblemDto.setId(1L);
        villageProblemDto.setTitle("Road Repair");
        villageProblemDto.setDescription("Road condition is very poor");
        villageProblemDto.setCategory("Road");
        villageProblemDto.setLocation("Village Main Road");
        villageProblemDto.setPriority("HIGH");
        villageProblemDto.setStatus("PENDING");
        villageProblemDto.setReportedBy("testuser");

        villageProblemUpdateDto = new VillageProblemUpdateDto();
        villageProblemUpdateDto.setTitle("Updated Road Repair");
        villageProblemUpdateDto.setPriority("HIGH");
    }

    // CREATE PROBLEM

    @Test
    void createProblem_Success() {

        when(villageProblemService.createVillageProblem(villageProblemDto))
                .thenReturn(villageProblemDto);

        ResponseEntity<VillageProblemDto> response =
                controller.createProblem(villageProblemDto);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Road Repair", response.getBody().getTitle());

        verify(villageProblemService)
                .createVillageProblem(villageProblemDto);
    }

    // GET ALL PROBLEMS

    @Test
    void getAllProblems_Success() {

        when(villageProblemService.getAllVillageProblems())
                .thenReturn(List.of(villageProblemDto));

        ResponseEntity<List<VillageProblemDto>> response =
                controller.getAllProblems();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());

        verify(villageProblemService).getAllVillageProblems();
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

    // GET PROBLEM BY ID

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

        verify(villageProblemService)
                .getVillageProblemById(id, username);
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

    // UPDATE PROBLEM - PARTIAL UPDATE

    @Test
    void updateProblem_Success() {

        long id = 1L;

        when(villageProblemService.updateVillageProblem(
                villageProblemUpdateDto, id))
                .thenReturn(villageProblemDto);

        ResponseEntity<VillageProblemDto> response =
                controller.updateProblem(id, villageProblemUpdateDto);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        verify(villageProblemService)
                .updateVillageProblem(villageProblemUpdateDto, id);
    }

    @Test
    void updateProblem_NotFound() {

        long id = 100L;

        when(villageProblemService.updateVillageProblem(
                villageProblemUpdateDto, id))
                .thenThrow(new ResourceNotFound("Problem not found"));

        assertThrows(ResourceNotFound.class, () ->
                controller.updateProblem(id, villageProblemUpdateDto));
    }

    // DELETE PROBLEM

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
                .when(villageProblemService)
                .deleteVillageProblem(id);

        assertThrows(ResourceNotFound.class, () ->
                controller.deleteProblem(id));
    }

    // GET MY PROBLEMS

    @Test
    void getMyProblems_Success() {

        String username = "testuser";

        when(authentication.getName()).thenReturn(username);

        when(villageProblemService.getMyVillageProblems(username))
                .thenReturn(List.of(villageProblemDto));

        ResponseEntity<List<VillageProblemDto>> response =
                controller.getMyProblems(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());

        verify(villageProblemService)
                .getMyVillageProblems(username);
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
