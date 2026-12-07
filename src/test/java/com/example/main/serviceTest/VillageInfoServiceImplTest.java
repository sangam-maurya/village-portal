package com.example.main.serviceTest;

import com.example.main.Excepction.ResourceNotFound;
import com.example.main.entity.VillageInfo;
import com.example.main.reposetry.VillageInfoRepository;
import com.example.main.service.VillageInfoServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VillageInfoServiceImplTest {

    @Mock
    private VillageInfoRepository repository;

    @InjectMocks
    private VillageInfoServiceImpl service;

    @Test
    void createVillageInfo_Success() {
        VillageInfo villageInfo = new VillageInfo();

        when(repository.save(villageInfo)).thenReturn(villageInfo);

        VillageInfo result = service.createVillageInfo(villageInfo);

        assertNotNull(result);
        assertSame(villageInfo, result);
        verify(repository).save(villageInfo);
    }

    @Test
    void getAllVillageInfo_Success() {
        VillageInfo info1 = new VillageInfo();
        VillageInfo info2 = new VillageInfo();

        when(repository.findAll()).thenReturn(Arrays.asList(info1, info2));

        var result = service.getAllVillageInfo();

        assertEquals(2, result.size());
        verify(repository).findAll();
    }

    @Test
    void getAllVillageInfo_EmptyList() {
        when(repository.findAll()).thenReturn(Collections.emptyList());

        var result = service.getAllVillageInfo();

        assertTrue(result.isEmpty());
        verify(repository).findAll();
    }

    @Test
    void updateVillageInfo_Success() {
        long id = 1L;
        VillageInfo existingInfo = new VillageInfo();
        VillageInfo updatedInfo = new VillageInfo();

        when(repository.findById(id)).thenReturn(Optional.of(existingInfo));
        when(repository.save(existingInfo)).thenReturn(existingInfo);

        VillageInfo result = service.updateVillageInfo(updatedInfo, id);

        assertNotNull(result);
        assertSame(existingInfo, result);

        verify(repository).findById(id);
        verify(repository).save(existingInfo);
    }

    @Test
    void updateVillageInfo_NotFound() {
        long id = 1L;
        VillageInfo updatedInfo = new VillageInfo();

        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFound.class,
                () -> service.updateVillageInfo(updatedInfo, id)
        );

        verify(repository).findById(id);
        verify(repository, never()).save(any());
    }

    @Test
    void deleteVillageInfo_Success() {
        long id = 1L;
        VillageInfo villageInfo = new VillageInfo();

        when(repository.findById(id)).thenReturn(Optional.of(villageInfo));

        assertDoesNotThrow(() -> service.deleteVillageInfo(id));

        verify(repository).findById(id);
        verify(repository).delete(villageInfo);
    }

    @Test
    void deleteVillageInfo_NotFound() {
        long id = 1L;

        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFound.class,
                () -> service.deleteVillageInfo(id)
        );

        verify(repository).findById(id);
        verify(repository, never()).delete(any(VillageInfo.class));
    }
}
