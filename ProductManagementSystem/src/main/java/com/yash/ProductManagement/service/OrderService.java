package com.yash.ProductManagement.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.yash.ProductManagement.dto.AddressRequest;
import com.yash.ProductManagement.entity.Address;
import com.yash.ProductManagement.entity.Cart;
import com.yash.ProductManagement.entity.CartItem;
import com.yash.ProductManagement.entity.Inventory;
import com.yash.ProductManagement.entity.Order;
import com.yash.ProductManagement.entity.OrderItem;
import com.yash.ProductManagement.entity.Product;
import com.yash.ProductManagement.entity.User;
import com.yash.ProductManagement.enums.OrderStatus;
import com.yash.ProductManagement.enums.ProductStatus;
import com.yash.ProductManagement.exceptions.EmptyCartException;
import com.yash.ProductManagement.exceptions.InsufficientStockException;
import com.yash.ProductManagement.exceptions.ResourceNotFoundException;
import com.yash.ProductManagement.repository.AddressRepository;
import com.yash.ProductManagement.repository.InventoryRepository;
import com.yash.ProductManagement.repository.OrderItemRepository;
import com.yash.ProductManagement.repository.OrderRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

	private final AddressRepository addressRepository;
	private final OrderRepository orderRepository;
	private final OrderItemRepository orderItemRepository;
	private final InventoryRepository inventoryRepository;
	private final UserService userService;
	private final CartService cartService;
	private final ProductService productService;

	@Transactional
	public Address addAddress(String userEmail, AddressRequest request) {
		User user = userService.findByEmail(userEmail);

		Address address = new Address();
		address.setUser(user);
		address.setStreet(request.getStreet().trim());
		address.setCity(request.getCity().trim());
		address.setState(request.getState().trim());
		address.setPincode(request.getPincode().trim());
		address.setPhone(request.getPhone().trim());

		return addressRepository.save(address);
	}

	public List<Address> getUserAddresses(String userEmail) {
		User user = userService.findByEmail(userEmail);
		return addressRepository.findByUserId(user.getId());
	}

	@Transactional
	public Order checkout(String userEmail, Long addressId) {
		User user = userService.findByEmail(userEmail);

		Address shippingAddress = addressRepository.findByIdAndUserId(addressId, user.getId())
				.orElseThrow(() -> new ResourceNotFoundException("Shipping address not found for current user"));

		Cart cart = cartService.getOrCreateCart(userEmail);
		List<CartItem> cartItems = cartService.getCartItems(userEmail);

		if (cartItems.isEmpty()) {
			throw new EmptyCartException("Cannot checkout with an empty cart.");
		}

		BigDecimal totalAmount = BigDecimal.ZERO;
		for (CartItem item : cartItems) {
			Product product = item.getProduct();

			if (product.getStatus() != ProductStatus.ACTIVE) {
				throw new InsufficientStockException("Product is no longer active: " + product.getName());
			}

			Inventory inventory = productService.getInventoryByProductId(product.getId());
			if (inventory.getQuantity() < item.getQuantity()) {
				throw new InsufficientStockException("Insufficient stock for " + product.getName() + ". Available: "
						+ inventory.getQuantity() + ", Requested: " + item.getQuantity());
			}

			BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
			totalAmount = totalAmount.add(subtotal);
		}

		Order order = new Order();
		order.setUser(user);
		order.setShippingAddress(shippingAddress);
		order.setTotalAmount(totalAmount);
		order.setStatus(OrderStatus.PLACED);
		order.setOrderDate(LocalDateTime.now());
		Order savedOrder = orderRepository.save(order);

		for (CartItem item : cartItems) {
			Product product = item.getProduct();
			Inventory inventory = productService.getInventoryByProductId(product.getId());

			inventory.setQuantity(inventory.getQuantity() - item.getQuantity());
			inventory.setUpdatedAt(LocalDateTime.now());
			inventoryRepository.save(inventory);

			OrderItem orderItem = new OrderItem();
			orderItem.setOrder(savedOrder);
			orderItem.setProduct(product);
			orderItem.setQuantity(item.getQuantity());
			orderItem.setPriceAtPurchase(product.getPrice());
			orderItemRepository.save(orderItem);
		}

		cartService.clearCart(cart.getId());

		return savedOrder;
	}

	public List<Order> getUserOrders(String userEmail) {
		User user = userService.findByEmail(userEmail);
		return orderRepository.findByUserIdOrderByOrderDateDesc(user.getId());
	}

	public List<OrderItem> getOrderItems(Long orderId) {
		return orderItemRepository.findByOrderId(orderId);
	}
}
