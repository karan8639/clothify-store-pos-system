package com.soviaatelier.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    private static final String URL      = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME  = "clothify_pos";
    private static final String USER     = "root";
    private static final String PASSWORD = "0000";

    private static Connection connection;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // 1. First, connect to the MySQL server to ensure DB exists
                try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                     Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
                }

                // 2. Connect to the specific database
                connection = DriverManager.getConnection(URL + DB_NAME, USER, PASSWORD);
                initializeDatabase(connection);
            } catch (SQLException e) {
                System.err.println("Database Connection Failed: " + e.getMessage());
                throw e;
            }
        }
        return connection;
    }

    private static void initializeDatabase(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {

            // Users table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id          VARCHAR(50) PRIMARY KEY,
                    username    VARCHAR(50) UNIQUE NOT NULL,
                    password_hash VARCHAR(255) NOT NULL,
                    role        VARCHAR(20) NOT NULL DEFAULT 'CASHIER',
                    full_name   VARCHAR(100) NOT NULL,
                    active      TINYINT NOT NULL DEFAULT 1,
                    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            // Products table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS products (
                    id           VARCHAR(50) PRIMARY KEY,
                    name         VARCHAR(100) NOT NULL,
                    category     VARCHAR(50) NOT NULL,
                    fabric_type  VARCHAR(50),
                    size         VARCHAR(20),
                    qty_on_hand  INT NOT NULL DEFAULT 0,
                    unit_price   DOUBLE NOT NULL DEFAULT 0.0,
                    description  TEXT,
                    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            // Customers table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS customers (
                    id             VARCHAR(50) PRIMARY KEY,
                    name           VARCHAR(100) NOT NULL,
                    email          VARCHAR(100),
                    phone          VARCHAR(20),
                    total_spend    DOUBLE NOT NULL DEFAULT 0.0,
                    loyalty_points INT NOT NULL DEFAULT 0,
                    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            // Orders table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS orders (
                    order_id     VARCHAR(50) PRIMARY KEY,
                    date         VARCHAR(50) NOT NULL,
                    customer_id  VARCHAR(50),
                    total_amount DOUBLE NOT NULL DEFAULT 0.0,
                    discount     DOUBLE NOT NULL DEFAULT 0.0,
                    staff_id     VARCHAR(50) NOT NULL,
                    status       VARCHAR(20) NOT NULL DEFAULT 'COMPLETED',
                    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (customer_id) REFERENCES customers(id),
                    FOREIGN KEY (staff_id)    REFERENCES users(id)
                )
            """);

            // Order items table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS order_items (
                    id         VARCHAR(50) PRIMARY KEY,
                    order_id   VARCHAR(50) NOT NULL,
                    product_id VARCHAR(50) NOT NULL,
                    qty        INT NOT NULL DEFAULT 1,
                    unit_price DOUBLE NOT NULL,
                    subtotal   DOUBLE NOT NULL,
                    FOREIGN KEY (order_id)   REFERENCES orders(order_id),
                    FOREIGN KEY (product_id) REFERENCES products(id)
                )
            """);

            // Seed default admin user
            var rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM users");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.execute("""
                    INSERT INTO users (id, username, password_hash, role, full_name)
                    VALUES (
                        'USR-0001',
                        'admin',
                        '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9',
                        'ADMIN',
                        'System Administrator'
                    )
                """);
            }

            // Seed Dummy Products if empty or low
            rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM products");
            if (rs.next() && rs.getInt(1) < 5) {
                stmt.execute("DELETE FROM products"); // Clear old small set
                stmt.execute("""
                    INSERT INTO products (id, name, category, fabric_type, size, qty_on_hand, unit_price, description)
                    VALUES
                    ('PRD-1001', 'Signature Silk Kurta', 'Menswear', 'Pure Silk', 'M', 15, 8500.00, 'Hand-stitched luxury silk kurta with gold embroidery'),
                    ('PRD-1002', 'Linen Evening Trouser', 'Menswear', 'Premium Linen', 'L', 20, 5200.00, 'Breathable linen trousers for formal evening wear'),
                    ('PRD-1003', 'Velvet Gala Blazer', 'Menswear', 'Velvet', 'XL', 5, 12000.00, 'Deep maroon velvet blazer with silk lining'),
                    ('PRD-1004', 'Slim Fit Cotton Shirt', 'Menswear', 'Cotton', 'M', 25, 4500.00, 'Classic white slim fit shirt in egyptian cotton'),
                    ('PRD-2001', 'Chiffon Bridal Saree', 'Womenswear', 'Chiffon', 'Free Size', 8, 25000.00, 'Exquisite hand-worked bridal saree with Swarovski crystals'),
                    ('PRD-2002', 'Embroidered Kaftan', 'Womenswear', 'Georgette', 'L', 12, 9500.00, 'Elegant flowy kaftan with intricate neck embroidery'),
                    ('PRD-2003', 'Cotton Summer Wrap', 'Womenswear', 'Egyptian Cotton', 'S', 25, 4800.00, 'Lightweight egyptian cotton wrap dress for summer'),
                    ('PRD-2004', 'Silk Evening Gown', 'Womenswear', 'Silk', 'M', 6, 18500.00, 'Floor-length silk gown with pleated detailing'),
                    ('PRD-3001', 'Gold Plated Cufflinks', 'Accessories', 'Metal', 'NA', 30, 3500.00, '24K gold plated designer cufflinks'),
                    ('PRD-3002', 'Silk Pocket Square', 'Accessories', 'Silk', 'NA', 50, 1800.00, 'Vibrant silk pocket square with paisley print'),
                    ('PRD-3003', 'Handcrafted Leather Belt', 'Accessories', 'Leather', '34', 15, 4200.00, 'Genuine italian leather belt with brass buckle'),
                    ('PRD-4001', 'Velvet Tunic (Kids)', 'Kids', 'Velvet', '06', 10, 3200.00, 'Miniature velvet tunic for children (Ages 4-6)'),
                    ('PRD-4002', 'Linen Shorts (Kids)', 'Kids', 'Linen', '08', 18, 2800.00, 'Casual linen shorts for boys'),
                    ('PRD-1005', 'Cashmere Wool Overcoat', 'Menswear', 'Cashmere', 'L', 4, 15000.00, 'Ultra-premium cashmere wool blend winter overcoat'),
                    ('PRD-2005', 'Designer Clutch Bag', 'Womenswear', 'Synthetic', 'NA', 10, 6500.00, 'Sparkling evening clutch with detachable chain')
                """);
            }

            // Seed Dummy Customers if empty or low
            rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM customers");
            if (rs.next() && rs.getInt(1) < 3) {
                stmt.execute("DELETE FROM customers");
                stmt.execute("""
                    INSERT INTO customers (id, name, email, phone, total_spend, loyalty_points)
                    VALUES
                    ('CST-5001', 'Johnathan Smith', 'john@example.com', '0771234567', 15000.00, 150),
                    ('CST-5002', 'Sarah Wijesinghe', 'sarah@example.com', '0719876543', 45000.00, 450),
                    ('CST-5003', 'Rohan Perera', 'rohan@example.com', '0723456789', 5200.00, 52),
                    ('CST-5004', 'Amara Gunawardena', 'amara@example.com', '0761239876', 12500.00, 125),
                    ('CST-5005', 'David de Silva', 'david@example.com', '0777112233', 0.00, 0),
                    ('CST-5006', 'Fathima Rizvi', 'fathima@example.com', '0711122334', 8500.00, 85)
                """);
            }

            // Seed a larger set of Dummy Orders
            rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM orders");
            if (rs.next() && rs.getInt(1) < 2) {
                stmt.execute("DELETE FROM order_items");
                stmt.execute("DELETE FROM orders");
                String today = java.time.LocalDate.now().toString();
                String yesterday = java.time.LocalDate.now().minusDays(1).toString();
                
                stmt.execute(String.format("""
                    INSERT INTO orders (order_id, date, customer_id, total_amount, discount, staff_id, status)
                    VALUES
                    ('ORD-9001', '%s 10:30:00', 'CST-5002', 25000.00, 0.00, 'USR-0001', 'COMPLETED'),
                    ('ORD-9002', '%s 14:15:00', 'CST-5001', 8500.00, 500.00, 'USR-0001', 'COMPLETED'),
                    ('ORD-9003', '%s 09:45:00', 'CST-5003', 5200.00, 0.00, 'USR-0001', 'COMPLETED'),
                    ('ORD-9004', '%s 11:00:00', 'CST-5004', 12500.00, 0.00, 'USR-0001', 'COMPLETED'),
                    ('ORD-9005', '%s 16:30:00', 'CST-5006', 4500.00, 0.00, 'USR-0001', 'COMPLETED')
                """, today, today, yesterday, yesterday, yesterday));

                stmt.execute("""
                    INSERT INTO order_items (id, order_id, product_id, qty, unit_price, subtotal)
                    VALUES
                    ('ITEM-7001', 'ORD-9001', 'PRD-2001', 1, 25000.00, 25000.00),
                    ('ITEM-7002', 'ORD-9002', 'PRD-1001', 1, 8500.00, 8500.00),
                    ('ITEM-7003', 'ORD-9003', 'PRD-1002', 1, 5200.00, 5200.00),
                    ('ITEM-7004', 'ORD-9004', 'PRD-2002', 1, 9500.00, 9500.00),
                    ('ITEM-7005', 'ORD-9004', 'PRD-1004', 1, 3000.00, 3000.00),
                    ('ITEM-7006', 'ORD-9005', 'PRD-1004', 1, 4500.00, 4500.00)
                """);
            }
        }
    }

    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
