package owninterest;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;


public class RealEstateApp {
    private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final Map<Integer, Property> properties = new LinkedHashMap<>();
    private final Map<Integer, Tenant> tenants = new LinkedHashMap<>();
    private final Map<Integer, Lease> leases = new LinkedHashMap<>();
    private final Map<Integer, RentInvoice> invoices = new LinkedHashMap<>();
    private final Map<Integer, MaintenanceRequest> maintenanceLog = new LinkedHashMap<>();

    private int nextPropertyId = 1;
    private int nextTenantId = 1;
    private int nextLeaseId = 1;
    private int nextInvoiceId = 1;
    private int nextMaintenanceId = 1;

    public static void main(String[] args) {
        RealEstateApp app = new RealEstateApp();
        app.seedSampleData(); 
        app.run();
    }

    private void run() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = inInt("Choose option (1-10): ");
            switch (choice) {
                case 1 -> addProperty();
                case 2 -> addUnit();
                case 3 -> addTenant();
                case 4 -> createLease();
                case 5 -> generateInvoice();
                case 6 -> recordPayment();
                case 7 -> logMaintenance();
                case 8 -> displayUnits();
                case 9 -> displayInvoicesAndStatus();
                case 10 -> displayMaintenanceLog();
                case 0 -> {
                    System.out.println("Exiting. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid option. Try again.");
            }
            System.out.println();
        }
    }

    private void printMenu() {
        System.out.println("=== Real Estate Leasing & Rent Collection ===");
        System.out.println("1. Add Property");
        System.out.println("2. Add Unit to Property");
        System.out.println("3. Add Tenant");
        System.out.println("4. Create Lease");
        System.out.println("5. Generate Invoice (per lease cycle)");
        System.out.println("6. Record Payment");
        System.out.println("7. Log Maintenance Request");
        System.out.println("8. Display Units");
        System.out.println("9. Display Invoices");
        System.out.println("10. Display Maintenance Log");
        System.out.println("0. Exit");
    }

    

    private void addProperty() {
        System.out.println("--- Add Property ---");
        String name = inString("Property name: ");
        String address = inString("Address: ");
        Property p = new Property(nextPropertyId++, name, address);
        properties.put(p.getId(), p);
        System.out.println("Added property: " + p);
    }

    private void addUnit() {
        System.out.println("--- Add Unit ---");
        if (properties.isEmpty()) {
            System.out.println("No properties exist. Add a property first.");
            return;
        }
        displayProperties();
        int pid = inInt("Enter Property ID to add unit to: ");
        Property p = properties.get(pid);
        if (p == null) {
            System.out.println("Invalid property ID.");
            return;
        }
        String unitNumber = inString("Unit identifier (e.g., 101A): ");
        double rent = inDouble("Monthly rent amount: ");
        Unit.Type type = pickUnitType();
        Unit u = new Unit(unitNumber, type, rent, p);
        p.addUnit(u);
        System.out.println("Added unit: " + u);
    }

    private void addTenant() {
        System.out.println("--- Add Tenant ---");
        String name = inString("Tenant full name: ");
        String phone = inString("Phone number: ");
        String email = inString("Email: ");
        Tenant t = new Tenant(nextTenantId++, name, phone, email);
        tenants.put(t.getId(), t);
        System.out.println("Added tenant: " + t);
    }

    private void createLease() {
        System.out.println("--- Create Lease ---");
        // choose vacant unit
        List<Unit> vacantUnits = getAllVacantUnits();
        if (vacantUnits.isEmpty()) {
            System.out.println("No vacant units available.");
            return;
        }
        System.out.println("Vacant Units:");
        for (Unit u : vacantUnits) System.out.println(u);
        String unitIdStr = inString("Enter unit unique identifier (unitNumber): ");
        Unit chosen = null;
        for (Unit u : vacantUnits) if (u.getUnitNumber().equalsIgnoreCase(unitIdStr)) chosen = u;
        if (chosen == null) {
            System.out.println("Unit not found or not vacant.");
            return;
        }

        if (tenants.isEmpty()) {
            System.out.println("No tenants available. Add a tenant first.");
            return;
        }
        displayTenants();
        int tid = inInt("Tenant ID to lease to: ");
        Tenant tenant = tenants.get(tid);
        if (tenant == null) {
            System.out.println("Invalid tenant ID.");
            return;
        }

        LocalDate start = inDate("Lease start date (YYYY-MM-DD): ");
        LocalDate end = inDate("Lease end date (YYYY-MM-DD): ");
        if (!end.isAfter(start)) {
            System.out.println("Lease end date must be after start date.");
            return;
        }
        double monthlyRent = chosen.getMonthlyRent();
        String cycle = inString("Billing cycle (MONTHLY) [press enter for default]: ");
        if (cycle.isBlank()) cycle = "MONTHLY";
        double latePenaltyPct = inDouble("Late payment penalty percentage (e.g., 2 for 2%): ");

        Lease lease = new Lease(nextLeaseId++, chosen, tenant, start, end, monthlyRent, cycle, latePenaltyPct);
        leases.put(lease.getId(), lease);

        // Business rule: Lease activation updates unit occupancy immediately
        chosen.setOccupied(true);
        chosen.setCurrentLease(lease);
        tenant.addLease(lease);

        System.out.println("Lease created & unit occupancy updated immediately:");
        System.out.println(lease.summary());
    }

    private void generateInvoice() {
        System.out.println("--- Generate Invoice ---");
        if (leases.isEmpty()) {
            System.out.println("No leases exist.");
            return;
        }
        System.out.println("1. Generate for a specific lease");
        System.out.println("2. Generate for all active leases (next cycle)");
        int opt = inInt("Choice: ");
        if (opt == 1) {
            displayLeases();
            int lid = inInt("Enter Lease ID: ");
            Lease lease = leases.get(lid);
            if (lease == null) {
                System.out.println("Invalid lease ID.");
                return;
            }
            RentInvoice inv = createInvoiceForLease(lease);
            invoices.put(inv.getId(), inv);
            System.out.println("Invoice generated:");
            System.out.println(inv.summary());
        } else if (opt == 2) {
            int count = 0;
            for (Lease l : leases.values()) {
                if (l.isActiveOn(LocalDate.now())) {
                    RentInvoice inv = createInvoiceForLease(l);
                    invoices.put(inv.getId(), inv);
                    System.out.println("Invoice for Lease " + l.getId() + " -> Invoice ID: " + inv.getId());
                    count++;
                }
            }
            System.out.println("Generated " + count + " invoices.");
        } else {
            System.out.println("Invalid option.");
        }
    }

    private void recordPayment() {
        System.out.println("--- Record Payment ---");
        if (invoices.isEmpty()) {
            System.out.println("No invoices available. Generate invoice first.");
            return;
        }
        displayOpenInvoices();
        int iid = inInt("Enter Invoice ID to pay: ");
        RentInvoice inv = invoices.get(iid);
        if (inv == null) {
            System.out.println("Invalid invoice ID.");
            return;
        }
        if (inv.isPaid()) {
            System.out.println("Invoice already fully paid.");
            return;
        }
        LocalDate paymentDate = inDate("Payment date (YYYY-MM-DD): ");
        double amount = inDouble("Amount to pay: ");
        if (amount <= 0) {
            System.out.println("Amount must be > 0.");
            return;
        }

        // If late, penalty applies per invoice policy
        double penalty = 0;
        if (paymentDate.isAfter(inv.getDueDate())) {
            penalty = inv.getLatePenaltyAmount();
            System.out.printf("Payment is late. A penalty of %.2f applies.%n", penalty);
        }

        Payment payment = new Payment(UUID.randomUUID().toString(), amount, paymentDate, inv);
        inv.applyPayment(payment);
        System.out.println("Payment recorded. Invoice status:");
        System.out.println(inv.summary());
    }

    private void logMaintenance() {
        System.out.println("--- Log Maintenance Request ---");
        displayProperties();
        int pid = inInt("Property ID where unit is located: ");
        Property p = properties.get(pid);
        if (p == null) {
            System.out.println("Invalid property.");
            return;
        }
        if (p.getUnits().isEmpty()) {
            System.out.println("Property has no units.");
            return;
        }
        System.out.println("Units at this property:");
        for (Unit u : p.getUnits()) System.out.println(u);
        String unitNumber = inString("Unit number: ");
        Unit unit = p.findUnitByNumber(unitNumber);
        if (unit == null) {
            System.out.println("Unit not found.");
            return;
        }

        displayTenants();
        int tid = inInt("Tenant ID reporting (must be occupant): ");
        Tenant tenant = tenants.get(tid);
        if (tenant == null) {
            System.out.println("Invalid tenant ID.");
            return;
        }
        // ensure tenant is occupant (simple check: lease tenant == provided and unit is leased)
        if (!unit.isOccupied() || unit.getCurrentLease() == null || unit.getCurrentLease().getTenant().getId() != tenant.getId()) {
            System.out.println("Warning: tenant does not appear to be current occupant of this unit.");
            // Allow logging but warn
        }

        String desc = inString("Issue description: ");
        MaintenanceRequest req = new MaintenanceRequest(nextMaintenanceId++, unit, tenant, LocalDate.now(), desc);
        maintenanceLog.put(req.getId(), req);
        System.out.println("Maintenance request logged:");
        System.out.println(req);
    }

    private void displayUnits() {
        System.out.println("--- Display Units & Occupancy ---");
        if (properties.isEmpty()) {
            System.out.println("No properties found.");
            return;
        }
        for (Property p : properties.values()) {
            System.out.println(p);
            for (Unit u : p.getUnits()) {
                System.out.println("   " + u + " | Occupied: " + u.isOccupied() +
                        (u.isOccupied() && u.getCurrentLease() != null ? " | LeaseID: " + u.getCurrentLease().getId() : ""));
            }
        }
    }

    private void displayInvoicesAndStatus() {
        System.out.println("--- Invoices ---");
        if (invoices.isEmpty()) {
            System.out.println("No invoices generated yet.");
            return;
        }
        for (RentInvoice inv : invoices.values()) {
            System.out.println(inv.summary());
        }
    }

    private void displayMaintenanceLog() {
        System.out.println("--- Maintenance Log ---");
        if (maintenanceLog.isEmpty()) {
            System.out.println("No maintenance requests.");
            return;
        }
        for (MaintenanceRequest mr : maintenanceLog.values()) {
            System.out.println(mr);
        }
    }


    private void displayProperties() {
        for (Property p : properties.values()) System.out.println(p);
    }

    private void displayTenants() {
        System.out.println("Tenants:");
        for (Tenant t : tenants.values()) System.out.println(t);
    }

    private void displayLeases() {
        System.out.println("Leases:");
        for (Lease l : leases.values()) System.out.println(l.summary());
    }

    private void displayOpenInvoices() {
        System.out.println("Open / Unpaid Invoices:");
        for (RentInvoice inv : invoices.values()) {
            if (!inv.isPaid()) System.out.println(inv.brief());
        }
    }

    private List<Unit> getAllVacantUnits() {
        List<Unit> list = new ArrayList<>();
        for (Property p : properties.values()) {
            for (Unit u : p.getUnits()) {
                if (!u.isOccupied()) list.add(u);
            }
        }
        return list;
    }

    private Unit.Type pickUnitType() {
        System.out.println("Unit Type options:");
        for (Unit.Type t : Unit.Type.values()) System.out.println(" - " + t);
        String typeStr = inString("Type: ");
        try {
            return Unit.Type.valueOf(typeStr.toUpperCase());
        } catch (Exception e) {
            System.out.println("Invalid type; defaulting to STUDIO.");
            return Unit.Type.STUDIO;
        }
    }

    private RentInvoice createInvoiceForLease(Lease lease) {
        // Business rule: generate invoice per lease cycle before payment
        // For simplicity generate next month's invoice
        LocalDate invoiceDate = LocalDate.now();
        LocalDate dueDate = invoiceDate.plusDays(7); // due in 7 days by policy (example)
        double baseRent = lease.getMonthlyRent();
        double penalty = lease.getLatePenaltyPercent();
        // For display, include any extra charges (none here)
        double amountDue = baseRent;
        RentInvoice inv = new RentInvoice(nextInvoiceId++, lease, invoiceDate, dueDate, amountDue, penalty);
        lease.addInvoice(inv);
        return inv;
    }

    

    private static String inString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int inInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer. Try again.");
            }
        }
    }

    private static double inDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            if (s.isBlank()) return 0;
            try {
                double d = Double.parseDouble(s);
                if (d < 0) {
                    System.out.println("Enter a non-negative number.");
                    continue;
                }
                return d;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }

    private static LocalDate inDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            try {
                return LocalDate.parse(s, DF);
            } catch (Exception e) {
                System.out.println("Invalid date format. Use YYYY-MM-DD.");
            }
        }
    }

    
    private void seedSampleData() {
        Property p1 = new Property(nextPropertyId++, "Oakwood Apartments", "12 Oak St");
        Property p2 = new Property(nextPropertyId++, "Maple Complex", "99 Maple Ave");
        properties.put(p1.getId(), p1);
        properties.put(p2.getId(), p2);

        Unit u1 = new Unit("101", Unit.Type.ONE_BEDROOM, 12000, p1);
        Unit u2 = new Unit("102", Unit.Type.TWO_BEDROOM, 16000, p1);
        Unit u3 = new Unit("A1", Unit.Type.STUDIO, 8000, p2);
        p1.addUnit(u1); p1.addUnit(u2); p2.addUnit(u3);

        Tenant t1 = new Tenant(nextTenantId++, "Ravi Kumar", "9876543210", "ravi@example.com");
        Tenant t2 = new Tenant(nextTenantId++, "Anita Sharma", "9123456780", "anita@example.com");
        tenants.put(t1.getId(), t1); tenants.put(t2.getId(), t2);

        // create one lease to show occupancy
        Lease l1 = new Lease(nextLeaseId++, u1, t1, LocalDate.now().minusMonths(1), LocalDate.now().plusMonths(11), u1.getMonthlyRent(), "MONTHLY", 2.0);
        leases.put(l1.getId(), l1);
        u1.setOccupied(true);
        u1.setCurrentLease(l1);
        t1.addLease(l1);
    }


    static class Property {
        private final int id;
        private String name;
        private String address;
        private final List<Unit> units = new ArrayList<>();

        public Property(int id, String name, String address) {
            this.id = id;
            this.name = name;
            this.address = address;
        }

        public void addUnit(Unit u) {
            units.add(u);
        }

        public Unit findUnitByNumber(String num) {
            for (Unit u : units) if (u.getUnitNumber().equalsIgnoreCase(num)) return u;
            return null;
        }

        public int getId() { return id; }
        public List<Unit> getUnits() { return units; }

        @Override
        public String toString() {
            return String.format("Property[%d] %s - %s (Units: %d)", id, name, address, units.size());
        }
    }

    static class Unit {
        enum Type { STUDIO, ONE_BEDROOM, TWO_BEDROOM, PENTHOUSE }

        private final String unitNumber;
        private final Type type;
        private double monthlyRent;
        private boolean occupied = false;
        private final Property property; // aggregation: unit belongs to property
        private Lease currentLease;

        public Unit(String unitNumber, Type type, double monthlyRent, Property property) {
            this.unitNumber = unitNumber;
            this.type = type;
            this.monthlyRent = monthlyRent;
            this.property = property;
        }

        public String getUnitNumber() { return unitNumber; }
        public Type getType() { return type; }
        public double getMonthlyRent() { return monthlyRent; }
        public boolean isOccupied() { return occupied; }
        public void setOccupied(boolean occ) { this.occupied = occ; }
        public Property getProperty() { return property; }
        public Lease getCurrentLease() { return currentLease; }
        public void setCurrentLease(Lease lease) { this.currentLease = lease; }

        @Override
        public String toString() {
            return String.format("Unit[%s | %s | Rent: %.2f]", unitNumber, type, monthlyRent);
        }
    }

    static class Tenant {
        private final int id;
        private String name;
        private String phone;
        private String email;
        private final List<Lease> leases = new ArrayList<>();

        public Tenant(int id, String name, String phone, String email) {
            this.id = id;
            this.name = name;
            this.phone = phone;
            this.email = email;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public void addLease(Lease l) { leases.add(l); }

        @Override
        public String toString() {
            return String.format("Tenant[%d] %s (%s, %s)", id, name, phone, email);
        }
    }

    static class Lease {
        private final int id;
        private final Unit unit;
        private final Tenant tenant;
        private final LocalDate startDate;
        private final LocalDate endDate;
        private final double monthlyRent;
        private final String cycle;
        private final double latePenaltyPercent;
        private final List<RentInvoice> invoices = new ArrayList<>();

        public Lease(int id, Unit unit, Tenant tenant, LocalDate startDate, LocalDate endDate, double monthlyRent, String cycle, double latePenaltyPercent) {
            this.id = id;
            this.unit = unit;
            this.tenant = tenant;
            this.startDate = startDate;
            this.endDate = endDate;
            this.monthlyRent = monthlyRent;
            this.cycle = cycle;
            this.latePenaltyPercent = latePenaltyPercent;
        }

        public int getId() { return id; }
        public Tenant getTenant() { return tenant; }
        public Unit getUnit() { return unit; }
        public double getMonthlyRent() { return monthlyRent; }
        public double getLatePenaltyPercent() { return latePenaltyPercent; }

        public boolean isActiveOn(LocalDate date) {
            return (date.isEqual(startDate) || date.isAfter(startDate)) && date.isBefore(endDate);
        }

        public void addInvoice(RentInvoice inv) { invoices.add(inv); }
        public List<RentInvoice> getInvoices() { return invoices; }

        public String summary() {
            return String.format("Lease[%d] Unit:%s Property:%s Tenant:%s Period:%s to %s Rent:%.2f",
                    id, unit.getUnitNumber(), unit.getProperty().toString(), tenant.getName(), startDate.format(DF), endDate.format(DF), monthlyRent);
        }
    }

    
    interface Payable {
        double getAmountDue();
        void applyPayment(Payment payment);
        boolean isPaid();
    }

    static class RentInvoice implements Payable {
        private final int id;
        private final Lease lease;
        private final LocalDate invoiceDate;
        private final LocalDate dueDate;
        private double amount; // base amount without penalty
        private final double latePenaltyPercent;
        private final List<Payment> payments = new ArrayList<>();
        private double extraCharges = 0;

        public RentInvoice(int id, Lease lease, LocalDate invoiceDate, LocalDate dueDate, double amount, double latePenaltyPercent) {
            this.id = id;
            this.lease = lease;
            this.invoiceDate = invoiceDate;
            this.dueDate = dueDate;
            this.amount = amount;
            this.latePenaltyPercent = latePenaltyPercent;
        }

        public int getId() { return id; }
        public Lease getLease() { return lease; }
        public LocalDate getDueDate() { return dueDate; }

        public double getLatePenaltyAmount() {
            return (amount + extraCharges) * (latePenaltyPercent / 100.0);
        }

        @Override
        public double getAmountDue() {
            double paid = payments.stream().mapToDouble(Payment::getAmount).sum();
            double principal = amount + extraCharges;
            double penalty = 0;
            if (LocalDate.now().isAfter(dueDate)) {
                penalty = getLatePenaltyAmount();
            }
            return Math.max(0, principal + penalty - paid);
        }

        @Override
        public void applyPayment(Payment payment) {
            // if payment after due date include penalty
            payments.add(payment);
            payment.setInvoice(this);
        }

        @Override
        public boolean isPaid() {
            double totalPaid = payments.stream().mapToDouble(Payment::getAmount).sum();
            double principal = amount + extraCharges;
            double penalty = 0;
            if (LocalDate.now().isAfter(dueDate)) penalty = getLatePenaltyAmount();
            return totalPaid >= (principal + penalty);
        }

        public String brief() {
            return String.format("Invoice[%d] Lease:%d Tenant:%s Due:%s AmountDue:%.2f Paid:%.2f PaidStatus:%s",
                    id, lease.getId(), lease.getTenant().getName(), dueDate.format(DF), getAmountDue(),
                    payments.stream().mapToDouble(Payment::getAmount).sum(), isPaid() ? "PAID" : "UNPAID");
        }

        public String summary() {
            double paid = payments.stream().mapToDouble(Payment::getAmount).sum();
            double principal = amount + extraCharges;
            double penaltyNow = LocalDate.now().isAfter(dueDate) ? getLatePenaltyAmount() : 0;
            return String.format("Invoice[%d]\n  Lease:%d Unit:%s Tenant:%s\n  InvoiceDate:%s DueDate:%s\n  Charges: %.2f Extra: %.2f Penalty(if late): %.2f\n  Total: %.2f Paid: %.2f Status: %s",
                    id, lease.getId(), lease.getUnit().getUnitNumber(), lease.getTenant().getName(),
                    invoiceDate.format(DF), dueDate.format(DF), amount, extraCharges, penaltyNow, principal + penaltyNow, paid, isPaid() ? "PAID" : "UNPAID");
        }
    }

    static class Payment {
        private final String transactionId;
        private final double amount;
        private final LocalDate paymentDate;
        private RentInvoice invoice; // the invoice this payment is for

        public Payment(String transactionId, double amount, LocalDate paymentDate, RentInvoice invoice) {
            this.transactionId = transactionId;
            this.amount = amount;
            this.paymentDate = paymentDate;
            this.invoice = invoice;
        }
        public String getTransactionId() { return transactionId; }
        public double getAmount() { return amount; }
        public LocalDate getPaymentDate() { return paymentDate; }
        public void setInvoice(RentInvoice invoice) { this.invoice = invoice; }
        public RentInvoice getInvoice() { return invoice; }
    }
    static class MaintenanceRequest {
        enum Status { OPEN, IN_PROGRESS, RESOLVED, CLOSED }
        private final int id;
        private final Unit unit;
        private final Tenant tenant;
        private final LocalDate reportedDate;
        private final String description;
        private Status status = Status.OPEN;
        private String resolutionNotes;

        public MaintenanceRequest(int id, Unit unit, Tenant tenant, LocalDate reportedDate, String description) {
            this.id = id;
            this.unit = unit;
            this.tenant = tenant;
            this.reportedDate = reportedDate;
            this.description = description;
        }

        public int getId() { return id; }
        public Status getStatus() { return status; }
        public void setStatus(Status status) { this.status = status; }

        @Override
        public String toString() {
            return String.format("MR[%d] Unit:%s Tenant:%s Date:%s Status:%s Desc:%s Notes:%s",
                    id, unit.getUnitNumber(), tenant.getName(), reportedDate.format(DF), status, description,
                    resolutionNotes == null ? "-" : resolutionNotes);
        }
    }
}




