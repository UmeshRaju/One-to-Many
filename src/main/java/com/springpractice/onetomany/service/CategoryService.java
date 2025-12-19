package com.springpractice.onetomany.service;

import com.springpractice.onetomany.dto.CategoryResponseDTO;
import com.springpractice.onetomany.dto.ProductDTO;
import com.springpractice.onetomany.entity.Category;
import com.springpractice.onetomany.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public CategoryResponseDTO getCategoryWithProducts(Long id){
        Category category = categoryRepository.findCategoryWithProducts(id);

        if(category == null){
            throw new RuntimeException("Category not found");
        }

        List<ProductDTO> productDTOS = category.getProducts()
                .stream()
                .map(p -> new ProductDTO(
                        p.getId(),
                        p.getName(),
                        p.getPrice()
                ))
                .toList();

        return new CategoryResponseDTO(
                category.getId(),
                category.getName(),
                productDTOS
        );

    }
}
