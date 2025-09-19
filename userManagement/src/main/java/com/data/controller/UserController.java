package com.data.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.data.entity.User;
import com.data.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {
	private final UserService svc;

	public UserController(UserService svc) {
		this.svc = svc;
	}

	@GetMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<List<User>> getAll() {
		return ResponseEntity.ok(svc.getAll());
	} 

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('USER','ADMIN')")
	public ResponseEntity<User> getById(@PathVariable Long id) {
		return ResponseEntity.ok(svc.getById(id));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<?> deleteById(@PathVariable Long id) {
		svc.deleteById(id);
		return ResponseEntity.ok("Deleted");
	}

}
