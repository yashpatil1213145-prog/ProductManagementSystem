package com.yash.ProductManagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.yash.ProductManagement.entity.Product;
import com.yash.ProductManagement.enums.ProductStatus;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

	List<Product> findByStatus(ProductStatus status);

	List<Product> findByCategoryIdAndStatus(Long categoryId, ProductStatus status);

	List<Product> findByCategoryId(Long categoryId);
}
