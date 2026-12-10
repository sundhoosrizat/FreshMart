import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        ArrayList<Product> inventory = new ArrayList<>();
        CustomerMenu customerMenu = new CustomerMenu();

        try (Scanner input = new Scanner(System.in)) {
            while (true) {
                System.out.println("FreshMart Grocery Delivery System");
                System.out.println("1. Administrator");
                System.out.println("2. Customer");
                System.out.println("3. Exit");

                switch (readMenuChoice(input)) {
                    case "1" -> openAdminMenu(input, inventory, customerMenu);
                    case "2" -> customerMenu.open(input, inventory);
                    case "3" -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Please enter 1, 2 or 3.");
                }
            }
        }
    }

    static String readMenuChoice(Scanner input) {
        String choice = prompt(input, "Enter your choice");
        System.out.println();
        return choice;
    }

    static String prompt(Scanner input, String label) {
        System.out.print(label + ": ");
        return input.nextLine().trim();
    }

    private static void openAdminMenu(Scanner input, ArrayList<Product> inventory,
                                      CustomerMenu customerMenu) {
        while (true) {
            System.out.println("Administrator Menu");
            System.out.println("1. Add product");
            System.out.println("2. View inventory");
            System.out.println("3. Back to main menu");
            System.out.println("4. Update stock quantity");
            System.out.println("5. View inventory by category");
            System.out.println("6. Remove product");
            System.out.println("7. Edit product details");
            System.out.println("8. Update order status");

            switch (readMenuChoice(input)) {
                case "1" -> addProduct(input, inventory);
                case "2" -> viewInventory(inventory);
                case "3" -> {
                    return;
                }
                case "4" -> updateStockQuantity(input, inventory);
                case "5" -> viewInventoryByCategory(input, inventory);
                case "6" -> removeProduct(input, inventory);
                case "7" -> editProductDetails(input, inventory);
                case "8" -> customerMenu.updateOrderStatus(input);
                default -> System.out.println("Please enter a number from 1 to 8.");
            }

            System.out.println();
        }
    }

    private static void addProduct(Scanner input, ArrayList<Product> inventory) {
        String id = prompt(input, "Product ID").toUpperCase(Locale.ROOT);

        if (id.isEmpty()) {
            System.out.println("Please enter a product ID.");
            return;
        }

        if (findProductById(inventory, id) != null) {
            System.out.println("This product ID already exists.");
            return;
        }

        String name = prompt(input, "Product name");

        if (name.isEmpty()) {
            System.out.println("Please enter a product name.");
            return;
        }

        Category category = readCategory(input);
        BigDecimal unitPrice = readUnitPrice(input);
        int stockQuantity = readStockQuantity(input);

        Product product = new Product(id, name, category, unitPrice, stockQuantity);
        inventory.add(product);

        System.out.println("Product added.");
        System.out.println("Stock Status - " + product.getStockStatus());
    }

    static Product findProductById(ArrayList<Product> inventory, String id) {
        for (Product product : inventory) {
            if (product.getId().equalsIgnoreCase(id)) {
                return product;
            }
        }
        return null;
    }

    private static Product selectProductById(Scanner input, ArrayList<Product> inventory) {
        if (inventory.isEmpty()) {
            System.out.println("Inventory is empty.");
            return null;
        }

        String id = prompt(input, "Enter product ID");
        Product product = findProductById(inventory, id);

        if (product == null) {
            System.out.println("Product ID not found.");
        }

        return product;
    }

    private static Category readCategory(Scanner input) {
        Category[] categories = Category.values();

        System.out.println("\nSelect a category:");

        for (int i = 0; i < categories.length; i++) {
            System.out.println((i + 1) + ". " + categories[i].getDisplayName());
        }

        while (true) {
            String choice = prompt(input, "Enter category number");
            System.out.println();

            for (int i = 0; i < categories.length; i++) {
                if (choice.equals(String.valueOf(i + 1))) {
                    return categories[i];
                }
            }

            System.out.println("Please enter a number from 1 to "
                    + categories.length + ".");
        }
    }

    private static BigDecimal readUnitPrice(Scanner input) {
        while (true) {
            String priceText = prompt(input, "Enter unit price in LKR (example 250.50)");

            if (priceText.matches("[0-9]+(\\.[0-9]{1,2})?")) {
                BigDecimal price = new BigDecimal(priceText);
                if (price.signum() > 0) {
                    return price.setScale(2, RoundingMode.UNNECESSARY);
                }
            }

            System.out.println("Enter a price above zero with up to 2 decimal places.");
        }
    }

    private static int readStockQuantity(Scanner input) {
        while (true) {
            String quantityText = prompt(input, "Enter stock quantity");

            try {
                int quantity = Integer.parseInt(quantityText);

                if (quantity >= 0) {
                    return quantity;
                }

                System.out.println("Stock quantity must be 0 or more.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number, for example 12.");
            }
        }
    }

    static void printProduct(Product product) {
        System.out.println("Product ID - " + product.getId());
        System.out.println("Name - " + product.getName());
        System.out.println("Category - " + product.getCategory().getDisplayName());
        System.out.println("Unit Price - LKR " + product.getUnitPrice().toPlainString());
        System.out.println("Stock Qty - " + product.getStockQuantity());
        System.out.println("Stock Status - " + product.getStockStatus());
    }

    private static void viewInventory(ArrayList<Product> inventory) {
        if (inventory.isEmpty()) {
            System.out.println("Inventory is empty.");
            return;
        }

        for (int i = 0; i < inventory.size(); i++) {
            if (i > 0) {
                System.out.println();
            }
            printProduct(inventory.get(i));
        }
    }

    static void viewInventoryByCategory(Scanner input, ArrayList<Product> inventory) {
        if (inventory.isEmpty()) {
            System.out.println("Inventory is empty.");
            return;
        }

        Category selectedCategory = readCategory(input);
        System.out.println("Inventory - " + selectedCategory.getDisplayName());

        boolean found = false;

        for (Product product : inventory) {
            if (product.getCategory() == selectedCategory) {
                System.out.println();
                printProduct(product);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No products in this category.");
        }
    }

    private static void updateStockQuantity(Scanner input,
                                            ArrayList<Product> inventory) {
        Product product = selectProductById(input, inventory);

        if (product == null) {
            return;
        }

        System.out.println("\nProduct ID - " + product.getId());
        System.out.println("Name - " + product.getName());
        System.out.println("Current stock qty - " + product.getStockQuantity());
        System.out.println("Current stock status - " + product.getStockStatus());
        System.out.println("\nEnter the new total quantity for this product.");

        product.setStockQuantity(readStockQuantity(input));

        System.out.println("Stock updated.");
        System.out.println("\nStock Qty - " + product.getStockQuantity());
        System.out.println("Stock Status - " + product.getStockStatus());
    }

    private static void removeProduct(Scanner input, ArrayList<Product> inventory) {
        Product product = selectProductById(input, inventory);

        if (product == null) {
            return;
        }

        System.out.println();
        printProduct(product);
        System.out.println();

        while (true) {
            String answer = prompt(input, "Remove this product? (Y/N)");

            if (answer.equalsIgnoreCase("Y")) {
                inventory.remove(product);
                System.out.println("Product removed - " + product.getId());
                return;
            }

            if (answer.equalsIgnoreCase("N")) {
                System.out.println("Removal cancelled.");
                return;
            }

            System.out.println("Please enter Y or N.");
        }
    }

    private static void editProductDetails(Scanner input,
                                           ArrayList<Product> inventory) {
        Product product = selectProductById(input, inventory);

        if (product == null) {
            return;
        }

        System.out.println("\nCurrent product details");
        printProduct(product);

        while (true) {
            System.out.println("\nSelect the detail to edit:");
            System.out.println("1. Product name");
            System.out.println("2. Category");
            System.out.println("3. Unit price");
            System.out.println("4. Back to administrator menu");

            switch (readMenuChoice(input)) {
                case "1" -> {
                    String name = prompt(input, "Enter new product name");

                    if (name.isEmpty()) {
                        System.out.println("Please enter a product name.");
                        continue;
                    }

                    product.setName(name);
                }
                case "2" -> product.setCategory(readCategory(input));
                case "3" -> product.setUnitPrice(readUnitPrice(input));
                case "4" -> {
                    return;
                }
                default -> {
                    System.out.println("Please enter a number from 1 to 4.");
                    continue;
                }
            }

            System.out.println("\nProduct updated.");
            printProduct(product);
            return;
        }
    }
}