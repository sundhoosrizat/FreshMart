import java.math.BigDecimal;
import java.math.RoundingMode;

public class Product {
    private static final int LOW_STOCK_LIMIT = 5;

    private final String id;
    private String name;
    private Category category;
    private BigDecimal unitPrice;
    private int stockQuantity;

    public Product(String id, String name, Category category,
                   BigDecimal unitPrice, int stockQuantity) {
        this.id = id;
        setName(name);
        setCategory(category);
        setUnitPrice(unitPrice);
        setStockQuantity(stockQuantity);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name is required.");
        }
        this.name = name.trim();
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Product category is required.");
        }
        this.category = category;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        if (unitPrice == null || unitPrice.signum() <= 0) {
            throw new IllegalArgumentException("Unit price must be above zero.");
        }
        this.unitPrice = unitPrice.setScale(2, RoundingMode.UNNECESSARY);
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }
        this.stockQuantity = stockQuantity;
    }

    public String getStockStatus() {
        if (stockQuantity == 0) {
            return "Out of Stock";
        }
        if (stockQuantity <= LOW_STOCK_LIMIT) {
            return "Low Stock";
        }
        return "In Stock";
    }
}