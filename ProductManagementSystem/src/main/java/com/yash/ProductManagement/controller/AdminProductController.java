package com.yash.ProductManagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.yash.ProductManagement.dto.ProductRequest;
import com.yash.ProductManagement.entity.Inventory;
import com.yash.ProductManagement.entity.Product;
import com.yash.ProductManagement.enums.ProductStatus;
import com.yash.ProductManagement.service.CategoryService;
import com.yash.ProductManagement.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminProductController {

	private final ProductService productService;
	private final CategoryService categoryService;

	@GetMapping("/dashboard")
	public String adminDashboard(Model model) {
		model.addAttribute("products", productService.getAllProductsForAdmin());
		model.addAttribute("categories", categoryService.getAllCategories());
		model.addAttribute("productRequest", new ProductRequest());
		model.addAttribute("statuses", ProductStatus.values());
		return "admin/dashboard";
	}

	@PostMapping("/products")
	public String createProduct(@Valid @ModelAttribute("productRequest") ProductRequest request, BindingResult result,
			RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			redirectAttributes.addFlashAttribute("errorMessage", "Please enter valid product details.");
			return "redirect:/admin/dashboard";
		}

		productService.createProduct(request);
		redirectAttributes.addFlashAttribute("successMessage", "Product added successfully!");
		return "redirect:/admin/dashboard";
	}

	@GetMapping("/products/edit/{id}")
	public String showEditProductForm(@PathVariable Long id, Model model) {
		Product product = productService.getProductById(id);
		Inventory inventory = productService.getInventoryByProductId(id);

		ProductRequest request = new ProductRequest();
		request.setName(product.getName());
		request.setDescription(product.getDescription());
		request.setPrice(product.getPrice());
		request.setCategoryId(product.getCategory().getId());
		request.setInitialQuantity(inventory.getQuantity());
		request.setStatus(product.getStatus());

		model.addAttribute("productId", id);
		model.addAttribute("productRequest", request);
		model.addAttribute("categories", categoryService.getAllCategories());
		model.addAttribute("statuses", ProductStatus.values());
		return "admin/product-edit";
	}

	@PostMapping("/products/update/{id}")
	public String updateProduct(@PathVariable Long id, @Valid @ModelAttribute("productRequest") ProductRequest request,
			BindingResult result, RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			redirectAttributes.addFlashAttribute("errorMessage", "Please enter valid product details.");
			return "redirect:/admin/products/edit/" + id;
		}

		productService.updateProduct(id, request);
		redirectAttributes.addFlashAttribute("successMessage", "Product updated successfully!");
		return "redirect:/admin/dashboard";
	}

	@PostMapping("/products/{id}/stock")
	public String updateStock(@PathVariable Long id, @RequestParam("quantity") Integer quantity,
			RedirectAttributes redirectAttributes) {
		if (quantity == null || quantity < 0) {
			redirectAttributes.addFlashAttribute("errorMessage", "Stock quantity cannot be negative.");
			return "redirect:/admin/dashboard";
		}

		productService.updateStock(id, quantity);
		redirectAttributes.addFlashAttribute("successMessage", "Inventory stock updated!");
		return "redirect:/admin/dashboard";
	}

	@PostMapping("/products/{id}/toggle-status")
	public String toggleProductStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		productService.toggleProductStatus(id);
		redirectAttributes.addFlashAttribute("successMessage", "Product status updated!");
		return "redirect:/admin/dashboard";
	}
}