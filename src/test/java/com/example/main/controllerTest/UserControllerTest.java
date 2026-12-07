package com.example.main.controllerTest;

import com.example.main.controller.UserController;
import com.example.main.payload.VillageUserSignupDto;
import com.example.main.service.Interface.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private UserController userController;

    @Test
    void getMyData_Success() {
        String username = "sangam";
        VillageUserSignupDto dto = new VillageUserSignupDto();

        when(authentication.getName()).thenReturn(username);
        when(userService.getMyData(username)).thenReturn(dto);

        ResponseEntity<VillageUserSignupDto> response =
                userController.getMyData(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(dto, response.getBody());

        verify(userService).getMyData(username);
    }

    @Test
    void updateMyData_Success() throws Exception {
        String username = "sangam";
        String userJson = "{}";
        VillageUserSignupDto updatedDto = new VillageUserSignupDto();

        when(authentication.getName()).thenReturn(username);
        when(userService.updateMyData(
                eq(username),
                any(VillageUserSignupDto.class),
                isNull()
        )).thenReturn(updatedDto);

        ResponseEntity<?> response = userController.updateMyData(
                authentication,
                userJson,
                null
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("User Updated Successfully", response.getBody());

        verify(userService).updateMyData(
                eq(username),
                any(VillageUserSignupDto.class),
                isNull()
        );
    }

    @Test
    void updateMyData_SuccessWithProfileImage() throws Exception {
        String username = "sangam";
        String userJson = "{}";

        MockMultipartFile image = new MockMultipartFile(
                "profileImage",
                "profile.jpg",
                "image/jpeg",
                "test-image".getBytes()
        );

        when(authentication.getName()).thenReturn(username);
        when(userService.updateMyData(
                eq(username),
                any(VillageUserSignupDto.class),
                eq(image)
        )).thenReturn(new VillageUserSignupDto());

        ResponseEntity<?> response = userController.updateMyData(
                authentication,
                userJson,
                image
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("User Updated Successfully", response.getBody());

        verify(userService).updateMyData(
                eq(username),
                any(VillageUserSignupDto.class),
                eq(image)
        );
    }

    @Test
    void deleteMyAccount_Success() {
        String username = "sangam";

        when(authentication.getName()).thenReturn(username);
        doNothing().when(userService).deleteMyAccount(username);

        ResponseEntity<String> response =
                userController.deleteMyAccount(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("user delete successfully ", response.getBody());

        verify(userService).deleteMyAccount(username);
    }
}
