package com.techverito.crud.service;

import com.techverito.crud.model.Product;
import com.techverito.crud.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public Product create(String name, double price, int quantity) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be empty.");
        if (price < 0) throw new IllegalArgumentException("Price cannot be negative.");
        if (quantity < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
        return repository.save(new Product(0, name.trim(), price, quantity));
    }

    public List<Product> getAll(Double minPrice, Double maxPrice) {
        if (minPrice != null && minPrice < 0) throw new IllegalArgumentException("minPrice cannot be negative.");
        if (maxPrice != null && maxPrice < 0) throw new IllegalArgumentException("maxPrice cannot be negative.");
        if (minPrice != null && maxPrice != null && minPrice > maxPrice)
            throw new IllegalArgumentException("minPrice cannot be greater than maxPrice.");

        List<Product> products = getAll();
        if (minPrice == null && maxPrice == null) return products;

        double finalMinPrice = minPrice == null ? Double.NEGATIVE_INFINITY : minPrice;
        double finalMaxPrice = maxPrice == null ? Double.POSITIVE_INFINITY : maxPrice;
        return products.stream()
                .filter(p -> p.getPrice() >= finalMinPrice && p.getPrice() <= finalMaxPrice)
                .toList();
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

    public int exportProductsToCsv(String csvFilePath) throws IOException {
        List<Product> products = getAll();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(csvFilePath))) {
            writer.write("id,name,price,quantity");
            writer.newLine();
            for (Product p : products) {
                writer.write(p.getId() + "," + toCsv(p.getName()) + "," + p.getPrice() + "," + p.getQuantity());
                writer.newLine();
            }
        }
        return products.size();
    }

    private String toCsv(String value) {
        if (value == null) return "";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
