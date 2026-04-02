package com.soviaatelier.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Product {
    private String id;
    private String name;
    private String category;
    private String fabricType;
    private String size;
    private int qtyOnHand;
    private double unitPrice;
    private String description;
    private String createdAt;
}
