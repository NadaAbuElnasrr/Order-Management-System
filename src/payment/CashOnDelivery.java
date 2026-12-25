package payment;

public class CashOnDelivery implements PaymentMethod {

    @Override
    public String getName() {
        return "Cash on Delivery";
    }

    public double calculateFee(double orderTotal) {
        return 25.00;
    }

    public boolean pay(double amount) {
        return amount <= 5000.00;
    }
}
