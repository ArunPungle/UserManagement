package com.data.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.data.dto.AuthRequest;
import com.data.dto.AuthResponse;
import com.data.dto.RegisterRequest;
import com.data.entity.User;
import com.data.security.JwtUtil;
import com.data.service.UserService;

import jakarta.validation.Valid;

@RestController
public class AuthController {
	private final AuthenticationManager authManager;
	private final com.data.security.UserDetailsServiceImpl uds;
	private final JwtUtil jwtUtil;
	private final UserService userService;

	public AuthController(AuthenticationManager authManager, com.data.security.UserDetailsServiceImpl uds,
			JwtUtil jwtUtil, UserService userService) {
		this.authManager = authManager;
		this.uds = uds;
		this.jwtUtil = jwtUtil;
		this.userService = userService;
	}

	@PostMapping("/register")
	public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
		User user = userService.register(req);
		return ResponseEntity.ok("User registered with id: " + user.getId());
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody AuthRequest request) {
		try {
			authManager
					.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
		} catch (BadCredentialsException ex) {
			return ResponseEntity.status(401).body("Invalid credentials");
		}
		UserDetails ud = uds.loadUserByUsername(request.getEmail());
		String token = jwtUtil.generateToken(ud);
		return ResponseEntity.ok(new AuthResponse(token));
	}

}
