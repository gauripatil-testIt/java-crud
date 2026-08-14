package com.techverito.crud.ui;

import com.techverito.crud.model.Product;
import com.techverito.crud.service.ProductService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class ConsoleMenu {

    private final ProductService service = new ProductService();
    private final Scanner scanner = new Scanner(System.in);

    private static final String HEADER =
            "+------+----------------------+-----------+----------+\n" +
            "| ID   | Name                 | Price     | Quantity |\n" +
            "+------+----------------------+-----------+----------+";
    private static final String DIVIDER =
            "+------+----------------------+-----------+----------+";

    public void run() {
        System.out.println("=== Product CRUD Application ===");
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choice: ");
            switch (choice) {
                case 1 -> createProduct();
                case 2 -> listProducts();
                case 3 -> viewProduct();
                case 4 -> updateProduct();
                case 5 -> deleteProduct();
                case 6 -> exportProductsToCsv();
                case 7 -> { System.out.println("Goodbye!"); running = false; }
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }

    private void printMenu() {
        System.out.println("""

                1. Create product
                2. List all products
                3. View product by ID
                4. Update product
                5. Delete product
                6. Export products to CSV
                7. Exit""");
    }

    private void createProduct() {
        System.out.println("\n-- Create Product --");
        String name = readString("Name: ");
        double price = readDouble("Price: ");
        int quantity = readInt("Quantity: ");
        try {
            Product p = service.create(name, price, quantity);
            System.out.println("Created: " + p.getName() + " (ID: " + p.getId() + ")");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void listProducts() {
        System.out.println("\n-- All Products --");
        List<Product> products = service.getAll();
        if (products.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        System.out.println(HEADER);
        products.forEach(p -> System.out.println(p + "\n" + DIVIDER));
    }

    private void viewProduct() {
        System.out.println("\n-- View Product --");
        int id = readInt("Product ID: ");
        Optional<Product> product = service.getById(id);
        if (product.isPresent()) {
            System.out.println(HEADER);
            System.out.println(product.get() + "\n" + DIVIDER);
        } else {
            System.out.println("Product with ID " + id + " not found.");
        }
    }

    private void updateProduct() {
        System.out.println("\n-- Update Product --");
        int id = readInt("Product ID to update: ");
        if (service.getById(id).isEmpty()) {
            System.out.println("Product with ID " + id + " not found.");
            return;
        }
        String name = readString("New name: ");
        double price = readDouble("New price: ");
        int quantity = readInt("New quantity: ");
        try {
            boolean updated = service.update(id, name, price, quantity);
            System.out.println(updated ? "Product updated." : "Update failed.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void deleteProduct() {
        System.out.println("\n-- Delete Product --");
        int id = readInt("Product ID to delete: ");
        boolean deleted = service.delete(id);
        System.out.println(deleted ? "Product deleted." : "Product with ID " + id + " not found.");
    }

    private void exportProductsToCsv() {
        System.out.println("\n-- Export Products to CSV --");
        String path = readString("CSV file path (e.g., products.csv): ");
        if (path == null || path.isBlank()) {
            System.out.println("Error: CSV file path cannot be empty.");
            return;
        }
        try {
            int exported = service.exportProductsToCsv(path.trim());
            System.out.println("Exported " + exported + " product(s) to: " + path.trim());
        } catch (Exception e) {
            System.out.println("Error exporting CSV: " + e.getMessage());
        }
    }

    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                return val;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double val = Double.parseDouble(scanner.nextLine().trim());
                return val;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
