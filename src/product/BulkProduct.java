package product;

public class BulkProduct extends Product {
    private int bulkThreshold;
    private int discountPercent;

    public BulkProduct(String id, String name, double basePrice, int bulkThreshold, int discountPercent) {
        super(id, name, basePrice);
        if (bulkThreshold < 2) {
            throw new IllegalArgumentException("bulk threshold must be at least 2");
        }
        this.bulkThreshold = bulkThreshold;
        if (discountPercent <= 0 || discountPercent > 50) {
            throw new IllegalArgumentException("discount percent Must be greater than 0 and at most 50");
        }
        this.discountPercent = discountPercent;
    }

    @Override
    public double calculateItemTotal(int quantity) {
        validateQuantity(quantity);
        double total = getBasePrice() * quantity;
        if (quantity >= bulkThreshold) {
            return total - (discountPercent / 100.0) * total;
        }
        return total;
    }

    @Override
    public String getPricingNote() {
        return discountPercent + "% off when buying " + bulkThreshold + " or more";
    }

}
