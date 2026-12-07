package com.example.main.controllerTest;

import com.example.main.controller.VillageInfoController;
import com.example.main.entity.VillageInfo;
import com.example.main.service.Interface.VillageInfoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VillageInfoControllerTest {

    @Mock
    private VillageInfoService service;

    @InjectMocks
    private VillageInfoController controller;

    @Test
    void createVillageInfo_Success() {
        VillageInfo villageInfo = new VillageInfo();

        when(service.createVillageInfo(villageInfo))
                .thenReturn(villageInfo);

        ResponseEntity<VillageInfo> response =
                controller.createVillageInfo(villageInfo);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(villageInfo, response.getBody());

        verify(service).createVillageInfo(villageInfo);
    }

    @Test
    void getAllVillageInfo_Success() {
        List<VillageInfo> villageInfos = Arrays.asList(
                new VillageInfo(),
                new VillageInfo()
        );

        when(service.getAllVillageInfo()).thenReturn(villageInfos);

        ResponseEntity<List<VillageInfo>> response =
                controller.getAllVillageInfo(null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());

        verify(service).getAllVillageInfo();
    }

    @Test
    void getAllVillageInfo_EmptyList() {
        when(service.getAllVillageInfo())
                .thenReturn(Collections.emptyList());

        ResponseEntity<List<VillageInfo>> response =
                controller.getAllVillageInfo(null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());

        verify(service).getAllVillageInfo();
    }

    @Test
    void updateVillageInfo_Success() {
        long id = 1L;
        VillageInfo villageInfo = new VillageInfo();

        when(service.updateVillageInfo(villageInfo, id))
                .thenReturn(villageInfo);

        ResponseEntity<VillageInfo> response =
                controller.updateVillageInfo(villageInfo, id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(villageInfo, response.getBody());

        verify(service).updateVillageInfo(villageInfo, id);
    }

    @Test
    void deleteVillageInfo_Success() {
        long id = 1L;

        doNothing().when(service).deleteVillageInfo(id);

        ResponseEntity<String> response =
                controller.deleteVillageInfo(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Deleted id 1", response.getBody());

        verify(service).deleteVillageInfo(id);
    }
}
