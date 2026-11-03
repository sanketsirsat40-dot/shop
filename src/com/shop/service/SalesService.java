
package com.shop.service;

import com.shop.model.Product;

public class SalesService {

    private ProductService productService;

    public SalesService(ProductService productService) {
        this.productService = productService;
    }

    // Sell product
    public void sellProduct(int id, int quantity) {

        Product p = productService.searchProduct(id);

        if (p == null) {
            System.out.println("Product not found!");
            return;
        }

        if (quantity <= 0) {
            System.out.println("Invalid quantity!");
            return;
        }

        if (quantity > p.getQuantity()) {
            System.out.println("Insufficient stock!");
            return;
        }

        double total = p.getSellingPrice() * quantity;

        p.setQuantity(p.getQuantity() - quantity);

        System.out.println("\n========== SALES BILL ==========");
        System.out.println("Product: " + p.getProductName());
        System.out.println("Quantity: " + quantity);
        System.out.println("Price: Rs. " + p.getSellingPrice());
        System.out.println("Total: Rs. " + total);
        System.out.println("Remaining Stock: " + p.getQuantity());
        System.out.println("================================");
    }
}
