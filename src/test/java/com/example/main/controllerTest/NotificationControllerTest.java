package com.example.main.controllerTest;

import com.example.main.controller.NotificationController;
import com.example.main.payload.NotificationDto;
import com.example.main.service.Interface.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationControllerTest {

    @Mock
    private NotificationService notificationService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private NotificationController notificationController;

    @Test
    void getMyNotifications_Success() {
        String username = "sangam";
        List<NotificationDto> notifications = Arrays.asList(
                mock(NotificationDto.class),
                mock(NotificationDto.class)
        );

        when(authentication.getName()).thenReturn(username);
        when(notificationService.getMyNotifications(username))
                .thenReturn(notifications);

        ResponseEntity<List<NotificationDto>> response =
                notificationController.getMyNotifications(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());

        verify(notificationService).getMyNotifications(username);
    }

    @Test
    void getMyNotifications_EmptyList() {
        String username = "sangam";

        when(authentication.getName()).thenReturn(username);
        when(notificationService.getMyNotifications(username))
                .thenReturn(Collections.emptyList());

        ResponseEntity<List<NotificationDto>> response =
                notificationController.getMyNotifications(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());

        verify(notificationService).getMyNotifications(username);
    }

    @Test
    void getUnreadCount_Success() {
        String username = "sangam";

        when(authentication.getName()).thenReturn(username);
        when(notificationService.getUnreadCount(username))
                .thenReturn(5L);

        ResponseEntity<Long> response =
                notificationController.getUnreadCount(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(5L, response.getBody());

        verify(notificationService).getUnreadCount(username);
    }

    @Test
    void markAsRead_Success() {
        String username = "sangam";
        Long notificationId = 1L;
        NotificationDto dto = mock(NotificationDto.class);

        when(authentication.getName()).thenReturn(username);
        when(notificationService.markAsRead(notificationId, username))
                .thenReturn(dto);

        ResponseEntity<NotificationDto> response =
                notificationController.markAsRead(
                        notificationId, authentication
                );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(dto, response.getBody());

        verify(notificationService).markAsRead(notificationId, username);
    }

    @Test
    void markAllAsRead_Success() {
        String username = "sangam";

        when(authentication.getName()).thenReturn(username);
        doNothing().when(notificationService).markAllAsRead(username);

        ResponseEntity<Void> response =
                notificationController.markAllAsRead(authentication);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());

        verify(notificationService).markAllAsRead(username);
    }
}
