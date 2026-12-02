package ru.edu.pr07;

public class Product {
    private final String id;
    private final String name;
    private final double price;

    public Product(String id, String name, double price) {
        // R1: id не null и не blank
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id is null or blank");
        }
        // R2: name не null и не blank
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name is null or blank");
        }
        // R3: price > 0
        if (price <= 0) {
            throw new IllegalArgumentException("price must be > 0, got " + price);
        }
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
}