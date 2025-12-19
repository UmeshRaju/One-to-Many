package com.springpractice.onetomany.repository;

import com.springpractice.onetomany.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;


public interface CategoryRepository extends JpaRepository<Category, Long> {
    @Query("select c FROM Category c LEFT JOIN FETCH c.products where c.id = :id")
    Category findCategoryWithProducts(Long id);
}
