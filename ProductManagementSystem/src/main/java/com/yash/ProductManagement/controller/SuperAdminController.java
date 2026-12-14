package com.yash.ProductManagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.yash.ProductManagement.dto.CategoryRequest;
import com.yash.ProductManagement.service.CategoryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/super-admin")
@RequiredArgsConstructor
public class SuperAdminController {

	private final CategoryService categoryService;

	@PostMapping("/categories")
	public String createCategory(@Valid @ModelAttribute("categoryRequest") CategoryRequest request,
			BindingResult result, RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			redirectAttributes.addFlashAttribute("errorMessage", "Invalid category details.");
			return "redirect:/super-admin/categories";
		}

		categoryService.createCategory(request);
		redirectAttributes.addFlashAttribute("successMessage", "Category created successfully!");
		return "redirect:/super-admin/categories";
	}
}
