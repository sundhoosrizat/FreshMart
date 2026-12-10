import java.math.BigDecimal;
import java.math.RoundingMode;

public interface PricingStrategy {
    BigDecimal DISCOUNT_THRESHOLD = new BigDecimal("10000.00");

    BigDecimal getMinimumOrderValue();

    BigDecimal getDeliveryFee();

    BigDecimal getDiscountRate();

    BigDecimal getTaxRate();

    default BigDecimal calculateDiscount(BigDecimal orderProductTotal,
                                         BigDecimal categorySubtotal) {
        if (orderProductTotal.compareTo(DISCOUNT_THRESHOLD) <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }

        return categorySubtotal.multiply(getDiscountRate())
                .setScale(2, RoundingMode.HALF_UP);
    }

    default BigDecimal calculateTax(BigDecimal taxableAmount) {
        return taxableAmount.multiply(getTaxRate())
                .setScale(2, RoundingMode.HALF_UP);
    }
}