package com.soviaatelier.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderItem {
    private String id;
    private String orderId;
    private String productId;
    private String productName;
    private int qty;
    private double unitPrice;
    private double subtotal;
}
