package com.springpractice.onetomany.dto;

import java.util.List;

public class CategoryResponseDTO {
    private Long id;
    private String name;
    private List<ProductDTO> products;

    public CategoryResponseDTO(Long id, String name, List<ProductDTO> products) {
        this.id = id;
        this.name = name;
        this.products = products;
    }

    public CategoryResponseDTO() {}

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<ProductDTO> getProducts() {
        return  products;
    }
}
