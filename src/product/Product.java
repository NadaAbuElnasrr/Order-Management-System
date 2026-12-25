package product;

public abstract class Product {
    private final String id;
    private String name;
    private double basePrice;


    public Product(String id, String name, double basePrice) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id cannot be null or empty");
        } else {
            this.id = id;
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be null or empty");
        } else {
            this.name = name;
        }

        if (basePrice <= 0) {
            throw new IllegalArgumentException("Base Price Must be greater than 0");
        } else {
            this.basePrice = basePrice;
        }

    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public abstract double calculateItemTotal(int quantity);

    public abstract String getPricingNote();

    //helper method
    protected void validateQuantity(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
    }
}
