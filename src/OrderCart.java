import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public class OrderCart {
    private final Map<Product, Integer> items = new LinkedHashMap<>();

    public void open(Scanner input, ArrayList<Product> inventory,
                     Map<String, Customer> customersByNic,
                     List<DeliveryOrder> orders) {
        if (inventory.isEmpty()) {
            System.out.println("Inventory is empty.");
            return;
        }

        while (true) {
            System.out.println("Prepare Delivery Order");
            System.out.println("1. Add product to cart");
            System.out.println("2. View cart and product total");
            System.out.println("3. Back to customer menu and discard cart");
            System.out.println("4. Confirm delivery order");

            switch (Main.readMenuChoice(input)) {
                case "1" -> addItem(input, inventory);
                case "2" -> printCart();
                case "3" -> {
                    return;
                }
                case "4" -> {
                    if (confirmOrder(input, customersByNic, orders)) {
                        return;
                    }
                }
                default -> System.out.println("Please enter a number from 1 to 4.");
            }

            System.out.println();
        }
    }

    private void addItem(Scanner input, ArrayList<Product> inventory) {
        System.out.print("Enter product ID: ");
        String id = input.nextLine().trim();
        Product product = Main.findProductById(inventory, id);

        if (product == null) {
            System.out.println("Product ID not found.");
            return;
        }

        if (!"In Stock".equals(product.getStockStatus())) {
            System.out.println("This product cannot be added.");
            System.out.println("Stock Status - " + product.getStockStatus());
            return;
        }

        int alreadyInCart = items.getOrDefault(product, 0);
        int available = product.getStockQuantity() - alreadyInCart;

        if (available <= 0) {
            System.out.println("All available units are already in your cart.");
            return;
        }

        System.out.println("Name - " + product.getName());
        System.out.println("Unit Price - LKR " + product.getUnitPrice().toPlainString());
        System.out.println("Available to add - " + available);
        System.out.print("Enter quantity: ");

        int quantity;
        try {
            quantity = Integer.parseInt(input.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a whole number.");
            return;
        }

        if (quantity < 1 || quantity > available) {
            System.out.println("Please choose between 1 and " + available + " units.");
            return;
        }

        int updatedQuantity = alreadyInCart + quantity;
        items.put(product, updatedQuantity);
        System.out.println("Added to cart - " + product.getName());
        System.out.println("Quantity in cart - " + updatedQuantity);
    }

    private void printCart() {
        if (items.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }

        BigDecimal total = BigDecimal.ZERO;
        System.out.println("Cart Preview");

        for (Map.Entry<Product, Integer> entry : items.entrySet()) {
            Product product = entry.getKey();
            int quantity = entry.getValue();
            BigDecimal lineTotal = product.getUnitPrice()
                    .multiply(BigDecimal.valueOf(quantity));

            System.out.println();
            System.out.println("Product ID - " + product.getId());
            System.out.println("Name - " + product.getName());
            System.out.println("Unit Price - LKR " + product.getUnitPrice().toPlainString());
            System.out.println("Quantity - " + quantity);
            System.out.println("Line Total - LKR " + lineTotal.toPlainString());

            total = total.add(lineTotal);
        }

        System.out.println("\nProduct Total - LKR " + total.toPlainString());
    }

    private boolean confirmOrder(Scanner input, Map<String, Customer> customersByNic,
                                 List<DeliveryOrder> orders) {
        if (items.isEmpty()) {
            System.out.println("Your cart is empty.");
            return false;
        }

        System.out.print("Enter registered NIC: ");
        String nic = input.nextLine().trim().toUpperCase(Locale.ROOT);
        Customer customer = customersByNic.get(nic);

        if (customer == null) {
            System.out.println("No registered account found for this NIC.");
            return false;
        }

        System.out.print("Enter delivery date (YYYY-MM-DD): ");
        LocalDate deliveryDate;
        try {
            deliveryDate = LocalDate.parse(input.nextLine().trim());
        } catch (DateTimeParseException e) {
            System.out.println("Enter a valid date in YYYY-MM-DD format.");
            return false;
        }

        System.out.println("\nSelect delivery time slot:");
        System.out.println("1. Morning (9 AM - 12 PM)");
        System.out.println("2. Afternoon (1 PM - 5 PM)");

        String timeSlot;
        switch (Main.readMenuChoice(input)) {
            case "1" -> timeSlot = "Morning (9 AM - 12 PM)";
            case "2" -> timeSlot = "Afternoon (1 PM - 5 PM)";
            default -> {
                System.out.println("Please select a listed time slot.");
                return false;
            }
        }

        String orderId = "ORD-" + (orders.size() + 1);
        DeliveryOrder order;

        try {
            order = new DeliveryOrder.Builder(orderId)
                    .customer(customer)
                    .items(items)
                    .deliveryDate(deliveryDate)
                    .timeSlot(timeSlot)
                    .build();
        } catch (IllegalArgumentException e) {
            System.out.println("Order could not be placed. " + e.getMessage());
            return false;
        }

        for (Map.Entry<Product, Integer> entry : items.entrySet()) {
            Product product = entry.getKey();
            product.setStockQuantity(product.getStockQuantity() - entry.getValue());
        }
        orders.add(order);
        order.subscribe(customer);
        items.clear();

        System.out.println("Order placed successfully.");
        Invoice.print(order);
        return true;
    }
}