package com.techverito.crud.service;

import com.techverito.crud.model.Product;
import com.techverito.crud.repository.ProductRepository;

import java.util.List;
import java.util.Optional;

public class ProductService {

    private final ProductRepository repository = new ProductRepository();

    public Product create(String name, double price, int quantity) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be empty.");
        if (price < 0) throw new IllegalArgumentException("Price cannot be negative.");
        if (quantity < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
        return repository.save(new Product(0, name.trim(), price, quantity));
    }

    public List<Product> getAll() {
        return repository.findAll();
    }

    public Optional<Product> getById(int id) {
        return repository.findById(id);
    }

    public boolean update(int id, String name, double price, int quantity) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be empty.");
        if (price < 0) throw new IllegalArgumentException("Price cannot be negative.");
        if (quantity < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
        return repository.update(id, name.trim(), price, quantity);
    }

    public boolean delete(int id) {
        return repository.delete(id);
    }
}
