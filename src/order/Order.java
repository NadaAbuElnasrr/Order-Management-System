package order;

import payment.PaymentMethod;
import product.Product;
import java.util.ArrayList;
import java.util.List;
public class Order {
    private final String orderId;
    private final String customerName;
    private List<OrderItem> items = new ArrayList<OrderItem>();
    private OrderStatus status;
    private String paymentMethodName;
    private double paymentFee;
    private double amountPaid;

    public Order(String orderId, String customerName) {
        this.orderId = orderId;
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be null or blank");
        }
        this.customerName = customerName.trim();
        status = OrderStatus.PENDING;
        paymentMethodName = "";
        paymentFee = 0;
        amountPaid = 0;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getPaymentMethodName() {
        return paymentMethodName;
    }

    public double getPaymentFee() {
        return paymentFee;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public OrderItem addItem(Product product, int quantity) {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Items can only be changed while the order is PENDING. Current status: " + status
            );
        }

        if (product == null) {
            throw new IllegalArgumentException("Product must not be null");
        }

        if (quantity < 1 || quantity > 50) {
            throw new IllegalArgumentException("Quantity must be between 1 and 50");
        }
        for (OrderItem item : items) {
            String itemId = item.getProduct().getId();
            if (itemId.equalsIgnoreCase(product.getId())) {
                if (quantity + item.getQuantity() > 50) {
                    throw new IllegalArgumentException("Combined quantity cannot exceed 50");
                }
                item.increaseQuantity(quantity);
                return item;
            }
        }
        items.add(new OrderItem(product, quantity));
        return items.getLast();
    }

    public void removeItem(String productId) {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Items can only be removed from the order while the order is PENDING");
        }
        boolean found = false;
        for (OrderItem item : items) {
            String itemId = item.getProduct().getId();
            if (itemId.equalsIgnoreCase(productId)) {
                items.remove(item);
                found = true;
                break;
            }
        }
        if (!found) {
            throw new IllegalArgumentException("Product " + productId + " is not in order " + orderId);
        }
    }

    public double calculateTotal() {
        double total = 0.0;
        for (OrderItem item : items) {
            total += item.getProduct().calculateItemTotal(item.getQuantity());
        }
        return total;
    }

    public boolean pay(PaymentMethod method) {
        if (method == null) {
            throw new IllegalArgumentException("Payment method must not be null");
        }
        if (!status.canMoveTo(OrderStatus.PAID)) {
            throw new IllegalStateException("Order status can not move to PAID");
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("Can not pay for an empty order");
        }
        double total = calculateTotal();
        double fee = method.calculateFee(total);
        if (!method.pay(total + fee)) {
            return false;
        }
        paymentMethodName = method.getName();
        paymentFee = fee;
        amountPaid = fee + total;
        status = OrderStatus.PAID;
        return true;
    }

    public void ship() {
        if (!status.canMoveTo(OrderStatus.SHIPPED)) {
            throw new IllegalStateException("can not move order " + orderId + " from " + status.toString() + " to SHIPPED");
        }
        status = OrderStatus.SHIPPED;
    }

    public void deliver() {
        if (!status.canMoveTo(OrderStatus.DELIVERED)) {
            throw new IllegalStateException("can not move order " + orderId + " from " + status.toString() + " to DELIVERED");
        }
        status = OrderStatus.DELIVERED;
    }

    public double cancel() {
        if (!status.canMoveTo(OrderStatus.CANCELLED)) {
            throw new IllegalStateException("can not move order " + orderId + " from " + status.toString() + " to CANCELLED");
        }
        OrderStatus previousStatus = status;
        status = OrderStatus.CANCELLED;
        if (previousStatus == OrderStatus.PENDING) {
            return amountPaid;
        } else {
            return calculateTotal();
        }
    }
}
