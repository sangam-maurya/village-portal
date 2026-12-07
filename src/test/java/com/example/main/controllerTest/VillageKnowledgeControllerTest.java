package com.example.main.controllerTest;

import com.example.main.controller.VillageKnowledgeController;
import com.example.main.entity.VillageKnowledge;
import com.example.main.service.Interface.VillageKnowledgeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VillageKnowledgeControllerTest {

    @Mock
    private VillageKnowledgeService service;

    @InjectMocks
    private VillageKnowledgeController controller;

    private VillageKnowledge knowledge;

    @BeforeEach
    void setUp() {
        knowledge = new VillageKnowledge();
        knowledge.setTitle("Village Education");
        knowledge.setCategory("Education");
        knowledge.setContent("Education information");
        knowledge.setActive(true);
    }

    @Test
    void addKnowledge_Success() {

        when(service.saveKnowledge(knowledge))
                .thenReturn(knowledge);

        ResponseEntity<VillageKnowledge> response =
                controller.addKnowledge(knowledge);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Village Education", response.getBody().getTitle());

        verify(service).saveKnowledge(knowledge);
    }

    @Test
    void getAllKnowledge_Success() {

        when(service.getAllKnowledge())
                .thenReturn(List.of(knowledge));

        ResponseEntity<List<VillageKnowledge>> response =
                controller.getAllKnowledge();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getAllKnowledge_EmptyList() {

        when(service.getAllKnowledge())
                .thenReturn(List.of());

        ResponseEntity<List<VillageKnowledge>> response =
                controller.getAllKnowledge();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void getById_Success() {

        Long id = 1L;

        when(service.getKnowledgeById(id))
                .thenReturn(Optional.of(knowledge));

        ResponseEntity<VillageKnowledge> response =
                controller.getById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        verify(service).getKnowledgeById(id);
    }

    @Test
    void getById_NotFound() {

        Long id = 100L;

        when(service.getKnowledgeById(id))
                .thenReturn(Optional.empty());

        ResponseEntity<VillageKnowledge> response =
                controller.getById(id);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void getActiveKnowledge_Success() {

        when(service.getActiveKnowledge())
                .thenReturn(List.of(knowledge));

        ResponseEntity<List<VillageKnowledge>> response =
                controller.getActiveKnowledge();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getByCategory_Success() {

        String category = "Education";

        when(service.getKnowledgeByCategory(category))
                .thenReturn(List.of(knowledge));

        ResponseEntity<List<VillageKnowledge>> response =
                controller.getByCategory(category);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());

        verify(service).getKnowledgeByCategory(category);
    }

    @Test
    void searchByTitle_Success() {

        String title = "Village";

        when(service.searchByTitle(title))
                .thenReturn(List.of(knowledge));

        ResponseEntity<List<VillageKnowledge>> response =
                controller.searchByTitle(title);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());

        verify(service).searchByTitle(title);
    }

    @Test
    void updateKnowledge_Success() {

        Long id = 1L;

        when(service.updateKnowledge(id, knowledge))
                .thenReturn(knowledge);

        ResponseEntity<VillageKnowledge> response =
                controller.updateKnowledge(id, knowledge);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        verify(service).updateKnowledge(id, knowledge);
    }

    @Test
    void deleteKnowledge_Success() {

        Long id = 1L;

        doNothing().when(service).deleteKnowledge(id);

        ResponseEntity<Void> response =
                controller.deleteKnowledge(id);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());

        verify(service).deleteKnowledge(id);
    }
}
