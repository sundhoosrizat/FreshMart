import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Pattern;

public class CustomerMenu {
    private static final Pattern NIC_FORMAT =
            Pattern.compile("(?:[0-9]{12}|[0-9]{9}[VX])");

    private static final Pattern PHONE_FORMAT =
            Pattern.compile("(?:0|\\+94)[1-9][0-9]{8}");

    private static final Pattern EMAIL_FORMAT = Pattern.compile(
            "[A-Za-z0-9_%+\\-]+(?:\\.[A-Za-z0-9_%+\\-]+)*@"
                    + "(?:[A-Za-z0-9](?:[A-Za-z0-9\\-]*[A-Za-z0-9])?\\.)+"
                    + "[A-Za-z]{2,}"
    );

    private final Map<String, Customer> customersByNic = new HashMap<>();
    private final ArrayList<DeliveryOrder> orders = new ArrayList<>();

    public void open(Scanner input, ArrayList<Product> inventory) {
        while (true) {
            System.out.println("Customer Menu");
            System.out.println("1. Register account");
            System.out.println("2. Back to main menu");
            System.out.println("3. View or update account");
            System.out.println("4. Browse products by category");
            System.out.println("5. Search by product ID or name");
            System.out.println("6. Prepare delivery order");
            System.out.println("7. View order history");
            System.out.println("8. Cancel order");

            switch (Main.readMenuChoice(input)) {
                case "1" -> registerCustomer(input);
                case "2" -> {
                    return;
                }
                case "3" -> viewOrUpdateAccount(input);
                case "4" -> Main.viewInventoryByCategory(input, inventory);
                case "5" -> searchProducts(input, inventory);
                case "6" -> {
                    OrderCart cart = new OrderCart();
                    cart.open(input, inventory, customersByNic, orders);
                }
                case "7" -> viewOrderHistory(input);
                case "8" -> cancelOrder(input);
                default -> System.out.println("Please enter a number from 1 to 8.");
            }

            System.out.println();
        }
    }

    private void registerCustomer(Scanner input) {
        System.out.println("Customer Registration");
        String nic = readNic(input);

        if (customersByNic.containsKey(nic)) {
            System.out.println("An account already exists for this NIC.");
            return;
        }

        String fullName = readRequired(input, "Full name");
        String contactNumber = readPhoneNumber(input, "Contact number");
        String deliveryAddress = readRequired(input, "Delivery address");
        String email = readEmail(input, "Email address");

        Customer customer = new Customer(
                nic, fullName, contactNumber, deliveryAddress, email
        );
        customersByNic.put(nic, customer);

        System.out.println("\nAccount registered.");
        printCustomer(customer);
    }

    private Customer selectCustomer(Scanner input) {
        String nic = readNic(input);
        Customer customer = customersByNic.get(nic);

        if (customer == null) {
            System.out.println("No account found for this NIC.");
        }

        return customer;
    }

    private void viewOrUpdateAccount(Scanner input) {
        Customer customer = selectCustomer(input);

        if (customer == null) {
            return;
        }

        System.out.println("\nCustomer account");
        printCustomer(customer);

        while (true) {
            System.out.println("\nSelect a detail to update:");
            System.out.println("1. Full name");
            System.out.println("2. Contact number");
            System.out.println("3. Delivery address");
            System.out.println("4. Email address");
            System.out.println("5. Back to customer menu");

            String choice = Main.readMenuChoice(input);
            String fullName = customer.getFullName();
            String contactNumber = customer.getContactNumber();
            String deliveryAddress = customer.getDeliveryAddress();
            String email = customer.getEmail();

            switch (choice) {
                case "1" -> fullName = readRequired(input, "New full name");
                case "2" -> contactNumber = readPhoneNumber(input, "New contact number");
                case "3" -> deliveryAddress = readRequired(input, "New delivery address");
                case "4" -> email = readEmail(input, "New email address");
                case "5" -> {
                    return;
                }
                default -> {
                    System.out.println("Please enter a number from 1 to 5.");
                    continue;
                }
            }

            customer = new Customer(
                    customer.getNic(), fullName, contactNumber, deliveryAddress, email
            );
            customersByNic.put(customer.getNic(), customer);

            System.out.println("\nAccount updated.");
            printCustomer(customer);
        }
    }

    private void searchProducts(Scanner input, ArrayList<Product> inventory) {
        if (inventory.isEmpty()) {
            System.out.println("Inventory is empty.");
            return;
        }

        String query = readRequired(input, "Enter product ID or name");
        String nameQuery = query.toLowerCase(Locale.ROOT);
        boolean found = false;

        for (Product product : inventory) {
            boolean idMatches = product.getId().equalsIgnoreCase(query);
            boolean nameMatches = product.getName()
                    .toLowerCase(Locale.ROOT)
                    .contains(nameQuery);

            if (idMatches || nameMatches) {
                System.out.println();
                Main.printProduct(product);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No products found for '" + query + "'.");
        }
    }

    private void viewOrderHistory(Scanner input) {
        Customer customer = selectCustomer(input);

        if (customer == null) {
            return;
        }

        System.out.println("\nOrder History - " + customer.getFullName());
        boolean found = false;

        for (int i = orders.size() - 1; i >= 0; i--) {
            DeliveryOrder order = orders.get(i);

            if (order.getCustomer().getNic().equals(customer.getNic())) {
                printOrder(order);
                found = true;
            }
        }

        if (!found) {
            System.out.println("You have no orders yet.");
        }
    }

    private void printOrder(DeliveryOrder order) {
        System.out.println("\nOrder ID - " + order.getOrderId());
        System.out.println("Delivery Date - " + order.getDeliveryDate());
        System.out.println("Time Slot - " + order.getTimeSlot());
        System.out.println("Status - " + order.getStatus());
        System.out.println("Products:");

        for (DeliveryOrder.OrderItem item : order.getItems()) {
            System.out.println("  " + item.productId() + " - " + item.name()
                    + " | Qty " + item.quantity()
                    + " x LKR " + item.unitPrice().toPlainString()
                    + " = LKR " + item.lineTotal().toPlainString());
        }

        System.out.println("Product Total - LKR " + order.getProductTotal().toPlainString());
    }

    private DeliveryOrder findOrderById(String orderId) {
        for (DeliveryOrder order : orders) {
            if (order.getOrderId().equalsIgnoreCase(orderId)) {
                return order;
            }
        }
        return null;
    }

    private void cancelOrder(Scanner input) {
        Customer customer = selectCustomer(input);

        if (customer == null) {
            return;
        }

        String orderId = readRequired(input, "Enter order ID");
        DeliveryOrder order = findOrderById(orderId);

        if (order == null || !order.getCustomer().getNic().equals(customer.getNic())) {
            System.out.println("No order with that ID was found for this account.");
            return;
        }

        try {
            order.cancel();
            System.out.println("\nOrder cancelled.");
            System.out.println("Order ID - " + order.getOrderId());
            System.out.println("Status - " + order.getStatus());
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    public void updateOrderStatus(Scanner input) {
        if (orders.isEmpty()) {
            System.out.println("No orders have been placed yet.");
            return;
        }

        System.out.println("Delivery Orders");
        for (DeliveryOrder order : orders) {
            System.out.println(order.getOrderId() + " - " + order.getStatus());
        }

        System.out.println();
        String orderId = readRequired(input, "Enter order ID");
        DeliveryOrder order = findOrderById(orderId);

        if (order == null) {
            System.out.println("Order ID not found.");
            return;
        }

        String previousStatus = order.getStatus();

        try {
            order.advanceStatus();
            System.out.println("\nOrder ID - " + order.getOrderId());
            System.out.println("Previous Status - " + previousStatus);
            System.out.println("Current Status - " + order.getStatus());
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private String readNic(Scanner input) {
        while (true) {
            String nic = readRequired(input, "NIC").toUpperCase(Locale.ROOT);

            if (NIC_FORMAT.matcher(nic).matches()) {
                return nic;
            }

            System.out.println(
                    "Invalid NIC. Enter 12 digits, or 9 digits followed by V or X."
            );
        }
    }

    private String readPhoneNumber(Scanner input, String fieldName) {
        while (true) {
            String phone = readRequired(input, fieldName)
                    .replace(" ", "")
                    .replace("-", "");

            if (PHONE_FORMAT.matcher(phone).matches()) {
                return phone;
            }

            System.out.println(
                    "Invalid contact number. Use a format like 0771234567 or +94771234567."
            );
        }
    }

    private String readEmail(Scanner input, String fieldName) {
        while (true) {
            String email = readRequired(input, fieldName);

            if (EMAIL_FORMAT.matcher(email).matches()) {
                return email;
            }

            System.out.println("Invalid email address. Use a format like name@example.com.");
        }
    }

    private String readRequired(Scanner input, String fieldName) {
        while (true) {
            System.out.print(fieldName + ": ");
            String value = input.nextLine().trim();

            if (!value.isBlank()) {
                return value;
            }

            System.out.println(fieldName + " is required.");
        }
    }

    private void printCustomer(Customer customer) {
        System.out.println("NIC - " + customer.getNic());
        System.out.println("Full Name - " + customer.getFullName());
        System.out.println("Contact Number - " + customer.getContactNumber());
        System.out.println("Delivery Address - " + customer.getDeliveryAddress());
        System.out.println("Email - " + customer.getEmail());
    }
}