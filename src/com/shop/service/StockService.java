
package com.shop.service;

import com.shop.model.Product;

public class StockService {

    private ProductService productService;

    public StockService(ProductService productService) {
        this.productService = productService;
    }

    // Add stock
    public void addStock(int id, int quantity) {

        Product p = productService.searchProduct(id);

        if (p == null) {
            System.out.println("Product not found!");
            return;
        }

        if (quantity <= 0) {
            System.out.println("Quantity must be positive!");
            return;
        }

        p.setQuantity(p.getQuantity() + quantity);

        System.out.println("Stock added successfully!");
        System.out.println("Available stock: " + p.getQuantity());
    }

    // Reduce stock
    public void reduceStock(int id, int quantity) {

        Product p = productService.searchProduct(id);

        if (p == null) {
            System.out.println("Product not found!");
            return;
        }

        if (quantity <= 0) {
            System.out.println("Quantity must be positive!");
            return;
        }

        if (quantity > p.getQuantity()) {
            System.out.println("Insufficient stock!");
            return;
        }

        p.setQuantity(p.getQuantity() - quantity);

        System.out.println("Stock reduced successfully!");
        System.out.println("Remaining stock: " + p.getQuantity());
    }

    // Low stock alert
    public void checkLowStock() {

        boolean found = false;

        for (Product p : productService.getAllProducts()) {

            if (p.getQuantity() <= p.getMinimumStockLevel()) {

                System.out.println(
                        p.getProductName() +
                                " - Low Stock: " + p.getQuantity()
                );

                found = true;
            }
        }

        if (!found) {
            System.out.println("All products have sufficient stock.");
        }
    }
}
