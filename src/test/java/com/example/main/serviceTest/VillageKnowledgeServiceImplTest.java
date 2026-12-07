package com.example.main.serviceTest;

import com.example.main.entity.VillageKnowledge;
import com.example.main.reposetry.VillageKnowledgeRepository;
import com.example.main.service.VillageKnowledgeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VillageKnowledgeServiceImplTest {

    @Mock
    private VillageKnowledgeRepository repository;

    @InjectMocks
    private VillageKnowledgeServiceImpl service;

    private VillageKnowledge knowledge;

    @BeforeEach
    void setUp() {
        knowledge = new VillageKnowledge();
        knowledge.setTitle("Village Education");
        knowledge.setCategory("Education");
        knowledge.setContent("Education information");
        knowledge.setKeywords("school, education");
        knowledge.setSource("Village Office");
        knowledge.setActive(true);
    }

    @Test
    void saveKnowledge_Success() {

        when(repository.save(knowledge)).thenReturn(knowledge);

        VillageKnowledge result = service.saveKnowledge(knowledge);

        assertNotNull(result);
        assertEquals("Village Education", result.getTitle());

        verify(repository).save(knowledge);
    }

    @Test
    void getAllKnowledge_Success() {

        when(repository.findAll()).thenReturn(List.of(knowledge));

        List<VillageKnowledge> result = service.getAllKnowledge();

        assertEquals(1, result.size());
        verify(repository).findAll();
    }

    @Test
    void getAllKnowledge_EmptyList() {

        when(repository.findAll()).thenReturn(List.of());

        List<VillageKnowledge> result = service.getAllKnowledge();

        assertTrue(result.isEmpty());
    }

    @Test
    void getKnowledgeById_Success() {

        Long id = 1L;

        when(repository.findById(id))
                .thenReturn(Optional.of(knowledge));

        Optional<VillageKnowledge> result =
                service.getKnowledgeById(id);

        assertTrue(result.isPresent());
        assertEquals("Village Education", result.get().getTitle());
    }

    @Test
    void getKnowledgeById_NotFound() {

        Long id = 100L;

        when(repository.findById(id))
                .thenReturn(Optional.empty());

        Optional<VillageKnowledge> result =
                service.getKnowledgeById(id);

        assertTrue(result.isEmpty());
    }

    @Test
    void getActiveKnowledge_Success() {

        when(repository.findByActiveTrue())
                .thenReturn(List.of(knowledge));

        List<VillageKnowledge> result =
                service.getActiveKnowledge();

        assertEquals(1, result.size());
        verify(repository).findByActiveTrue();
    }

    @Test
    void getKnowledgeByCategory_Success() {

        String category = "Education";

        when(repository.findByCategoryIgnoreCaseAndActiveTrue(category))
                .thenReturn(List.of(knowledge));

        List<VillageKnowledge> result =
                service.getKnowledgeByCategory(category);

        assertEquals(1, result.size());

        verify(repository)
                .findByCategoryIgnoreCaseAndActiveTrue(category);
    }

    @Test
    void searchByTitle_Success() {

        String title = "Village";

        when(repository.findByTitleContainingIgnoreCaseAndActiveTrue(title))
                .thenReturn(List.of(knowledge));

        List<VillageKnowledge> result =
                service.searchByTitle(title);

        assertEquals(1, result.size());
    }

    @Test
    void updateKnowledge_Success() {

        Long id = 1L;

        VillageKnowledge updatedKnowledge = new VillageKnowledge();
        updatedKnowledge.setTitle("Updated Education");
        updatedKnowledge.setCategory("Education");
        updatedKnowledge.setContent("Updated content");
        updatedKnowledge.setKeywords("updated, school");
        updatedKnowledge.setSource("Updated Source");
        updatedKnowledge.setActive(false);

        when(repository.findById(id))
                .thenReturn(Optional.of(knowledge));

        when(repository.save(knowledge))
                .thenReturn(knowledge);

        VillageKnowledge result =
                service.updateKnowledge(id, updatedKnowledge);

        assertNotNull(result);
        assertEquals("Updated Education", result.getTitle());
        assertEquals("Updated content", result.getContent());
        assertFalse(result.isActive());

        verify(repository).save(knowledge);
    }

    @Test
    void updateKnowledge_NotFound() {

        Long id = 100L;

        when(repository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                service.updateKnowledge(id, knowledge));

        verify(repository, never()).save(any());
    }

    @Test
    void deleteKnowledge_Success() {

        Long id = 1L;

        when(repository.existsById(id)).thenReturn(true);

        assertDoesNotThrow(() -> service.deleteKnowledge(id));

        verify(repository).deleteById(id);
    }

    @Test
    void deleteKnowledge_NotFound() {

        Long id = 100L;

        when(repository.existsById(id)).thenReturn(false);

        assertThrows(RuntimeException.class, () ->
                service.deleteKnowledge(id));

        verify(repository, never()).deleteById(anyLong());
    }

    @Test
    void searchRelevantKnowledge_Success() {

        String keyword = "  education  ";

        when(repository.searchRelevantKnowledge(
                "education", PageRequest.of(0, 5)))
                .thenReturn(List.of(knowledge));

        List<VillageKnowledge> result =
                service.searchRelevantKnowledge(keyword);

        assertEquals(1, result.size());

        verify(repository).searchRelevantKnowledge(
                "education", PageRequest.of(0, 5));
    }

    @Test
    void searchRelevantKnowledge_NullKeyword() {

        List<VillageKnowledge> result =
                service.searchRelevantKnowledge(null);

        assertTrue(result.isEmpty());

        verify(repository, never())
                .searchRelevantKnowledge(anyString(), any());
    }

    @Test
    void searchRelevantKnowledge_BlankKeyword() {

        List<VillageKnowledge> result =
                service.searchRelevantKnowledge("   ");

        assertTrue(result.isEmpty());

        verify(repository, never())
                .searchRelevantKnowledge(anyString(), any());
    }
}
