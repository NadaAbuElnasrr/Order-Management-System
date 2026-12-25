package payment;

import static java.lang.Character.isDigit;

public class WalletPayment implements PaymentMethod {
    private String phoneNumber;
    private double balance;

    public WalletPayment(String phoneNumber, double balance) {
        if (phoneNumber == null) {
            throw new IllegalArgumentException("Phone number cannot be null");
        }
        if (phoneNumber.length() != 11) {
            throw new IllegalArgumentException("phone number must have 11 digits");
        }
        if (phoneNumber.charAt(0) != '0' || phoneNumber.charAt(1) != '1') {
            throw new IllegalArgumentException("phone number must start with 01");
        }
        for (int i = 0; i < 11; i++) {
            if (!isDigit(phoneNumber.charAt(i))) {
                throw new IllegalArgumentException("phone number must have digits");
            }
        }
        this.phoneNumber = phoneNumber;
        if (balance < 0) {
            throw new IllegalArgumentException("balance must be 0 or more");
        }
        this.balance = balance;
    }

    @Override
    public String getName() {
        return "Wallet " + phoneNumber;
    }

    public double calculateFee(double orderTotal) {
        return 0.0;
    }

    public boolean pay(double amount) {
        if (balance < amount) {
            return false;
        }
        balance -= amount;
        return true;
    }
}
