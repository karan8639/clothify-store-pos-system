package com.soviaatelier.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Order {
    private String orderId;
    private String date;
    private String customerId;
    private String customerName;
    private double totalAmount;
    private double discount;
    private String staffId;
    private String staffName;
    private String status;
    private List<OrderItem> items;
}
