package com.example.main.serviceTest;

import com.example.main.Excepction.ResourceNotFound;
import com.example.main.entity.VillageUserSignup;
import com.example.main.payload.VillageUserSignupDto;
import com.example.main.reposetry.VillageUserSignupRepository;
import com.example.main.service.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private VillageUserSignupRepository repository;

    @Mock
    private ModelMapper mapper;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void getMyData_Success() {
        String username = "sangam";
        VillageUserSignup user = new VillageUserSignup();
        VillageUserSignupDto dto = new VillageUserSignupDto();

        when(repository.findByUsername(username)).thenReturn(Optional.of(user));
        when(mapper.map(user, VillageUserSignupDto.class)).thenReturn(dto);

        VillageUserSignupDto result = userService.getMyData(username);

        assertNotNull(result);
        assertSame(dto, result);

        verify(repository).findByUsername(username);
        verify(mapper).map(user, VillageUserSignupDto.class);
    }

    @Test
    void getMyData_UserNotFound() {
        String username = "unknown";

        when(repository.findByUsername(username)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFound.class,
                () -> userService.getMyData(username)
        );

        verify(repository).findByUsername(username);
        verifyNoInteractions(mapper);
    }

    @Test
    void updateMyData_SuccessWithoutProfileImage() throws Exception {
        String username = "sangam";
        VillageUserSignup user = new VillageUserSignup();
        VillageUserSignupDto requestDto = new VillageUserSignupDto();
        VillageUserSignupDto responseDto = new VillageUserSignupDto();

        when(repository.findByUsername(username)).thenReturn(Optional.of(user));
        when(repository.save(user)).thenReturn(user);
        when(mapper.map(user, VillageUserSignupDto.class)).thenReturn(responseDto);

        VillageUserSignupDto result =
                userService.updateMyData(username, requestDto, null);

        assertNotNull(result);
        assertSame(responseDto, result);

        verify(repository).findByUsername(username);
        verify(repository).save(user);
        verify(mapper).map(user, VillageUserSignupDto.class);
    }

    @Test
    void updateMyData_SuccessWithProfileImage() throws Exception {
        String username = "sangam";
        VillageUserSignup user = new VillageUserSignup();
        VillageUserSignupDto requestDto = new VillageUserSignupDto();
        VillageUserSignupDto responseDto = new VillageUserSignupDto();

        MultipartFile image = new MockMultipartFile(
                "profileImage",
                "profile.jpg",
                "image/jpeg",
                "test-image".getBytes()
        );

        when(repository.findByUsername(username)).thenReturn(Optional.of(user));
        when(repository.save(user)).thenReturn(user);
        when(mapper.map(user, VillageUserSignupDto.class)).thenReturn(responseDto);

        VillageUserSignupDto result =
                userService.updateMyData(username, requestDto, image);

        assertNotNull(result);
        assertSame(responseDto, result);

        verify(repository).save(user);
        verify(mapper).map(user, VillageUserSignupDto.class);
    }

    @Test
    void updateMyData_UserNotFound() {
        String username = "unknown";
        VillageUserSignupDto dto = new VillageUserSignupDto();

        when(repository.findByUsername(username)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFound.class,
                () -> userService.updateMyData(username, dto, null)
        );

        verify(repository).findByUsername(username);
        verify(repository, never()).save(any());
        verifyNoInteractions(mapper);
    }

    @Test
    void deleteMyAccount_Success() {
        String username = "sangam";
        VillageUserSignup user = new VillageUserSignup();

        when(repository.findByUsername(username)).thenReturn(Optional.of(user));

        assertDoesNotThrow(() -> userService.deleteMyAccount(username));

        verify(repository).findByUsername(username);
        verify(repository).delete(user);
    }

    @Test
    void deleteMyAccount_UserNotFound() {
        String username = "unknown";

        when(repository.findByUsername(username)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFound.class,
                () -> userService.deleteMyAccount(username)
        );

        verify(repository).findByUsername(username);
        verify(repository, never()).delete(any(VillageUserSignup.class));
    }
}
