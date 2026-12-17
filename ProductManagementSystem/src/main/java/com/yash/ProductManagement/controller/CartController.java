package com.yash.ProductManagement.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.yash.ProductManagement.entity.CartItem;
import com.yash.ProductManagement.service.CartService;
import com.yash.ProductManagement.service.CategoryService;
import com.yash.ProductManagement.service.ProductService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/user")
@RequiredArgsConstructor
public class CartController {

	private final CartService cartService;
	private final ProductService productService;
	private final CategoryService categoryService;

	@GetMapping("/products")
	public String viewProducts(@RequestParam(value = "categoryId", required = false) Long categoryId, Model model) {
		model.addAttribute("products", productService.getActiveProducts(categoryId));
		model.addAttribute("categories", categoryService.getAllCategories());
		model.addAttribute("selectedCategoryId", categoryId);
		return "user/products";
	}

	@GetMapping("/cart")
	public String viewCart(Principal principal, Model model) {
		List<CartItem> items = cartService.getCartItems(principal.getName());
		model.addAttribute("cartItems", items);
		model.addAttribute("totalAmount", cartService.calculateCartTotal(items));
		return "user/cart";
	}

	@PostMapping("/cart/add")
	public String addToCart(@RequestParam("productId") Long productId,
			@RequestParam(value = "quantity", defaultValue = "1") Integer quantity, Principal principal,
			RedirectAttributes redirectAttributes) {
		cartService.addToCart(principal.getName(), productId, quantity);
		redirectAttributes.addFlashAttribute("successMessage", "Item added to cart!");
		return "redirect:/user/products";
	}

	@PostMapping("/cart/update/{itemId}")
	public String updateCartItem(@PathVariable Long itemId, @RequestParam("quantity") Integer quantity,
			Principal principal, RedirectAttributes redirectAttributes) {
		cartService.updateItemQuantity(principal.getName(), itemId, quantity);
		redirectAttributes.addFlashAttribute("successMessage", "Cart updated!");
		return "redirect:/user/cart";
	}

	@PostMapping("/cart/remove/{itemId}")
	public String removeCartItem(@PathVariable Long itemId, Principal principal,
			RedirectAttributes redirectAttributes) {
		cartService.removeItem(principal.getName(), itemId);
		redirectAttributes.addFlashAttribute("successMessage", "Item removed from cart.");
		return "redirect:/user/cart";
	}
}