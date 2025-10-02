package owninterest;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class ECommerceApp {
    private static final Scanner scanner = new Scanner(System.in);

    // In-memory data stores
    private static final Map<Integer, Product> products = new LinkedHashMap<>();
    private static final Map<Integer, Customer> customers = new LinkedHashMap<>();
    private static final Map<Integer, Order> orders = new LinkedHashMap<>();
    private static final Map<Integer, ReturnRequest> returns = new LinkedHashMap<>();

    // Business parameters
    private static final int RETURN_WINDOW_DAYS = 30;

    public static void main(String[] args) {
        seedSampleData(); // optional sample data
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": addProduct(); break;
                case "2": addCustomer(); break;
                case "3": placeOrder(); break;
                case "4": makePayment(); break;
                case "5": shipOrder(); break;
                case "6": requestReturn(); break;
                case "7": displayProducts(); break;
                case "8": displayOrders(); break;
                case "9": running = false; System.out.println("Exiting. Goodbye!"); break;
                default: System.out.println("Invalid option. Try again."); break;
            }
            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("===== Department of Computer Science and Engineering =====");
        System.out.println("1. Add Product");
        System.out.println("2. Add Customer");
        System.out.println("3. Place Order");
        System.out.println("4. Make Payment");
        System.out.println("5. Ship Order");
        System.out.println("6. Request Return");
        System.out.println("7. Display Products");
        System.out.println("8. Display Orders");
        System.out.println("9. Exit");
        System.out.print("Choose an option: ");
    }

    // ---------- Menu Actions ----------
    private static void addProduct() {
        try {
            System.out.print("Product name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Price: ");
            double price = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Stock quantity: ");
            int qty = Integer.parseInt(scanner.nextLine().trim());

            Product p = new Product(name, price, qty);
            products.put(p.getProductId(), p);
            System.out.println("Added product: " + p);
        } catch (Exception e) {
            System.out.println("Invalid input. Product not added.");
        }
    }

    private static void addCustomer() {
        System.out.print("Customer name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        Customer c = new Customer(name, email);
        customers.put(c.getCustomerId(), c);
        System.out.println("Added customer: " + c);
    }

    private static void placeOrder() {
        if (customers.isEmpty()) {
            System.out.println("No customers. Add customer first.");
            return;
        }
        if (products.isEmpty()) {
            System.out.println("No products. Add products first.");
            return;
        }

        System.out.println("Choose customer by ID:");
        customers.values().forEach(System.out::println);
        System.out.print("Customer ID: ");
        int custId = Integer.parseInt(scanner.nextLine().trim());
        Customer customer = customers.get(custId);
        if (customer == null) { System.out.println("Invalid customer."); return; }

        List<OrderItem> items = new ArrayList<>();
        boolean adding = true;
        while (adding) {
            System.out.println("Available products:");
            products.values().forEach(System.out::println);
            System.out.print("Product ID to add (or blank to finish): ");
            String pidLine = scanner.nextLine().trim();
            if (pidLine.isEmpty()) break;
            int pid = Integer.parseInt(pidLine);
            Product p = products.get(pid);
            if (p == null) { System.out.println("Invalid product id."); continue; }
            System.out.print("Quantity: ");
            int q = Integer.parseInt(scanner.nextLine().trim());
            if (q <= 0) { System.out.println("Quantity must be >0."); continue; }

            // Business rule: Orders can be placed only if items are in stock.
            if (p.getStock() < q) {
                System.out.println("Not enough stock for product " + p.getName() + ". Available: " + p.getStock());
                continue;
            }
            OrderItem oi = new OrderItem(p, q, p.getPrice());
            items.add(oi);
            System.out.println("Added to cart: " + oi);
        }

        if (items.isEmpty()) {
            System.out.println("No items chosen. Order cancelled.");
            return;
        }

        Order order = new Order(customer, items);
        // Decrease stock on order confirmation
        boolean stockOk = true;
        for (OrderItem oi : items) {
            Product pr = oi.getProduct();
            if (pr.getStock() < oi.getQuantity()) { stockOk = false; break; }
        }
        if (!stockOk) {
            System.out.println("Stock changed; order cannot be confirmed.");
            return;
        }
        // reduce stock now (confirmed order)
        for (OrderItem oi : items) {
            oi.getProduct().changeStock(-oi.getQuantity());
        }
        orders.put(order.getOrderId(), order);
        System.out.println("Order placed and confirmed. Order invoice:");
        System.out.println(order.generateInvoice());
    }

    private static void makePayment() {
        if (orders.isEmpty()) {
            System.out.println("No orders present.");
            return;
        }
        System.out.println("Orders:");
        orders.values().forEach(o -> System.out.println(o.briefString()));

        System.out.print("Enter Order ID to pay: ");
        int oid = Integer.parseInt(scanner.nextLine().trim());
        Order order = orders.get(oid);
        if (order == null) { System.out.println("Invalid order id."); return; }

        if (order.getPayment() != null && order.getPayment().isSuccessful()) {
            System.out.println("Order already paid.");
            return;
        }

        System.out.println("Choose payment type: 1) Card  2) Wallet (demo)");
        String t = scanner.nextLine().trim();
        Payment payment;
        if ("2".equals(t)) {
            System.out.print("Wallet provider name: ");
            String prov = scanner.nextLine().trim();
            payment = new WalletPayment(order.getTotalAmount(), prov);
        } else {
            System.out.print("Card holder name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Card number (dummy): ");
            String num = scanner.nextLine().trim();
            payment = new CardPayment(order.getTotalAmount(), name, num);
        }

        boolean success = payment.process();
        order.setPayment(payment);
        if (success) {
            order.setPaymentStatus(Order.PaymentStatus.PAID);
            System.out.println("Payment successful. Payment id: " + payment.getPaymentId());
        } else {
            order.setPaymentStatus(Order.PaymentStatus.PAYMENT_FAILED);
            System.out.println("Payment failed.");
        }
        System.out.println(order.generateInvoice());
    }

    private static void shipOrder() {
        System.out.println("Orders:");
        orders.values().forEach(o -> System.out.println(o.briefString()));

        System.out.print("Enter Order ID to ship: ");
        int oid = Integer.parseInt(scanner.nextLine().trim());
        Order order = orders.get(oid);
        if (order == null) { System.out.println("Invalid order id."); return; }

        // Business rule: Payments must be successful before shipment.
        if (order.getPayment() == null || !order.getPayment().isSuccessful()) {
            System.out.println("Cannot ship. Payment incomplete or failed.");
            return;
        }
        if (order.getShipment() != null && order.getShipment().isShipped()) {
            System.out.println("Order already shipped.");
            return;
        }

        System.out.print("Enter shipment carrier: ");
        String carrier = scanner.nextLine().trim();
        System.out.print("Enter tracking number (optional): ");
        String tracking = scanner.nextLine().trim();

        Shipment shipment = new Shipment(carrier, tracking, LocalDate.now());
        shipment.ship();
        order.setShipment(shipment);
        order.setShippingStatus(Order.ShippingStatus.SHIPPED);
        System.out.println("Order shipped. Shipment details:");
        System.out.println(shipment);
    }

    private static void requestReturn() {
        if (orders.isEmpty()) {
            System.out.println("No orders present.");
            return;
        }
        System.out.println("Orders:");
        orders.values().forEach(o -> System.out.println(o.briefString()));

        System.out.print("Enter Order ID for return request: ");
        int oid = Integer.parseInt(scanner.nextLine().trim());
        Order order = orders.get(oid);
        if (order == null) { System.out.println("Invalid order id."); return; }

        System.out.println("Order items:");
        for (int i = 0; i < order.getItems().size(); i++) {
            System.out.println((i+1) + ") " + order.getItems().get(i));
        }
        System.out.print("Select item index to return: ");
        int idx = Integer.parseInt(scanner.nextLine().trim()) - 1;
        if (idx < 0 || idx >= order.getItems().size()) {
            System.out.println("Invalid item selection.");
            return;
        }
        OrderItem item = order.getItems().get(idx);
        System.out.print("Quantity to return (max " + item.getQuantity() + "): ");
        int q = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Reason for return: ");
        String reason = scanner.nextLine().trim();

        ReturnRequest rreq = new ReturnRequest(order, item, q, reason, LocalDate.now());
        boolean approved = rreq.process(RETURN_WINDOW_DAYS);
        returns.put(rreq.getReturnId(), rreq);
        System.out.println("Return request " + (approved ? "approved" : "rejected") + ". Details:");
        System.out.println(rreq);
    }

    private static void displayProducts() {
        if (products.isEmpty()) { System.out.println("No products."); return; }
        System.out.println("Products in catalog:");
        products.values().forEach(System.out::println);
    }

    private static void displayOrders() {
        if (orders.isEmpty()) { System.out.println("No orders."); return; }
        System.out.println("Orders:");
        orders.values().forEach(o -> {
            System.out.println(o.generateInvoice());
            System.out.println("---------------------------");
        });
    }

    // ---------- Sample data ----------
    private static void seedSampleData() {
        Product p1 = new Product("USB Cable", 249.0, 20);
        Product p2 = new Product("Wireless Mouse", 799.0, 10);
        Product p3 = new Product("Laptop Stand", 1299.0, 5);
        products.put(p1.getProductId(), p1);
        products.put(p2.getProductId(), p2);
        products.put(p3.getProductId(), p3);

        Customer c1 = new Customer("Alice", "alice@example.com");
        Customer c2 = new Customer("Bob", "bob@example.com");
        customers.put(c1.getCustomerId(), c1);
        customers.put(c2.getCustomerId(), c2);

        System.out.println("Sample data loaded (3 products, 2 customers).");
    }
}


class Product {
    private static int seq = 1;
    private final int productId;
    private final String name;
    private double price;
    private int stock;

    public Product(String name, double price, int stock) {
        this.productId = seq++;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public int getProductId() { return productId; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public void setPrice(double price) { this.price = price; }

    // change stock by delta (positive increase, negative decrease)
    public void changeStock(int delta) {
        this.stock += delta;
        if (this.stock < 0) this.stock = 0;
    }

    @Override
    public String toString() {
        return String.format("Product[%d] %s | Rs%.2f | stock=%d", productId, name, price, stock);
    }
}

/**
 * Customer
 */
class Customer {
    private static int seq = 1;
    private final int customerId;
    private final String name;
    private final String email;

    public Customer(String name, String email) {
        this.customerId = seq++;
        this.name = name;
        this.email = email;
    }

    public int getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    @Override
    public String toString() {
        return String.format("Customer[%d] %s <%s>", customerId, name, email);
    }
}

/**
 * OrderItem: links to Product (aggregation)
 */
class OrderItem {
    private final Product product;
    private final int quantity;
    private final double unitPrice;

    public OrderItem(Product product, int quantity, double unitPrice) {
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public double getTotal() { return unitPrice * quantity; }

    @Override
    public String toString() {
        return String.format("%s x %d @ Rs%.2f = Rs%.2f", product.getName(), quantity, unitPrice, getTotal());
    }
}

/**
 * Order with invoice and statuses
 */
class Order {
    public enum PaymentStatus { UNPAID, PAID, PAYMENT_FAILED }
    public enum ShippingStatus { PENDING, SHIPPED }

    private static int seq = 1;
    private final int orderId;
    private final Customer customer;
    private final List<OrderItem> items;
    private final LocalDate orderDate;

    private Payment payment;
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;
    private Shipment shipment;
    private ShippingStatus shippingStatus = ShippingStatus.PENDING;

    public Order(Customer customer, List<OrderItem> items) {
        this.orderId = seq++;
        this.customer = customer;
        this.items = new ArrayList<>(items);
        this.orderDate = LocalDate.now();
    }

    public int getOrderId() { return orderId; }
    public Customer getCustomer() { return customer; }
    public List<OrderItem> getItems() { return Collections.unmodifiableList(items); }
    public LocalDate getOrderDate() { return orderDate; }

    public double getTotalAmount() {
        return items.stream().mapToDouble(OrderItem::getTotal).sum();
    }

    public Payment getPayment() { return payment; }
    public void setPayment(Payment payment) { this.payment = payment; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus s) { this.paymentStatus = s; }

    public Shipment getShipment() { return shipment; }
    public void setShipment(Shipment s) { this.shipment = s; }
    public ShippingStatus getShippingStatus() { return shippingStatus; }
    public void setShippingStatus(ShippingStatus s) { this.shippingStatus = s; }

    public String generateInvoice() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Invoice - Order #%d | Date: %s%n", orderId, orderDate));
        sb.append("Customer: ").append(customer).append("\n");
        sb.append("Items:\n");
        for (OrderItem i : items) {
            sb.append("  - ").append(i).append("\n");
        }
        sb.append(String.format("Total: Rs%.2f%n", getTotalAmount()));
        sb.append("Payment status: ").append(paymentStatus).append("\n");
        if (payment != null) {
            sb.append("Payment detail: ").append(payment).append("\n");
        }
        sb.append("Shipping status: ").append(shippingStatus).append("\n");
        if (shipment != null) sb.append("Shipment: ").append(shipment).append("\n");
        return sb.toString();
    }

    public String briefString() {
        return String.format("Order[%d] Customer:%s Total:Rs%.2f Date:%s Pay:%s Ship:%s",
                orderId, customer.getName(), getTotalAmount(), orderDate, paymentStatus, shippingStatus);
    }
}



abstract class Payment {
    private static int seq = 1;
    private final int paymentId;
    private final double amount;
    private boolean successful;
    private final LocalDate paidAt;

    protected Payment(double amount) {
        this.paymentId = seq++;
        this.amount = amount;
        this.successful = false;
        this.paidAt = LocalDate.now();
    }

    public int getPaymentId() { return paymentId; }
    public double getAmount() { return amount; }
    public boolean isSuccessful() { return successful; }
    protected void setSuccessful(boolean s) { this.successful = s; }

    // Polymorphic processing depending on payment method
    public abstract boolean process();

    @Override
    public String toString() {
        return String.format("%s[id=%d, amount=Rs%.2f, success=%s, date=%s]",
                this.getClass().getSimpleName(), paymentId, amount, successful, paidAt);
    }
}

class CardPayment extends Payment {
    private final String cardHolder;
    private final String cardNumber;

    public CardPayment(double amount, String cardHolder, String cardNumber) {
        super(amount);
        this.cardHolder = cardHolder;
        this.cardNumber = cardNumber;
    }

    @Override
    public boolean process() {
        // Simulated card processing logic - accept if last digit not zero (dummy rule)
        boolean ok = !cardNumber.isEmpty() && Character.getNumericValue(cardNumber.charAt(cardNumber.length()-1)) % 10 != 0;
        setSuccessful(ok);
        return ok;
    }

    @Override
    public String toString() {
        return String.format("CardPayment[id=%d, holder=%s, amount=Rs%.2f, success=%s]",
                getPaymentId(), cardHolder, getAmount(), isSuccessful());
    }
}

class WalletPayment extends Payment {
    private final String provider;

    public WalletPayment(double amount, String provider) {
        super(amount);
        this.provider = provider;
    }

    @Override
    public boolean process() {
        // Simulated wallet processing - always succeeds in demo
        setSuccessful(true);
        return true;
    }

    @Override
    public String toString() {
        return String.format("WalletPayment[id=%d, provider=%s, amount=Rs%.2f, success=%s]",
                getPaymentId(), provider, getAmount(), isSuccessful());
    }
}

/* ---------------------------
   Shipment
   --------------------------- */
class Shipment {
    private static int seq = 1;
    private final int shipmentId;
    private final String carrier;
    private final String trackingNumber;
    private final LocalDate shippedDate;
    private boolean shipped;

    public Shipment(String carrier, String trackingNumber, LocalDate shippedDate) {
        this.shipmentId = seq++;
        this.carrier = carrier;
        this.trackingNumber = trackingNumber == null ? "" : trackingNumber;
        this.shippedDate = shippedDate;
        this.shipped = false;
    }

    public void ship() {
        this.shipped = true;
    }

    public boolean isShipped() { return shipped; }

    @Override
    public String toString() {
        return String.format("Shipment[%d] carrier=%s tracking=%s date=%s shipped=%s", shipmentId, carrier, trackingNumber, shippedDate, shipped);
    }
}


class ReturnRequest {
    private static int seq = 1;
    private final int returnId;
    private final Order order;
    private final OrderItem item; // reference to the original item
    private final int quantity;
    private final String reason;
    private final LocalDate requestDate;

    private boolean approved = false;
    private String decisionNote = "";

    public ReturnRequest(Order order, OrderItem item, int quantity, String reason, LocalDate requestDate) {
        this.returnId = seq++;
        this.order = order;
        this.item = item;
        this.quantity = quantity;
        this.reason = reason;
        this.requestDate = requestDate;
    }

    public int getReturnId() { return returnId; }
    public boolean isApproved() { return approved; }

    
    public boolean process(int returnWindowDays) {
        long daysBetween = ChronoUnit.DAYS.between(order.getOrderDate(), requestDate);
        if (daysBetween > returnWindowDays) {
            approved = false;
            decisionNote = "Return window exceeded (" + daysBetween + " days). Max allowed " + returnWindowDays;
            return approved;
        }
        if (quantity <= 0 || quantity > item.getQuantity()) {
            approved = false;
            decisionNote = "Invalid quantity requested: " + quantity;
            return approved;
        }
        // For simplicity: approve
        approved = true;
        decisionNote = "Return approved";
        // increase stock
        item.getProduct().changeStock(quantity);
        return approved;
    }

    @Override
    public String toString() {
        return String.format("ReturnRequest[%d] Order:%d Item:%s qty=%d date=%s approved=%s note=%s",
                returnId, order.getOrderId(), item.getProduct().getName(), quantity, requestDate, approved, decisionNote);
    }
}
