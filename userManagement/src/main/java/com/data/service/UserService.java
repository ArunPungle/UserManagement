package com.data.service;

import java.util.*;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.data.exception.ResourceNotFoundException;
import com.data.dto.RegisterRequest;
import com.data.entity.User;
import com.data.entity.Role;
import com.data.repository.UserRepository;
import com.data.repository.RoleRepository;

@Service
public class UserService {

	private final UserRepository repo;
	private final RoleRepository roleRepo;
	private final PasswordEncoder encoder;

	public UserService(UserRepository repo, RoleRepository roleRepo, PasswordEncoder encoder) {
		this.repo = repo;
		this.roleRepo = roleRepo;
		this.encoder = encoder;
	}

	public User register(RegisterRequest req) {

		if (isBlank(req.getEmail()))
			throw new IllegalArgumentException("Email is required");
		if (isBlank(req.getName()))
			throw new IllegalArgumentException("Name is required");
		if (isBlank(req.getPassword()))
			throw new IllegalArgumentException("Password is required");
		if (isBlank(req.getRole()))
			throw new IllegalArgumentException("Role is required");

		if (repo.existsByEmail(req.getEmail()))
			throw new IllegalArgumentException("Email already in use");

		User u = new User();
		u.setEmail(req.getEmail().trim());
		u.setName(req.getName().trim());
		u.setPassword(encoder.encode(req.getPassword().trim()));

		// fetch role from DB
		String roleName = req.getRole().equalsIgnoreCase("ADMIN") ? "ROLE_ADMIN" : "ROLE_USER";
		Role role = roleRepo.findByName(roleName)
				.orElseThrow(() -> new IllegalArgumentException("Role not found: " + roleName));

		u.setRoles(Set.of(role));

		return repo.save(u);
	}

	private boolean isBlank(String s) {
		return s == null || s.trim().isEmpty();
	}

	public List<User> getAll() {
		return repo.findAll();
	}

	public User getById(Long id) {
		return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
	}

	public void deleteById(Long id) {
		if (!repo.existsById(id))
			throw new ResourceNotFoundException("User not found");
		repo.deleteById(id);
	}
}
