package com.springpractice.onetomany.dto;

public class ProductDTO {
    private Long id;
    private final String name;
    private final double price;

    // constructor
    public ProductDTO(Long id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    // getters


    public void getId(Long id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }
    public double getPrice() {
        return price;
    }
}
