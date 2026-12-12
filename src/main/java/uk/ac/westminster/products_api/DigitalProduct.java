package uk.ac.westminster.products_api;

public class DigitalProduct extends Product implements Discountable {

    private  String downloadURL;
    private  double fileSizeMB;
    private double discountedPrice;

    public DigitalProduct(){}

    public  DigitalProduct(Long id, String name, double price, String downloadURL, double fileSizeMB) {
        super(id, name, price);
        this.downloadURL = downloadURL;
        this.fileSizeMB = fileSizeMB;
        this.discountedPrice = price;
    }

    @Override
    public String getSummary() {
        return "Digital: " + getName()
                + " | Download: " + downloadURL;
    }

    @Override
    public void applyDiscount(double rate) {
        if (rate < 0 || rate > 0.20) {
            throw new IllegalArgumentException("Discount must be between 0 and 20%");
        }
        this.discountedPrice = getPrice() * (1 - rate);
    }

    @Override
    public double getDiscountedPrice() {
        return discountedPrice;
    }

    public String getDownloadURL() {
        return downloadURL;
    }

    public double getFileSizeMB() {
        return fileSizeMB;
    }
}
