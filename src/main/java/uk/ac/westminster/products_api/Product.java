package uk.ac.westminster.products_api;

public abstract class Product {
    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Price must not be negative");
        }
        this.price = price;
    }

    private Long id;
    private String name;
    private double price;

    public Product() {}

    public Product (Long id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public abstract String getSummary();

    public Long getId() {return id;}
    // Without this getter, Jackson leaves "name" out of the JSON
    public String getName() {return name;}
    public double getPrice() {return price;}
}
