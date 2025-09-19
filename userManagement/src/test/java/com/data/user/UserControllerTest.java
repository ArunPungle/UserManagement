package com.data.user;

import com.data.controller.UserController;
import com.data.entity.Role;
import com.data.entity.User;
import com.data.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // Helper method to create ROLE_USER
    private Role roleUser() {
        Role r = new Role();
        r.setId(1L);
        r.setName("ROLE_USER");
        return r;
    }

    @Test
    void testGetAllUsers() {
        User user1 = new User(1L, "u1@example.com", "pass", "User1", Set.of(roleUser()));
        User user2 = new User(2L, "u2@example.com", "pass", "User2", Set.of(roleUser()));

        when(userService.getAll()).thenReturn(List.of(user1, user2));

        ResponseEntity<List<User>> response = userController.getAll();
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(2, response.getBody().size());
        verify(userService, times(1)).getAll();
    }

    @Test
    void testGetById() {
        User user = new User(1L, "u1@example.com", "pass", "User1", Set.of(roleUser()));
        when(userService.getById(1L)).thenReturn(user);

        ResponseEntity<User> response = userController.getById(1L);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("u1@example.com", response.getBody().getEmail());
        verify(userService, times(1)).getById(1L);
    }

    @Test
    void testDeleteById() {
        doNothing().when(userService).deleteById(1L);

        ResponseEntity<?> response = userController.deleteById(1L);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Deleted", response.getBody());
        verify(userService, times(1)).deleteById(1L);
    }
}
