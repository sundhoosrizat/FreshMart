import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DeliveryOrder {
    public record OrderItem(
            String productId,
            String name,
            Category category,
            BigDecimal unitPrice,
            int quantity
    ) {
        public BigDecimal lineTotal() {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }

    private final String orderId;
    private final Customer customer;
    private final List<OrderItem> items;
    private final LocalDate deliveryDate;
    private final String timeSlot;
    private final Map<Product, Integer> reservedStock;
    private final Set<OrderObserver> observers = new LinkedHashSet<>();
    private OrderState state;

    private DeliveryOrder(Builder builder, List<OrderItem> items) {
        this.orderId = builder.orderId;
        this.customer = builder.customer;
        this.items = List.copyOf(items);
        this.deliveryDate = builder.deliveryDate;
        this.timeSlot = builder.timeSlot;
        this.reservedStock = Map.copyOf(builder.items);
        this.state = OrderState.PLACED;
    }

    public String getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public String getStatus() {
        return state.getDisplayName();
    }

    public void subscribe(OrderObserver observer) {
        if (observers.add(observer)) {
            // A new subscriber receives the order's current status immediately.
            observer.onOrderStatusChanged(orderId, state);
        }
    }

    private void changeState(OrderState nextState) {
        state = nextState;

        for (OrderObserver observer : observers) {
            observer.onOrderStatusChanged(orderId, state);
        }
    }

    public void advanceStatus() {
        changeState(state.advance());
    }

    public void cancel() {
        // The current state decides whether cancellation is allowed.
        OrderState nextState = state.cancel();
        Map<Product, Integer> restoredQuantities = new LinkedHashMap<>();

        for (Map.Entry<Product, Integer> entry : reservedStock.entrySet()) {
            Product product = entry.getKey();
            int orderedQuantity = entry.getValue();

            try {
                int newQuantity = Math.addExact(
                        product.getStockQuantity(), orderedQuantity
                );
                restoredQuantities.put(product, newQuantity);
            } catch (ArithmeticException e) {
                throw new IllegalStateException(
                        "Cannot restore stock for " + product.getName()
                                + ". The resulting quantity is too large."
                );
            }
        }

        for (Map.Entry<Product, Integer> entry : restoredQuantities.entrySet()) {
            entry.getKey().setStockQuantity(entry.getValue());
        }

        // Notify the customer after stock has been restored.
        changeState(nextState);
    }

    public BigDecimal getProductTotal() {
        BigDecimal total = BigDecimal.ZERO;

        for (OrderItem item : items) {
            total = total.add(item.lineTotal());
        }

        return total;
    }

    public static class Builder {
        private final String orderId;
        private Customer customer;
        private Map<Product, Integer> items = Map.of();
        private LocalDate deliveryDate;
        private String timeSlot;

        public Builder(String orderId) {
            this.orderId = orderId;
        }

        public Builder customer(Customer customer) {
            this.customer = customer;
            return this;
        }

        public Builder items(Map<Product, Integer> items) {
            this.items = new LinkedHashMap<>(items);
            return this;
        }

        public Builder deliveryDate(LocalDate deliveryDate) {
            this.deliveryDate = deliveryDate;
            return this;
        }

        public Builder timeSlot(String timeSlot) {
            this.timeSlot = timeSlot;
            return this;
        }

        public DeliveryOrder build() {
            if (customer == null) {
                throw new IllegalArgumentException(
                        "A registered customer is required."
                );
            }

            if (items.isEmpty()) {
                throw new IllegalArgumentException("Please add a product first.");
            }

            if (deliveryDate == null || !deliveryDate.isAfter(LocalDate.now())) {
                throw new IllegalArgumentException(
                        "Choose a delivery date after today."
                );
            }

            if (timeSlot == null || timeSlot.isBlank()) {
                throw new IllegalArgumentException("Choose a delivery time slot.");
            }

            List<OrderItem> orderItems = new ArrayList<>();
            Map<Category, BigDecimal> subtotals = new EnumMap<>(Category.class);

            for (Map.Entry<Product, Integer> entry : items.entrySet()) {
                Product product = entry.getKey();
                int quantity = entry.getValue();

                if (!"In Stock".equals(product.getStockStatus())) {
                    throw new IllegalArgumentException(
                            product.getName() + " must be In Stock to place the order."
                    );
                }

                if (quantity < 1 || quantity > product.getStockQuantity()) {
                    throw new IllegalArgumentException(
                            "Invalid quantity for " + product.getName() + "."
                    );
                }

                OrderItem item = new OrderItem(
                        product.getId(),
                        product.getName(),
                        product.getCategory(),
                        product.getUnitPrice(),
                        quantity
                );

                orderItems.add(item);
                subtotals.merge(item.category(), item.lineTotal(), BigDecimal::add);
            }

            for (Map.Entry<Category, BigDecimal> entry : subtotals.entrySet()) {
                Category category = entry.getKey();
                BigDecimal minimum = minimumFor(category);

                if (entry.getValue().compareTo(minimum) < 0) {
                    throw new IllegalArgumentException(
                            category.getDisplayName() + " subtotal is LKR "
                                    + entry.getValue().toPlainString()
                                    + ". Minimum required is LKR "
                                    + minimum.toPlainString() + "."
                    );
                }
            }

            return new DeliveryOrder(this, orderItems);
        }

        private BigDecimal minimumFor(Category category) {
            return category.getMinimumOrderValue();
        }
    }
}