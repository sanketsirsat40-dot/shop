
package com.shop.service;

import com.shop.model.Product;
import java.util.ArrayList;

public class ProductService {

    private ArrayList<Product> products = new ArrayList<>();

    // Add product
    public void addProduct(Product product) {

        for (Product p : products) {
            if (p.getProductId() == product.getProductId()) {
                System.out.println("Product ID already exists!");
                return;
            }
        }

        products.add(product);
        System.out.println("Product added successfully!");
    }

    // View products
    public void viewProducts() {

        if (products.isEmpty()) {
            System.out.println("No products available!");
            return;
        }

        for (Product p : products) {
            p.displayProduct();
        }
    }

    // Search product
    public Product searchProduct(int id) {

        for (Product p : products) {
            if (p.getProductId() == id) {
                return p;
            }
        }

        return null;
    }

    // Update product
    public void updateProduct(int id, String name,
                              String category, double purchasePrice,
                              double sellingPrice, int minimumStock) {

        Product p = searchProduct(id);

        if (p == null) {
            System.out.println("Product not found!");
            return;
        }

        p.setProductName(name);
        p.setCategory(category);
        p.setPurchasePrice(purchasePrice);
        p.setSellingPrice(sellingPrice);
        p.setMinimumStockLevel(minimumStock);

        System.out.println("Product updated successfully!");
    }

    // Delete product
    public void deleteProduct(int id) {

        Product p = searchProduct(id);

        if (p == null) {
            System.out.println("Product not found!");
            return;
        }

        products.remove(p);
        System.out.println("Product deleted successfully!");
    }

    // Get all products
    public ArrayList<Product> getAllProducts() {
        return products;
    }
}
