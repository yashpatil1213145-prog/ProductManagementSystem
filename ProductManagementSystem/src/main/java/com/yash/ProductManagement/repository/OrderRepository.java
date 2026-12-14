package com.yash.ProductManagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.yash.ProductManagement.entity.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

	List<Order> findByUserIdOrderByOrderDateDesc(Long userId);

	List<Order> findAllByOrderByOrderDateDesc();
}
