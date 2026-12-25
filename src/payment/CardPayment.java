package payment;

import static java.lang.Character.isDigit;

public class CardPayment implements PaymentMethod {
    private String cardHolderName;
    private String cardNumber;
    private double availableLimit;

    public CardPayment(String cardHolderName, String cardNumber, double availableLimit) {
        if (cardHolderName == null || cardHolderName.isBlank()) {
            throw new IllegalArgumentException("Card Holder Name cannot be null or blank");
        }
        if (cardNumber.length() != 16) {
            throw new IllegalArgumentException("Card Number cannot be less than 16 characters");
        }
        this.cardHolderName = cardHolderName;
        for (int i = 0; i < cardNumber.length(); i++) {
            if (!isDigit(cardNumber.charAt(i))) {
                throw new IllegalArgumentException("Invalid Card Number");
            }
        }
        this.cardNumber = cardNumber;
        if (availableLimit <= 0) {
            throw new IllegalArgumentException("Available limit must be greater than 0");
        }
        this.availableLimit = availableLimit;
    }

    @Override
    public String getName() {
        return "Card ending " + cardNumber.substring(12, 16);
    }

    public double calculateFee(double orderTotal) {
        return 0.02 * orderTotal;
    }

    public boolean pay(double amount) {
        if (amount <= availableLimit) {
            availableLimit -= amount;
            return true;
        }
        return false;
    }
}
