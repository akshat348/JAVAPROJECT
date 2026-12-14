package com.productdesk.model;

public class Product {
    private int productId;
    private String productName;
    private String category;
    private boolean returnable;

    public Product(int productId, String productName, String category, boolean returnable) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.returnable = returnable;
    }

    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getCategory() { return category; }
    public boolean isReturnable() { return returnable; }
}
