package com.data.user;

import com.data.controller.AuthController;
import com.data.dto.AuthRequest;
import com.data.dto.AuthResponse;
import com.data.dto.RegisterRequest;
import com.data.entity.Role;
import com.data.entity.User;
import com.data.security.JwtUtil;
import com.data.security.UserDetailsServiceImpl;
import com.data.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    @Mock
    private AuthenticationManager authManager;

    @Mock
    private UserDetailsServiceImpl uds;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRegisterSuccess() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("test@example.com");
        req.setPassword("password");
        req.setName("Test User");
        req.setRole("USER");

        User user = new User();
        user.setId(1L);
        user.setEmail(req.getEmail());
        user.setName(req.getName());
        user.setPassword(req.getPassword());
        user.setRoles(Set.of(new Role(1L, "ROLE_USER", null))); // proper Role object

        when(userService.register(req)).thenReturn(user);

        ResponseEntity<?> response = authController.register(req);
        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody().toString().contains("User registered with id: 1"));
        verify(userService, times(1)).register(req);
    }

    @Test
    void testLoginSuccess() {
        AuthRequest req = new AuthRequest();
        req.setEmail("test@example.com");
        req.setPassword("password");

        UserDetails ud = mock(UserDetails.class);
        when(uds.loadUserByUsername(req.getEmail())).thenReturn(ud);
        when(jwtUtil.generateToken(ud)).thenReturn("dummy-token");

        // Fix: authenticate returns an Authentication object, not void
        when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(mock(Authentication.class));

        ResponseEntity<?> response = authController.login(req);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("dummy-token", ((AuthResponse) response.getBody()).getToken());

        verify(authManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(uds, times(1)).loadUserByUsername(req.getEmail());
        verify(jwtUtil, times(1)).generateToken(ud);
    }

    @Test
    void testLoginBadCredentials() {
        AuthRequest req = new AuthRequest();
        req.setEmail("test@example.com");
        req.setPassword("wrongpassword");

        doThrow(new BadCredentialsException("Bad creds"))
                .when(authManager).authenticate(any(UsernamePasswordAuthenticationToken.class));

        ResponseEntity<?> response = authController.login(req);
        assertEquals(401, response.getStatusCodeValue());
        assertEquals("Invalid credentials", response.getBody());
    }
}
