package com.yash.ProductManagement.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.yash.ProductManagement.entity.Cart;
import com.yash.ProductManagement.entity.CartItem;
import com.yash.ProductManagement.entity.Inventory;
import com.yash.ProductManagement.entity.Product;
import com.yash.ProductManagement.entity.User;
import com.yash.ProductManagement.enums.ProductStatus;
import com.yash.ProductManagement.exceptions.InsufficientStockException;
import com.yash.ProductManagement.exceptions.ResourceNotFoundException;
import com.yash.ProductManagement.repository.CartItemRepository;
import com.yash.ProductManagement.repository.CartRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartService {

	private final CartRepository cartRepository;
	private final CartItemRepository cartItemRepository;
	private final UserService userService;
	private final ProductService productService;

	public Cart getOrCreateCart(String userEmail) {
		User user = userService.findByEmail(userEmail);
		return cartRepository.findByUserId(user.getId()).orElseGet(() -> {
			Cart newCart = new Cart();
			newCart.setUser(user);
			newCart.setUpdatedAt(LocalDateTime.now());
			return cartRepository.save(newCart);
		});
	}

	public List<CartItem> getCartItems(String userEmail) {
		Cart cart = getOrCreateCart(userEmail);
		return cartItemRepository.findByCartId(cart.getId());
	}

	public BigDecimal calculateCartTotal(List<CartItem> items) {
		BigDecimal total = BigDecimal.ZERO;
		for (CartItem item : items) {
			BigDecimal itemSubtotal = item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
			total = total.add(itemSubtotal);
		}
		return total;
	}

	@Transactional
	public void addToCart(String userEmail, Long productId, Integer quantity) {
		if (quantity == null || quantity < 1) {
			throw new IllegalArgumentException("Quantity must be at least 1");
		}

		Product product = productService.getProductById(productId);
		if (product.getStatus() != ProductStatus.ACTIVE) {
			throw new InsufficientStockException("Product is currently unavailable: " + product.getName());
		}

		Inventory inventory = productService.getInventoryByProductId(productId);
		Cart cart = getOrCreateCart(userEmail);

		Optional<CartItem> existingItemOpt = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId);
		int newQuantity = quantity;
		if (existingItemOpt.isPresent()) {
			newQuantity += existingItemOpt.get().getQuantity();
		}

		if (newQuantity > inventory.getQuantity()) {
			throw new InsufficientStockException(
					"Only " + inventory.getQuantity() + " units available for " + product.getName());
		}

		CartItem cartItem;
		if (existingItemOpt.isPresent()) {
			cartItem = existingItemOpt.get();
			cartItem.setQuantity(newQuantity);
		} else {
			cartItem = new CartItem();
			cartItem.setCart(cart);
			cartItem.setProduct(product);
			cartItem.setQuantity(newQuantity);
		}

		cartItemRepository.save(cartItem);
		cart.setUpdatedAt(LocalDateTime.now());
		cartRepository.save(cart);
	}

	@Transactional
	public void updateItemQuantity(String userEmail, Long cartItemId, Integer quantity) {
		Cart cart = getOrCreateCart(userEmail);
		CartItem cartItem = cartItemRepository.findById(cartItemId)
				.orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

		if (!cartItem.getCart().getId().equals(cart.getId())) {
			throw new ResourceNotFoundException("Cart item does not belong to current user");
		}

		if (quantity == null || quantity <= 0) {
			cartItemRepository.delete(cartItem);
			return;
		}

		Inventory inventory = productService.getInventoryByProductId(cartItem.getProduct().getId());
		if (quantity > inventory.getQuantity()) {
			throw new InsufficientStockException(
					"Only " + inventory.getQuantity() + " units available for " + cartItem.getProduct().getName());
		}

		cartItem.setQuantity(quantity);
		cartItemRepository.save(cartItem);
	}

	@Transactional
	public void removeItem(String userEmail, Long cartItemId) {
		Cart cart = getOrCreateCart(userEmail);
		CartItem cartItem = cartItemRepository.findById(cartItemId)
				.orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

		if (!cartItem.getCart().getId().equals(cart.getId())) {
			throw new ResourceNotFoundException("Cart item does not belong to current user");
		}

		cartItemRepository.delete(cartItem);
	}

	@Transactional
	public void clearCart(Long cartId) {
		cartItemRepository.deleteByCartId(cartId);
	}
}
