public class Customer implements OrderObserver {
    private final String nic;
    private final String fullName;
    private final String contactNumber;
    private final String deliveryAddress;
    private final String email;

    public Customer(String nic, String fullName, String contactNumber,
                    String deliveryAddress, String email) {
        this.nic = nic;
        this.fullName = fullName;
        this.contactNumber = contactNumber;
        this.deliveryAddress = deliveryAddress;
        this.email = email;
    }

    public String getNic() {
        return nic;
    }

    public String getFullName() {
        return fullName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public void onOrderStatusChanged(String orderId, OrderState currentState) {
        System.out.println();
        System.out.println("Customer Notification - " + fullName);
        System.out.println("Order ID - " + orderId);
        System.out.println("Status - " + currentState.getDisplayName());
        System.out.println();
    }
}