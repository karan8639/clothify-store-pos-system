package com.soviaatelier.repository;

import com.soviaatelier.db.DatabaseConnection;
import com.soviaatelier.model.Order;
import com.soviaatelier.model.OrderItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderRepository {

    public boolean saveOrder(Order order) {
        String orderSql = """
            INSERT INTO orders (order_id, date, customer_id, total_amount, discount, staff_id, status)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
        String itemSql = """
            INSERT INTO order_items (id, order_id, product_id, qty, unit_price, subtotal)
            VALUES (?, ?, ?, ?, ?, ?)
        """;
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(orderSql)) {
                ps.setString(1, order.getOrderId());
                ps.setString(2, order.getDate());
                ps.setString(3, order.getCustomerId());
                ps.setDouble(4, order.getTotalAmount());
                ps.setDouble(5, order.getDiscount());
                ps.setString(6, order.getStaffId());
                ps.setString(7, order.getStatus());
                ps.executeUpdate();
            }
            if (order.getItems() != null) {
                try (PreparedStatement ps = conn.prepareStatement(itemSql)) {
                    for (OrderItem item : order.getItems()) {
                        ps.setString(1, item.getId());
                        ps.setString(2, order.getOrderId());
                        ps.setString(3, item.getProductId());
                        ps.setInt   (4, item.getQty());
                        ps.setDouble(5, item.getUnitPrice());
                        ps.setDouble(6, item.getSubtotal());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Order> findAll() {
        List<Order> list = new ArrayList<>();
        String sql = """
            SELECT o.*, c.name as customer_name, u.full_name as staff_name
            FROM orders o
            LEFT JOIN customers c ON o.customer_id = c.id
            LEFT JOIN users u ON o.staff_id = u.id
            ORDER BY o.date DESC
        """;
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Order> findByDateRange(String from, String to) {
        List<Order> list = new ArrayList<>();
        String sql = """
            SELECT o.*, c.name as customer_name, u.full_name as staff_name
            FROM orders o
            LEFT JOIN customers c ON o.customer_id = c.id
            LEFT JOIN users u ON o.staff_id = u.id
            WHERE o.date BETWEEN ? AND ?
            ORDER BY o.date DESC
        """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, from); ps.setString(2, to);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<OrderItem> findItemsByOrderId(String orderId) {
        List<OrderItem> items = new ArrayList<>();
        String sql = """
            SELECT oi.*, p.name as product_name
            FROM order_items oi
            LEFT JOIN products p ON oi.product_id = p.id
            WHERE oi.order_id = ?
        """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                OrderItem item = new OrderItem();
                item.setId         (rs.getString("id"));
                item.setOrderId    (rs.getString("order_id"));
                item.setProductId  (rs.getString("product_id"));
                item.setProductName(rs.getString("product_name"));
                item.setQty        (rs.getInt("qty"));
                item.setUnitPrice  (rs.getDouble("unit_price"));
                item.setSubtotal   (rs.getDouble("subtotal"));
                items.add(item);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return items;
    }

    // ---- Dashboard stats ----
    public double getTodaySales(String today) {
        String sql = "SELECT COALESCE(SUM(total_amount),0) FROM orders WHERE date LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, today + "%");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public double getMonthlySales(String yearMonth) {
        String sql = "SELECT COALESCE(SUM(total_amount),0) FROM orders WHERE date LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, yearMonth + "%");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public int countToday(String today) {
        String sql = "SELECT COUNT(*) FROM orders WHERE date LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, today + "%");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private Order mapRow(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setOrderId     (rs.getString("order_id"));
        o.setDate        (rs.getString("date"));
        o.setCustomerId  (rs.getString("customer_id"));
        o.setCustomerName(rs.getString("customer_name"));
        o.setTotalAmount (rs.getDouble("total_amount"));
        o.setDiscount    (rs.getDouble("discount"));
        o.setStaffId     (rs.getString("staff_id"));
        o.setStaffName   (rs.getString("staff_name"));
        o.setStatus      (rs.getString("status"));
        return o;
    }
}
