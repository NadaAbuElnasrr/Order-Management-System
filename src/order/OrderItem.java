package order;

import product.Product;

public class OrderItem {
    private Product product;
    private int quantity;

    public OrderItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("product must not be null");
        }
        this.product = product;
        if (quantity < 1 || quantity > 50) {
            throw new IllegalArgumentException("quantity Must be between 1 and 50");
        }
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getTotal() {
        return product.calculateItemTotal(quantity);
    }

    public void increaseQuantity(int extra) {
        if (extra <= 0 || extra + quantity > 50) {
            throw new IllegalArgumentException("extra must be at least 1 and total must not exceed 50");
        }
        quantity += extra;
    }
}
