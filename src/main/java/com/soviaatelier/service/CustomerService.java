package com.soviaatelier.service;

import com.soviaatelier.model.Customer;
import com.soviaatelier.repository.CustomerRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class CustomerService {

    private final CustomerRepository repo = new CustomerRepository();

    public List<Customer> getAllCustomers() {
        return repo.findAll();
    }

    public List<Customer> search(String keyword) {
        if (keyword == null || keyword.isBlank()) return getAllCustomers();
        return repo.search(keyword);
    }

    public Optional<Customer> findById(String id) {
        return repo.findById(id);
    }

    public boolean addCustomer(String name, String email, String phone) {
        if (name == null || name.isBlank()) return false;
        Customer c = new Customer();
        c.setId           ("CST-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        c.setName         (name.trim());
        c.setEmail        (email == null ? "" : email.trim());
        c.setPhone        (phone == null ? "" : phone.trim());
        c.setTotalSpend   (0.0);
        c.setLoyaltyPoints(0);
        return repo.save(c);
    }

    public boolean updateCustomer(Customer c) {
        if (c == null || c.getId() == null) return false;
        return repo.save(c);
    }

    public boolean deleteCustomer(String id) {
        return repo.delete(id);
    }

    public boolean recordPurchase(String customerId, double amount) {
        if (customerId == null || customerId.isBlank()) return false;
        return repo.addSpend(customerId, amount);
    }

    public int getTotalCustomers() {
        return repo.countAll();
    }
}
