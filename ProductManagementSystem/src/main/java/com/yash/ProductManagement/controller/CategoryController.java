package com.yash.ProductManagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.yash.ProductManagement.dto.CategoryRequest;
import com.yash.ProductManagement.entity.Category;
import com.yash.ProductManagement.service.CategoryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/super-admin/categories")
@RequiredArgsConstructor
public class CategoryController {

	private final CategoryService categoryService;

	@GetMapping
	public String listCategories(Model model) {
		model.addAttribute("categories", categoryService.getAllCategories());
		model.addAttribute("categoryRequest", new CategoryRequest());
		return "super-admin/categories";
	}

	@PostMapping
	public String createCategory(@Valid @ModelAttribute("categoryRequest") CategoryRequest request,
			BindingResult result, RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			redirectAttributes.addFlashAttribute("errorMessage", "Please enter valid category details.");
			return "redirect:/super-admin/categories";
		}

		categoryService.createCategory(request);
		redirectAttributes.addFlashAttribute("successMessage", "Category created successfully!");
		return "redirect:/super-admin/categories";
	}

	@GetMapping("/edit/{id}")
	public String showEditForm(@PathVariable Long id, Model model) {
		Category category = categoryService.getCategoryById(id);

		CategoryRequest request = new CategoryRequest();
		request.setName(category.getName());
		request.setDescription(category.getDescription());

		model.addAttribute("categoryId", id);
		model.addAttribute("categoryRequest", request);
		return "super-admin/category-edit";
	}

	@PostMapping("/update/{id}")
	public String updateCategory(@PathVariable Long id,
			@Valid @ModelAttribute("categoryRequest") CategoryRequest request, BindingResult result,
			RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			redirectAttributes.addFlashAttribute("errorMessage", "Please enter valid category details.");
			return "redirect:/super-admin/categories/edit/" + id;
		}

		categoryService.updateCategory(id, request);
		redirectAttributes.addFlashAttribute("successMessage", "Category updated successfully!");
		return "redirect:/super-admin/categories";
	}

	@PostMapping("/delete/{id}")
	public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		categoryService.deleteCategory(id);
		redirectAttributes.addFlashAttribute("successMessage", "Category deleted successfully!");
		return "redirect:/super-admin/categories";
	}
}
