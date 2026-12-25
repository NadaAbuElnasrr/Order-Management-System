import order.Order;
import order.OrderItem;
import payment.CardPayment;
import payment.CashOnDelivery;
import payment.PaymentMethod;
import payment.WalletPayment;
import product.Product;

void main() {
    Store store = new Store();
    Scanner scanner = new Scanner(System.in);

    while (true) {
        printMenu();
        String input = scanner.nextLine().trim();

        int choice;
        try {
            choice = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            IO.println("Error: Please enter a valid number.");
            continue;
        }

        if (choice == 0) {
            IO.println("Goodbye!");
            break;
        }

        try {
            switch (choice) {
                case 1 -> viewProducts(store);
                case 2 -> createOrder(store, scanner);
                case 3 -> addProductToOrder(store, scanner);
                case 4 -> removeProductFromOrder(store, scanner);
                case 5 -> viewOrderDetails(store, scanner);
                case 6 -> payForOrder(store, scanner);
                case 7 -> shipOrder(store, scanner);
                case 8 -> deliverOrder(store, scanner);
                case 9 -> cancelOrder(store, scanner);
                case 10 -> viewAllOrders(store);
                default -> IO.println("Error: Invalid option. Please choose a number from the menu.");
            }
        } catch (NumberFormatException e) {
            IO.println("Error: Please enter a valid number.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            IO.println("Error: " + e.getMessage());
        }
    }

    scanner.close();
}

private static void printMenu() {
    IO.println();
    IO.println("ShopEase Order Manager");
    IO.println("1. View products");
    IO.println("2. Create new order");
    IO.println("3. Add product to order");
    IO.println("4. Remove product from order");
    IO.println("5. View order details");
    IO.println("6. Pay for order");
    IO.println("7. Ship order");
    IO.println("8. Mark order as delivered");
    IO.println("9. Cancel order");
    IO.println("10. View all orders");
    IO.println("0. Exit");
    IO.print("Choose an option: ");
}

private static void viewProducts(Store store) {
    IO.println("Product Catalog");
    for (Product p : store.getCatalog()) {
        IO.println("ID: " + p.getId());
        IO.println("Name: " + p.getName());
        IO.println("Price: " + String.format("%.2f", p.getBasePrice()));
        IO.println("Pricing: " + p.getPricingNote());
        IO.println("--------------------");
    }
}

private static void createOrder(Store store, Scanner scanner) {
    IO.print("Customer name: ");
    String name = scanner.nextLine();
    Order order = store.createOrder(name);
    IO.println("Order " + order.getOrderId() + " created for " + order.getCustomerName() + ". Status: " + order.getStatus());
}

private static void addProductToOrder(Store store, Scanner scanner) {
    IO.print("Order ID: ");
    Order order = store.findOrder(scanner.nextLine());

    IO.print("Product ID: ");
    Product product = store.findProduct(scanner.nextLine());

    IO.print("Quantity: ");
    int qty = Integer.parseInt(scanner.nextLine().trim());

    OrderItem item = order.addItem(product, qty);
    IO.println(
            "Added " + qty + " x " + product.getName() + " to " + order.getOrderId()
                    + ". Now: quantity " + item.getQuantity()
                    + ", line total " + String.format("%.2f", item.getTotal())
    );
}

private static void removeProductFromOrder(Store store, Scanner scanner) {
    IO.print("Order ID: ");
    Order order = store.findOrder(scanner.nextLine());

    IO.print("Product ID: ");
    String productId = scanner.nextLine().trim();

    order.removeItem(productId);
    IO.println("Removed " + productId.toUpperCase() + " from " + order.getOrderId() + ". New total: " + String.format("%.2f", order.calculateTotal()));
}

private static void viewOrderDetails(Store store, Scanner scanner) {
    IO.print("Order ID: ");
    Order order = store.findOrder(scanner.nextLine());

    IO.println("Order: " + order.getOrderId());
    IO.println("Customer: " + order.getCustomerName());
    IO.println("Status: " + order.getStatus() + " (" + order.getStatus().getLabel() + ")");

    List<OrderItem> items = order.getItems();
    if (items.isEmpty()) {
        IO.println("(no items yet)");
    } else {
        int index = 1;
        for (OrderItem item : items) {
            IO.println(
                    index++ + " " + item.getProduct().getName()
                            + " | Qty: " + item.getQuantity()
                            + " | Line Total: " + String.format("%.2f", item.getTotal())
            );
        }
    }

    IO.println("Order Total: " + String.format("%.2f", order.calculateTotal()));
    if (order.getPaymentMethodName() != null && !order.getPaymentMethodName().isEmpty()) {
        IO.println("Paid with: " + order.getPaymentMethodName());
        IO.println("Fee: " + String.format("%.2f", order.getPaymentFee()));
        IO.println("Amount charged: " + String.format("%.2f", order.getAmountPaid()));
    }
}

private static void payForOrder(Store store, Scanner scanner) {
    IO.print("Order ID: ");
    Order order = store.findOrder(scanner.nextLine());

    double total = order.calculateTotal();
    IO.println("Order total: " + String.format("%.2f", total));
    IO.println("Payment method: 1. Cash on Delivery 2. Card 3. Wallet");
    IO.print("Choose method: ");
    int methodChoice = Integer.parseInt(scanner.nextLine().trim());

    PaymentMethod method;
    switch (methodChoice) {
        case 1 -> method = new CashOnDelivery();
        case 2 -> {
            IO.print("Card holder name: ");
            String holder = scanner.nextLine();
            IO.print("Card number: ");
            String number = scanner.nextLine();
            IO.print("Available limit: ");
            double limit = Double.parseDouble(scanner.nextLine().trim());
            method = new CardPayment(holder, number, limit);
        }
        case 3 -> {
            IO.print("Phone number: ");
            String phone = scanner.nextLine();
            IO.print("Balance: ");
            double balance = Double.parseDouble(scanner.nextLine().trim());
            method = new WalletPayment(phone, balance);
        }
        default -> throw new IllegalArgumentException("Invalid payment method.");
    }

    double fee = method.calculateFee(total);
    if (order.pay(method)) {
        IO.println("Payment successful with " + method.getName() + ".");
        IO.println(
                "Order total: " + String.format("%.2f", total)
                        + " | Fee: " + String.format("%.2f", fee)
                        + " Amount charged: " + String.format("%.2f", order.getAmountPaid())
        );
        IO.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
    } else {
        IO.println("Payment declined by " + method.getName() + ". Order " + order.getOrderId() + " is still " + order.getStatus() + ".");
    }
}

private static void shipOrder(Store store, Scanner scanner) {
    IO.print("Order ID: ");
    Order order = store.findOrder(scanner.nextLine());
    order.ship();
    IO.println("Order " + order.getOrderId() + " is now SHIPPED.");
}

private static void deliverOrder(Store store, Scanner scanner) {
    IO.print("Order ID: ");
    Order order = store.findOrder(scanner.nextLine());
    order.deliver();
    IO.println("Order " + order.getOrderId() + " is now DELIVERED.");
}

private static void cancelOrder(Store store, Scanner scanner) {
    IO.print("Order ID: ");
    Order order = store.findOrder(scanner.nextLine());
    double fee = order.getPaymentFee();
    double refund = order.cancel();
    IO.println("Order " + order.getOrderId() + " is now CANCELLED.");
    if (refund > 0) {
        IO.println("Refund: " + String.format("%.2f", refund) + " (the payment fee of " + String.format("%.2f", fee) + " is not refunded)");
    } else {
        IO.println("No refund needed.");
    }
}

private static void viewAllOrders(Store store) {
    List<Order> orders = store.getAllOrders();
    if (orders.isEmpty()) {
        IO.println("No orders yet.");
        return;
    }
    IO.println("All Orders");
    for (Order o : orders) {
        IO.println(
                o.getOrderId() + " | " + o.getCustomerName()
                        + " | Lines: " + o.getItems().size()
                        + " | Total: " + String.format("%.2f", o.calculateTotal())
                        + " | Status: " + o.getStatus()
        );
    }
}