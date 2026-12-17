package com.yash.ProductManagement.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.yash.ProductManagement.dto.ProductRequest;
import com.yash.ProductManagement.dto.ProductResponse;
import com.yash.ProductManagement.entity.Category;
import com.yash.ProductManagement.entity.Inventory;
import com.yash.ProductManagement.entity.Product;
import com.yash.ProductManagement.enums.ProductStatus;
import com.yash.ProductManagement.exceptions.ResourceNotFoundException;
import com.yash.ProductManagement.repository.InventoryRepository;
import com.yash.ProductManagement.repository.ProductRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

	private final ProductRepository productRepository;
	private final InventoryRepository inventoryRepository;
	private final CategoryService categoryService;

	@Transactional
	public Product createProduct(ProductRequest request) {
		Category category = categoryService.getCategoryById(request.getCategoryId());

		Product product = new Product();
		product.setName(request.getName().trim());
		product.setDescription(request.getDescription());
		product.setPrice(request.getPrice());
		product.setCategory(category);
		product.setStatus(request.getStatus() != null ? request.getStatus() : ProductStatus.ACTIVE);

		Product savedProduct = productRepository.save(product);

		Inventory inventory = new Inventory();
		inventory.setProduct(savedProduct);
		inventory.setQuantity(request.getInitialQuantity());
		inventory.setUpdatedAt(LocalDateTime.now());
		inventoryRepository.save(inventory);

		return savedProduct;
	}

	public Product getProductById(Long id) {
		return productRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
	}

	public Inventory getInventoryByProductId(Long productId) {
		return inventoryRepository.findByProductId(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product id: " + productId));
	}

	@Transactional
	public Product updateProduct(Long id, ProductRequest request) {
		Product product = getProductById(id);
		Category category = categoryService.getCategoryById(request.getCategoryId());

		product.setName(request.getName().trim());
		product.setDescription(request.getDescription());
		product.setPrice(request.getPrice());
		product.setCategory(category);
		if (request.getStatus() != null) {
			product.setStatus(request.getStatus());
		}

		Product updatedProduct = productRepository.save(product);

		Inventory inventory = getInventoryByProductId(id);
		inventory.setQuantity(request.getInitialQuantity());
		inventory.setUpdatedAt(LocalDateTime.now());
		inventoryRepository.save(inventory);

		return updatedProduct;
	}

	@Transactional
	public void updateStock(Long productId, Integer quantity) {
		Inventory inventory = getInventoryByProductId(productId);
		inventory.setQuantity(quantity);
		inventory.setUpdatedAt(LocalDateTime.now());
		inventoryRepository.save(inventory);
	}

	@Transactional
	public void toggleProductStatus(Long productId) {
		Product product = getProductById(productId);
		if (product.getStatus() == ProductStatus.ACTIVE) {
			product.setStatus(ProductStatus.INACTIVE);
		} else {
			product.setStatus(ProductStatus.ACTIVE);
		}
		productRepository.save(product);
	}

	public List<ProductResponse> getAllProductsForAdmin() {
		List<Product> products = productRepository.findAll();
		return mapToResponseList(products);
	}

	public List<ProductResponse> getActiveProducts(Long categoryId) {
		List<Product> products;
		if (categoryId != null) {
			products = productRepository.findByCategoryIdAndStatus(categoryId, ProductStatus.ACTIVE);
		} else {
			products = productRepository.findByStatus(ProductStatus.ACTIVE);
		}
		return mapToResponseList(products);
	}

	private List<ProductResponse> mapToResponseList(List<Product> products) {
		List<ProductResponse> responses = new ArrayList<>();
		for (Product product : products) {
			Inventory inventory = inventoryRepository.findByProductId(product.getId()).orElse(null);

			ProductResponse dto = new ProductResponse();
			dto.setId(product.getId());
			dto.setName(product.getName());
			dto.setDescription(product.getDescription());
			dto.setPrice(product.getPrice());
			dto.setStatus(product.getStatus());
			dto.setCategoryId(product.getCategory().getId());
			dto.setCategoryName(product.getCategory().getName());
			dto.setAvailableQuantity(inventory != null ? inventory.getQuantity() : 0);

			responses.add(dto);
		}
		return responses;
	}
}
