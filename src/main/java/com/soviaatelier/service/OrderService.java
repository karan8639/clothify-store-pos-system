package com.soviaatelier.service;

import com.soviaatelier.model.Order;
import com.soviaatelier.model.OrderItem;
import com.soviaatelier.repository.OrderRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

public class OrderService {

    private final OrderRepository orderRepo     = new OrderRepository();
    private final ProductService  productService = new ProductService();
    private final CustomerService customerService = new CustomerService();

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Order placeOrder(String customerId, String staffId,
                            List<OrderItem> items, double discount) {

        if (items == null || items.isEmpty()) return null;

        // Generate IDs and subtotals
        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        double subtotal = 0;
        for (OrderItem item : items) {
            item.setId     ("ITM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            item.setOrderId(orderId);
            item.setSubtotal(item.getQty() * item.getUnitPrice());
            subtotal += item.getSubtotal();
        }
        double total = Math.max(0, subtotal - discount);

        Order order = new Order();
        order.setOrderId    (orderId);
        order.setDate       (LocalDateTime.now().format(FMT));
        order.setCustomerId (customerId);
        order.setTotalAmount(total);
        order.setDiscount   (discount);
        order.setStaffId    (staffId);
        order.setStatus     ("COMPLETED");
        order.setItems      (items);

        boolean saved = orderRepo.saveOrder(order);
        if (!saved) return null;

        // Reduce stock for each item
        for (OrderItem item : items) {
            productService.reduceStock(item.getProductId(), item.getQty());
        }

        // Update customer loyalty if customer provided
        if (customerId != null && !customerId.isBlank()) {
            customerService.recordPurchase(customerId, total);
        }

        return order;
    }

    public List<Order> getAllOrders() {
        return orderRepo.findAll();
    }

    public List<Order> getOrdersByDateRange(String from, String to) {
        return orderRepo.findByDateRange(from, to);
    }

    public List<OrderItem> getItemsForOrder(String orderId) {
        return orderRepo.findItemsByOrderId(orderId);
    }

    // Dashboard stats
    public double getTodaySales() {
        String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return orderRepo.getTodaySales(today);
    }

    public double getMonthlySales() {
        String ym = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        return orderRepo.getMonthlySales(ym);
    }

    public int getTodayOrderCount() {
        String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return orderRepo.countToday(today);
    }
}
