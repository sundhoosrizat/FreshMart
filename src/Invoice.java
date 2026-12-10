import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;

public class Invoice {
    private static final BigDecimal ZERO = new BigDecimal("0.00");

    private interface Bill {
        BigDecimal amount();
    }

    private record ProductBill(BigDecimal amount) implements Bill {
    }

    private record DiscountDecorator(Bill bill, BigDecimal discount) implements Bill {
        @Override
        public BigDecimal amount() {
            return bill.amount().subtract(discount);
        }
    }

    private record DeliveryFeeDecorator(Bill bill, BigDecimal deliveryFee) implements Bill {
        @Override
        public BigDecimal amount() {
            return bill.amount().add(deliveryFee);
        }
    }

    private record TaxDecorator(Bill bill, BigDecimal tax) implements Bill {
        @Override
        public BigDecimal amount() {
            return bill.amount().add(tax);
        }
    }

    public static void print(DeliveryOrder order) {
        Customer customer = order.getCustomer();

        System.out.println("\nFreshMart Invoice");
        System.out.println("Order ID - " + order.getOrderId());
        System.out.println("Delivery Date - " + order.getDeliveryDate());
        System.out.println("Time Slot - " + order.getTimeSlot());

        System.out.println("\nCustomer Details");
        System.out.println("Name - " + customer.getFullName());
        System.out.println("NIC - " + customer.getNic());
        System.out.println("Contact Number - " + customer.getContactNumber());
        System.out.println("Delivery Address - " + customer.getDeliveryAddress());
        System.out.println("Email - " + customer.getEmail());

        Map<Category, BigDecimal> categorySubtotals = new EnumMap<>(Category.class);

        System.out.println("\nOrdered Products");

        for (DeliveryOrder.OrderItem item : order.getItems()) {
            BigDecimal lineTotal = item.lineTotal();

            System.out.println();
            System.out.println("Product ID - " + item.productId());
            System.out.println("Name - " + item.name());
            System.out.println("Category - " + item.category().getDisplayName());
            System.out.println("Unit Price - LKR " + item.unitPrice().toPlainString());
            System.out.println("Quantity - " + item.quantity());
            System.out.println("Line Total - LKR " + lineTotal.toPlainString());

            categorySubtotals.merge(item.category(), lineTotal, BigDecimal::add);
        }

        BigDecimal productTotal = order.getProductTotal();
        BigDecimal totalDiscount = ZERO;
        BigDecimal totalDeliveryFee = ZERO;
        BigDecimal totalTax = ZERO;

        for (Map.Entry<Category, BigDecimal> entry : categorySubtotals.entrySet()) {
            PricingStrategy pricing = entry.getKey();
            BigDecimal categorySubtotal = entry.getValue();

            BigDecimal discount = pricing.calculateDiscount(productTotal, categorySubtotal);
            BigDecimal taxableAmount = categorySubtotal.subtract(discount);

            totalDiscount = totalDiscount.add(discount);
            totalDeliveryFee = totalDeliveryFee.add(pricing.getDeliveryFee());
            totalTax = totalTax.add(pricing.calculateTax(taxableAmount));
        }

        Bill bill = new ProductBill(productTotal);
        bill = new DiscountDecorator(bill, totalDiscount);
        bill = new DeliveryFeeDecorator(bill, totalDeliveryFee);
        bill = new TaxDecorator(bill, totalTax);

        System.out.println("\nBill Summary");
        System.out.println("Product Total - LKR " + productTotal.toPlainString());
        System.out.println("Discount Deducted - LKR " + totalDiscount.toPlainString());
        System.out.println("Delivery Fee - LKR " + totalDeliveryFee.toPlainString());
        System.out.println("Tax - LKR " + totalTax.toPlainString());
        System.out.println("Final Payable Amount - LKR " + bill.amount().toPlainString());
    }
}