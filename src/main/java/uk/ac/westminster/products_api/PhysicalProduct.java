package uk.ac.westminster.products_api;

// A PhysicalProduct IS-A Product because it is an item the shop sells with an id, a name and a price, and it can be used anywhere a Product is expected.
// A ShoppingCart is NOT a Product, because a cart contains products rather than being one, so that is a HAS-A relationship and needs a field, not extends.

public class PhysicalProduct extends Product{
    private double weightKg;
    private String dimensions;

    public PhysicalProduct(){}

    public PhysicalProduct(Long id, String name, double price, double weightKg, String dimensions) {
        super(id, name, price);
        this.weightKg = weightKg;
        this.dimensions = dimensions;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public String getDimensions() {
        return dimensions;
    }
}
