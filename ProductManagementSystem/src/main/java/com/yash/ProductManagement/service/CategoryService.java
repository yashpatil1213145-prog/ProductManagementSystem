package com.yash.ProductManagement.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.yash.ProductManagement.dto.CategoryRequest;
import com.yash.ProductManagement.entity.Category;
import com.yash.ProductManagement.exceptions.DuplicateResourceException;
import com.yash.ProductManagement.exceptions.ResourceNotFoundException;
import com.yash.ProductManagement.repository.CategoryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {

	private final CategoryRepository categoryRepository;

	public Category createCategory(CategoryRequest request) {
		String name = request.getName().trim();

		if (categoryRepository.existsByNameIgnoreCase(name)) {
			throw new DuplicateResourceException("Category already exists: " + name);
		}

		Category category = new Category();
		category.setName(name);
		category.setDescription(request.getDescription());

		return categoryRepository.save(category);
	}

	public List<Category> getAllCategories() {
		return categoryRepository.findAll();
	}

	public Category getCategoryById(Long id) {
		return categoryRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
	}

	public Category updateCategory(Long id, CategoryRequest request) {
		Category category = getCategoryById(id);
		String newName = request.getName().trim();

		if (!category.getName().equalsIgnoreCase(newName) && categoryRepository.existsByNameIgnoreCase(newName)) {
			throw new DuplicateResourceException("Category already exists: " + newName);
		}

		category.setName(newName);
		category.setDescription(request.getDescription());

		return categoryRepository.save(category);
	}

	public void deleteCategory(Long id) {
		Category category = getCategoryById(id);
		categoryRepository.delete(category);
	}
}
