@FunctionalInterface
public interface OrderObserver {
    void onOrderStatusChanged(String orderId, OrderState currentState);
}