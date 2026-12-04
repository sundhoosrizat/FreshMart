public enum OrderState {
    PLACED("Placed") {
        @Override
        public OrderState advance() {
            return OUT_FOR_DELIVERY;
        }

        @Override
        public OrderState cancel() {
            return CANCELLED;
        }
    },

    OUT_FOR_DELIVERY("Out for Delivery") {
        @Override
        public OrderState advance() {
            return DELIVERED;
        }
    },

    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    private final String displayName;

    OrderState(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public OrderState advance() {
        throw new IllegalStateException(
                "Order status is already " + displayName
                        + ". It cannot move to another delivery stage."
        );
    }

    public OrderState cancel() {
        throw new IllegalStateException(
                "Cannot cancel this order. Current status - " + displayName
        );
    }
}