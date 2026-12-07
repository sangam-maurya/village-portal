package com.example.main.serviceTest;

import com.example.main.Excepction.ResourceNotFound;
import com.example.main.entity.Notification;
import com.example.main.entity.VillageUserSignup;
import com.example.main.payload.NotificationDto;
import com.example.main.reposetry.NotificationRepository;
import com.example.main.reposetry.VillageUserSignupRepository;
import com.example.main.service.NotificationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private VillageUserSignupRepository userRepository;

    @Mock
    private ModelMapper mapper;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    private VillageUserSignup getUser(String username) {
        VillageUserSignup user = mock(VillageUserSignup.class);
        when(userRepository.findByUsername(username))
                .thenReturn(Optional.of(user));
        return user;
    }

    @Test
    void getMyNotifications_Success() {
        String username = "sangam";
        VillageUserSignup user = getUser(username);

        Notification notification1 = mock(Notification.class);
        Notification notification2 = mock(Notification.class);
        NotificationDto dto1 = mock(NotificationDto.class);
        NotificationDto dto2 = mock(NotificationDto.class);

        when(notificationRepository.findByUserOrderByCreatedAtDesc(user))
                .thenReturn(Arrays.asList(notification1, notification2));
        when(mapper.map(notification1, NotificationDto.class)).thenReturn(dto1);
        when(mapper.map(notification2, NotificationDto.class)).thenReturn(dto2);

        var result = notificationService.getMyNotifications(username);

        assertEquals(2, result.size());
        assertSame(dto1, result.get(0));
        assertSame(dto2, result.get(1));

        verify(notificationRepository).findByUserOrderByCreatedAtDesc(user);
    }

    @Test
    void getMyNotifications_EmptyList() {
        String username = "sangam";
        VillageUserSignup user = getUser(username);

        when(notificationRepository.findByUserOrderByCreatedAtDesc(user))
                .thenReturn(Collections.emptyList());

        var result = notificationService.getMyNotifications(username);

        assertTrue(result.isEmpty());
        verify(notificationRepository).findByUserOrderByCreatedAtDesc(user);
    }

    @Test
    void getMyNotifications_UserNotFound() {
        String username = "unknown";

        when(userRepository.findByUsername(username))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFound.class,
                () -> notificationService.getMyNotifications(username)
        );

        verifyNoInteractions(notificationRepository, mapper);
    }

    @Test
    void getUnreadCount_Success() {
        String username = "sangam";
        VillageUserSignup user = getUser(username);

        when(notificationRepository.countByUserAndReadFalse(user))
                .thenReturn(5L);

        long result = notificationService.getUnreadCount(username);

        assertEquals(5L, result);
        verify(notificationRepository).countByUserAndReadFalse(user);
    }

    @Test
    void getUnreadCount_UserNotFound() {
        String username = "unknown";

        when(userRepository.findByUsername(username))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFound.class,
                () -> notificationService.getUnreadCount(username)
        );

        verifyNoInteractions(notificationRepository);
    }

    @Test
    void markAsRead_Success() {
        String username = "sangam";
        Long notificationId = 1L;

        VillageUserSignup user = getUser(username);
        Notification notification = mock(Notification.class);
        NotificationDto dto = mock(NotificationDto.class);

        when(user.getId()).thenReturn(10L);
        when(notification.getUser()).thenReturn(user);
        when(notificationRepository.findById(notificationId))
                .thenReturn(Optional.of(notification));
        when(notificationRepository.save(notification))
                .thenReturn(notification);
        when(mapper.map(notification, NotificationDto.class))
                .thenReturn(dto);

        NotificationDto result =
                notificationService.markAsRead(notificationId, username);

        assertSame(dto, result);
        verify(notification).setRead(true);
        verify(notificationRepository).save(notification);
    }

    @Test
    void markAsRead_NotificationNotFound() {
        String username = "sangam";
        Long notificationId = 1L;

        getUser(username);

        when(notificationRepository.findById(notificationId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFound.class,
                () -> notificationService.markAsRead(notificationId, username)
        );

        verify(notificationRepository, never()).save(any());
        verifyNoInteractions(mapper);
    }

    @Test
    void markAsRead_UnauthorizedUser() {
        String username = "sangam";
        Long notificationId = 1L;

        VillageUserSignup loggedInUser = getUser(username);
        VillageUserSignup notificationOwner = mock(VillageUserSignup.class);
        Notification notification = mock(Notification.class);

        when(loggedInUser.getId()).thenReturn(10L);
        when(notificationOwner.getId()).thenReturn(20L);
        when(notification.getUser()).thenReturn(notificationOwner);
        when(notificationRepository.findById(notificationId))
                .thenReturn(Optional.of(notification));

        assertThrows(
                ResourceNotFound.class,
                () -> notificationService.markAsRead(notificationId, username)
        );

        verify(notificationRepository, never()).save(any());
        verifyNoInteractions(mapper);
    }

    @Test
    void markAllAsRead_Success() {
        String username = "sangam";
        VillageUserSignup user = getUser(username);

        Notification notification1 = mock(Notification.class);
        Notification notification2 = mock(Notification.class);

        when(notificationRepository.findByUserAndReadFalse(user))
                .thenReturn(Arrays.asList(notification1, notification2));

        assertDoesNotThrow(
                () -> notificationService.markAllAsRead(username)
        );

        verify(notification1).setRead(true);
        verify(notification2).setRead(true);
        verify(notificationRepository).saveAll(
                Arrays.asList(notification1, notification2)
        );
    }

    @Test
    void markAllAsRead_EmptyNotifications() {
        String username = "sangam";
        VillageUserSignup user = getUser(username);

        when(notificationRepository.findByUserAndReadFalse(user))
                .thenReturn(Collections.emptyList());

        assertDoesNotThrow(
                () -> notificationService.markAllAsRead(username)
        );

        verify(notificationRepository).saveAll(Collections.emptyList());
    }

    @Test
    void markAllAsRead_UserNotFound() {
        String username = "unknown";

        when(userRepository.findByUsername(username))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFound.class,
                () -> notificationService.markAllAsRead(username)
        );

        verifyNoInteractions(notificationRepository);
    }
}
