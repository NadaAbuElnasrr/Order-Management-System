import order.Order;
import product.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Store {
    private final List<Product> catalog;
    private final List<Order> orders;
    private int nextOrderNumber;

    public Store() {
        this.catalog = new ArrayList<>();
        this.orders = new ArrayList<>();
        this.nextOrderNumber = 1001;
        loadCatalog();
    }

    private void loadCatalog() {
        catalog.add(new RegularProduct("P1", "Wireless Mouse", 350.00));
        catalog.add(new BulkProduct("P2", "USB-C Cable", 120.00, 5, 10));
        catalog.add(new FragileProduct("P3", "Glass Vase", 480.00, 30.00));
        catalog.add(new BulkProduct("P4", "Notebook A5", 45.00, 10, 15));
        catalog.add(new RegularProduct("P5", "Desk Lamp", 900.00));
        catalog.add(new FragileProduct("P6", "Ceramic Mug Set", 260.00, 20.00));
    }

    public List<Product> getCatalog() {
        return Collections.unmodifiableList(catalog);
    }

    public Product findProduct(String productId) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        if (productId.isBlank()) {
            throw new IllegalArgumentException("Product ID cannot be blank");
        }
        for (Product product : catalog) {
            if (product.getId().equalsIgnoreCase(productId.trim())) {
                return product;
            }
        }
        throw new IllegalArgumentException("Product not found: " + productId);
    }

    public Order createOrder(String customerName) {
        String orderId = "ORD-" + nextOrderNumber;
        Order order = new Order(orderId, customerName);
        orders.add(order);
        nextOrderNumber++;
        return order;
    }

    public Order findOrder(String orderId) {
        if (orderId == null) {
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        if (orderId.isBlank()) {
            throw new IllegalArgumentException("Order ID cannot be blank");
        }
        for (Order order : orders) {
            if (order.getOrderId().equalsIgnoreCase(orderId.trim())) {
                return order;
            }
        }
        throw new IllegalArgumentException("Order not found: " + orderId);
    }

    public List<Order> getAllOrders() {
        return Collections.unmodifiableList(orders);
    }
}
