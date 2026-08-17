package com.techverito.crud.repository;

import com.techverito.crud.model.Product;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ProductRepository {

    private final List<Product> products = new ArrayList<>();
    private int nextId = 1;

    public Product save(Product product) {
        product.setId(nextId++);
        products.add(product);
        return product;
    }

    public List<Product> findAll() {
        return new ArrayList<>(products);
    }

    public Optional<Product> findById(int id) {
        return products.stream().filter(p -> p.getId() == id).findFirst();
    }

    public boolean update(int id, String name, double price, int quantity) {
        Optional<Product> found = findById(id);
        found.ifPresent(p -> {
            p.setName(name);
            p.setPrice(price);
            p.setQuantity(quantity);
        });
        return found.isPresent();
    }

    public boolean delete(int id) {
        return products.removeIf(p -> p.getId() == id);
    }
}
