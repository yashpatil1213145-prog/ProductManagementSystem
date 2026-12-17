package com.yash.ProductManagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.yash.ProductManagement.enums.Role;
import com.yash.ProductManagement.repository.OrderRepository;
import com.yash.ProductManagement.service.CategoryService;
import com.yash.ProductManagement.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/super-admin")
@RequiredArgsConstructor
public class SuperAdminController {

	private final UserService userService;
	private final CategoryService categoryService;
	private final OrderRepository orderRepository;

	@GetMapping("/dashboard")
	public String dashboard(Model model) {
		model.addAttribute("totalUsers", userService.getAllUsers().size());
		model.addAttribute("totalCategories", categoryService.getAllCategories().size());
		model.addAttribute("totalOrders", orderRepository.count());
		return "super-admin/dashboard";
	}

	@GetMapping("/users")
	public String listUsers(Model model) {
		model.addAttribute("users", userService.getAllUsers());
		model.addAttribute("roles", Role.values());
		return "super-admin/users";
	}

	@PostMapping("/users/{id}/role")
	public String updateUserRole(@PathVariable Long id, @RequestParam("role") Role role,
			RedirectAttributes redirectAttributes) {
		userService.updateUserRole(id, role);
		redirectAttributes.addFlashAttribute("successMessage", "User role updated successfully!");
		return "redirect:/super-admin/users";
	}

	@PostMapping("/users/{id}/toggle-status")
	public String toggleUserStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		userService.toggleUserStatus(id);
		redirectAttributes.addFlashAttribute("successMessage", "User status updated successfully!");
		return "redirect:/super-admin/users";
	}

	@GetMapping("/orders")
	public String viewAllOrders(Model model) {
		model.addAttribute("orders", orderRepository.findAllByOrderByOrderDateDesc());
		return "super-admin/orders";
	}
}
