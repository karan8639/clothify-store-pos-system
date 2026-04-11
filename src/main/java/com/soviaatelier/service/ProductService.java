package com.soviaatelier.service;

import com.soviaatelier.model.Product;
import com.soviaatelier.repository.ProductRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ProductService {

    private final ProductRepository repo = new ProductRepository();

    public List<Product> getAllProducts() {
        return repo.findAll();
    }

    public List<Product> search(String keyword) {
        if (keyword == null || keyword.isBlank()) return getAllProducts();
        return repo.search(keyword);
    }

    public Optional<Product> findById(String id) {
        return repo.findById(id);
    }

    public boolean addProduct(String name, String category, String fabricType,
                              String size, int qty, double price, String desc) {
        if (name == null || name.isBlank()) return false;
        Product p = new Product();
        p.setId         ("PRD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        p.setName       (name.trim());
        p.setCategory   (category == null ? "General" : category.trim());
        p.setFabricType (fabricType);
        p.setSize       (size);
        p.setQtyOnHand  (Math.max(0, qty));
        p.setUnitPrice  (Math.max(0, price));
        p.setDescription(desc);
        return repo.save(p);
    }

    public boolean updateProduct(Product p) {
        if (p == null || p.getId() == null) return false;
        return repo.save(p);
    }

    public boolean deleteProduct(String id) {
        return repo.delete(id);
    }

    public boolean reduceStock(String productId, int qty) {
        Optional<Product> opt = repo.findById(productId);
        if (opt.isEmpty()) return false;
        Product p = opt.get();
        int newQty = p.getQtyOnHand() - qty;
        if (newQty < 0) return false;
        return repo.updateQty(productId, newQty);
    }

    public int getTotalProducts() {
        return repo.countAll();
    }

    public int getLowStockCount() {
        return repo.countLowStock(5);
    }
}
