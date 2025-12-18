package com.springpractice.onetomany.dto;

public class ProductDTO {
    private Long id;
    private String name;
    private double price;

    // constructor
    public ProductDTO(Long id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }
}
