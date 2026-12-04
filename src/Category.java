import java.math.BigDecimal;

public enum Category implements PricingStrategy {
    VEGETABLES(
            "Vegetables", "2000.00", "300.00", "0.05", "0.05"
    ),
    FRUITS(
            "Fruits", "2500.00", "350.00", "0.05", "0.05"
    ),
    DAIRY(
            "Dairy", "3000.00", "400.00", "0.08", "0.08"
    ),
    HOUSEHOLD_ESSENTIALS(
            "Household Essentials", "4000.00", "500.00", "0.10", "0.10"
    );

    private final String displayName;
    private final BigDecimal minimumOrderValue;
    private final BigDecimal deliveryFee;
    private final BigDecimal discountRate;
    private final BigDecimal taxRate;

    Category(String displayName, String minimumOrderValue, String deliveryFee,
             String discountRate, String taxRate) {
        this.displayName = displayName;
        this.minimumOrderValue = new BigDecimal(minimumOrderValue);
        this.deliveryFee = new BigDecimal(deliveryFee);
        this.discountRate = new BigDecimal(discountRate);
        this.taxRate = new BigDecimal(taxRate);
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public BigDecimal getMinimumOrderValue() {
        return minimumOrderValue;
    }

    @Override
    public BigDecimal getDeliveryFee() {
        return deliveryFee;
    }

    @Override
    public BigDecimal getDiscountRate() {
        return discountRate;
    }

    @Override
    public BigDecimal getTaxRate() {
        return taxRate;
    }
}