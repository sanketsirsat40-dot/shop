
package com.shop.model;

public class Product {

    private int productId;
    private String productName;
    private String category;
    private double purchasePrice;
    private double sellingPrice;
    private int quantity;
    private int minimumStockLevel;

    // Default constructor
    public Product() {
    }

    // Parameterized constructor
    public Product(int productId, String productName,
                   String category, double purchasePrice,
                   double sellingPrice, int quantity,
                   int minimumStockLevel) {

        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.purchasePrice = purchasePrice;
        this.sellingPrice = sellingPrice;
        this.quantity = quantity;
        this.minimumStockLevel = minimumStockLevel;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(double purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public double getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(double sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getMinimumStockLevel() {
        return minimumStockLevel;
    }

    public void setMinimumStockLevel(int minimumStockLevel) {
        this.minimumStockLevel = minimumStockLevel;
    }

    public void displayProduct() {

        System.out.println("----------------------------------------");
        System.out.println("Product ID       : " + productId);
        System.out.println("Product Name     : " + productName);
        System.out.println("Category         : " + category);
        System.out.println("Purchase Price   : Rs. " + purchasePrice);
        System.out.println("Selling Price    : Rs. " + sellingPrice);
        System.out.println("Available Stock  : " + quantity);
        System.out.println("Minimum Stock    : " + minimumStockLevel);
        System.out.println("----------------------------------------");
    }

}
