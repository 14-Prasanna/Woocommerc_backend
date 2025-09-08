package com.example.New_fetchto.dto;

import lombok.Data;

@Data
public class ProductDTO {
    private String product_id;
    private String skuId;
    private String category;
    private Integer quantity;
    private Double price;
    private String name;
}