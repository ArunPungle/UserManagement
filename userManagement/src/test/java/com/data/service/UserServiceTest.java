package com.data.service;

import com.data.dto.RegisterRequest;
import com.data.entity.Role;
import com.data.entity.User;
import com.data.exception.ResourceNotFoundException;
import com.data.repository.RoleRepository;
import com.data.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserRepository userRepo;

    @Mock
    private RoleRepository roleRepo;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ---------- register() tests ----------

    @Test
    void testRegisterSuccessUserRole() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("user@example.com");
        req.setPassword("pass123");
        req.setName("User");
        req.setRole("USER");

        Role role = new Role();
        role.setId(1L);
        role.setName("ROLE_USER");

        when(userRepo.existsByEmail(req.getEmail())).thenReturn(false);
        when(roleRepo.findByName("ROLE_USER")).thenReturn(Optional.of(role));
        when(passwordEncoder.encode(req.getPassword())).thenReturn("encoded-pass");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setEmail(req.getEmail());
        savedUser.setName(req.getName());
        savedUser.setPassword("encoded-pass");
        savedUser.setRoles(Set.of(role));

        when(userRepo.save(any(User.class))).thenReturn(savedUser);

        User result = userService.register(req);
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("encoded-pass", result.getPassword());
        assertTrue(result.getRoles().stream().anyMatch(r -> r.getName().equals("ROLE_USER")));
    }

    @Test
    void testRegisterAdminRole() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("admin@example.com");
        req.setPassword("adminpass");
        req.setName("Admin");
        req.setRole("ADMIN");

        Role role = new Role();
        role.setId(2L);
        role.setName("ROLE_ADMIN");

        when(userRepo.existsByEmail(req.getEmail())).thenReturn(false);
        when(roleRepo.findByName("ROLE_ADMIN")).thenReturn(Optional.of(role));
        when(passwordEncoder.encode(req.getPassword())).thenReturn("encoded-admin");

        User savedUser = new User();
        savedUser.setId(2L);
        savedUser.setEmail(req.getEmail());
        savedUser.setName(req.getName());
        savedUser.setPassword("encoded-admin");
        savedUser.setRoles(Set.of(role));

        when(userRepo.save(any(User.class))).thenReturn(savedUser);

        User result = userService.register(req);
        assertNotNull(result);
        assertEquals("ROLE_ADMIN", result.getRoles().iterator().next().getName());
    }

    @Test
    void testRegisterThrowsForExistingEmail() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("exists@example.com");
        req.setPassword("pass");
        req.setName("Exists");
        req.setRole("USER");

        when(userRepo.existsByEmail(req.getEmail())).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.register(req));
        assertEquals("Email already in use", ex.getMessage());
    }

    @Test
    void testRegisterThrowsForRoleNotFound() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("user2@example.com");
        req.setPassword("pass");
        req.setName("User2");
        req.setRole("USER");

        when(userRepo.existsByEmail(req.getEmail())).thenReturn(false);
        when(roleRepo.findByName("ROLE_USER")).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.register(req));
        assertEquals("Role not found: ROLE_USER", ex.getMessage());
    }

    @Test
    void testRegisterThrowsForBlankFields() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("");
        req.setPassword("pass");
        req.setName("User");
        req.setRole("USER");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.register(req));
        assertEquals("Email is required", ex.getMessage());
    }

    // ---------- getAll() test ----------
    @Test
    void testGetAllUsers() {
        User user1 = new User();
        user1.setId(1L);
        User user2 = new User();
        user2.setId(2L);
        when(userRepo.findAll()).thenReturn(List.of(user1, user2));

        List<User> users = userService.getAll();
        assertEquals(2, users.size());
    }

    // ---------- getById() tests ----------
    @Test
    void testGetByIdSuccess() {
        User user = new User();
        user.setId(1L);
        when(userRepo.findById(1L)).thenReturn(Optional.of(user));

        User result = userService.getById(1L);
        assertEquals(1L, result.getId());
    }

    @Test
    void testGetByIdNotFound() {
        when(userRepo.findById(100L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> userService.getById(100L));
        assertEquals("User not found", ex.getMessage());
    }

    // ---------- deleteById() tests ----------
    @Test
    void testDeleteByIdSuccess() {
        when(userRepo.existsById(1L)).thenReturn(true);
        doNothing().when(userRepo).deleteById(1L);

        assertDoesNotThrow(() -> userService.deleteById(1L));
        verify(userRepo, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteByIdNotFound() {
        when(userRepo.existsById(100L)).thenReturn(false);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> userService.deleteById(100L));
        assertEquals("User not found", ex.getMessage());
    }
}
