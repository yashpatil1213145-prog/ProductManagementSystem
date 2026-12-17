package com.yash.ProductManagement.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.yash.ProductManagement.dto.RegisterRequest;
import com.yash.ProductManagement.entity.Cart;
import com.yash.ProductManagement.entity.User;
import com.yash.ProductManagement.enums.Role;
import com.yash.ProductManagement.exceptions.DuplicateResourceException;
import com.yash.ProductManagement.exceptions.ResourceNotFoundException;
import com.yash.ProductManagement.repository.CartRepository;
import com.yash.ProductManagement.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

	private final UserRepository userRepository;

	private final CartRepository cartRepository;

	private final PasswordEncoder passwordEncoder;

	@Transactional
	public User registerUser(RegisterRequest request) {
		String email = request.getEmail().trim().toLowerCase();

		if (userRepository.existsByEmail(email)) {
			throw new DuplicateResourceException("Email is already registered: " + email);
		}

		User user = new User();
		user.setFullName(request.getFullName().trim());
		user.setEmail(email);
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setRole(Role.ROLE_USER);
		user.setEnabled(true);

		User savedUser = userRepository.save(user);

		Cart cart = new Cart();
		cart.setUser(savedUser);
		cartRepository.save(cart);

		return savedUser;
	}

	public User findByEmail(String email) {
		return userRepository.findByEmail(email.trim().toLowerCase())
				.orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
	}

	public List<User> getAllUsers() {
		return userRepository.findAll();
	}

	public User getUserById(Long id) {
		return userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
	}

	@Transactional
	public User updateUserRole(Long userId, Role newRole) {
		User user = getUserById(userId);
		user.setRole(newRole);
		return userRepository.save(user);
	}

	@Transactional
	public User toggleUserStatus(Long userId) {
		User user = getUserById(userId);
		user.setEnabled(!user.isEnabled());
		return userRepository.save(user);
	}
}
