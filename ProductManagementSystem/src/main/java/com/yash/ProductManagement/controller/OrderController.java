package com.yash.ProductManagement.controller;

import java.security.Principal;
import java.util.List;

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

import com.yash.ProductManagement.dto.AddressRequest;
import com.yash.ProductManagement.entity.CartItem;
import com.yash.ProductManagement.entity.Order;
import com.yash.ProductManagement.service.CartService;
import com.yash.ProductManagement.service.OrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/user")
@RequiredArgsConstructor
public class OrderController {

	private final OrderService orderService;
	private final CartService cartService;

	@GetMapping("/addresses")
	public String viewAddresses(Principal principal, Model model) {
		model.addAttribute("addresses", orderService.getUserAddresses(principal.getName()));
		model.addAttribute("addressRequest", new AddressRequest());
		return "user/addresses";
	}

	@PostMapping("/addresses")
	public String addAddress(@Valid @ModelAttribute("addressRequest") AddressRequest request, BindingResult result,
			Principal principal, RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			redirectAttributes.addFlashAttribute("errorMessage",
					"Please enter valid address details (6-digit pincode, 10-digit phone).");
			return "redirect:/user/addresses";
		}

		orderService.addAddress(principal.getName(), request);
		redirectAttributes.addFlashAttribute("successMessage", "Address saved successfully!");
		return "redirect:/user/addresses";
	}

	@GetMapping("/checkout")
	public String showCheckoutPage(Principal principal, Model model, RedirectAttributes redirectAttributes) {
		List<CartItem> items = cartService.getCartItems(principal.getName());
		if (items.isEmpty()) {
			redirectAttributes.addFlashAttribute("errorMessage", "Your cart is empty.");
			return "redirect:/user/cart";
		}

		model.addAttribute("cartItems", items);
		model.addAttribute("totalAmount", cartService.calculateCartTotal(items));
		model.addAttribute("addresses", orderService.getUserAddresses(principal.getName()));
		model.addAttribute("addressRequest", new AddressRequest());
		return "user/checkout";
	}

	@PostMapping("/checkout")
	public String placeOrder(@RequestParam("addressId") Long addressId, Principal principal,
			RedirectAttributes redirectAttributes) {
		Order order = orderService.checkout(principal.getName(), addressId);
		redirectAttributes.addFlashAttribute("successMessage", "Order #" + order.getId() + " placed successfully!");
		return "redirect:/user/orders";
	}

	@GetMapping("/orders")
	public String viewMyOrders(Principal principal, Model model) {
		model.addAttribute("orders", orderService.getUserOrders(principal.getName()));
		return "user/orders";
	}

	@GetMapping("/orders/{orderId}")
	public String viewOrderDetails(@PathVariable Long orderId, Model model) {
		model.addAttribute("orderId", orderId);
		model.addAttribute("orderItems", orderService.getOrderItems(orderId));
		return "user/order-details";
	}
}
