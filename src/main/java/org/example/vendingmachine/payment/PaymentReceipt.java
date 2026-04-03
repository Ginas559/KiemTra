package org.example.vendingmachine.payment;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class PaymentReceipt {
    private final String methodName;
    private final BigDecimal amountDue;
    private final BigDecimal amountTendered;
    private final BigDecimal change;
    private final boolean approved;
    private final String message;

    public PaymentReceipt(String methodName, BigDecimal amountDue, BigDecimal amountTendered,
                          BigDecimal change, boolean approved, String message) {
        this.methodName = requireText(methodName, "methodName");
        this.amountDue = normalize(amountDue, "amountDue");
        this.amountTendered = normalize(amountTendered, "amountTendered");
        this.change = normalize(change, "change");
        this.approved = approved;
        this.message = requireText(message, "message");
    }

    public String getMethodName() {
        return methodName;
    }

    public BigDecimal getAmountDue() {
        return amountDue;
    }

    public BigDecimal getAmountTendered() {
        return amountTendered;
    }

    public BigDecimal getChange() {
        return change;
    }

    public boolean isApproved() {
        return approved;
    }

    public String getMessage() {
        return message;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    private static BigDecimal normalize(BigDecimal value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " must not be null");
        }
        if (value.signum() < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative");
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return "PaymentReceipt{" +
                "methodName='" + methodName + '\'' +
                ", amountDue=" + amountDue +
                ", amountTendered=" + amountTendered +
                ", change=" + change +
                ", approved=" + approved +
                ", message='" + message + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        PaymentReceipt that = (PaymentReceipt) obj;
        return approved == that.approved
                && methodName.equals(that.methodName)
                && amountDue.equals(that.amountDue)
                && amountTendered.equals(that.amountTendered)
                && change.equals(that.change)
                && message.equals(that.message);
    }

    @Override
    public int hashCode() {
        return Objects.hash(methodName, amountDue, amountTendered, change, approved, message);
    }
}

