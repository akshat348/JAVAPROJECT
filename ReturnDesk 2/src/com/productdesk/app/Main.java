package com.productdesk.app;

import com.productdesk.exception.ReturnException;
import com.productdesk.model.Invoice;
import com.productdesk.model.InvoiceItem;
import com.productdesk.model.Product;
import com.productdesk.model.ReturnRequest;
import com.productdesk.model.ReturnStatus;
import com.productdesk.service.EligibilityService;
import com.productdesk.service.InvoiceService;
import com.productdesk.service.ReportService;
import com.productdesk.service.ReturnService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/** Console UI. No SQL and no business rules here - it only talks to the service layer. */
public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final InvoiceService invoiceService = new InvoiceService();
    private static final ReturnService returnService = new ReturnService();
    private static final ReportService reportService = new ReportService();

    public static void main(String[] args) {
        System.out.println("=====================================");
        System.out.println("   PRODUCT RETURN AND REFUND DESK");
        System.out.println("   (Return window: " + EligibilityService.RETURN_WINDOW_DAYS + " days)");
        System.out.println("=====================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");
            try {
                switch (choice) {
                    case 1: showAllInvoices(); break;
                    case 2: showInvoiceDetails(); break;
                    case 3: addInvoice(); break;
                    case 4: createReturnRequest(); break;
                    case 5: reviewPendingRequests(); break;
                    case 6: processApprovedRequests(); break;
                    case 7: showReports(); break;
                    case 0: running = false; break;
                    default: System.out.println("Invalid choice, try again.");
                }
            } catch (ReturnException e) {
                // every custom exception (and DatabaseException) ends up here
                System.out.println("\n[ERROR] " + e.getMessage());
            }
        }
        System.out.println("Thank you. Goodbye!");
    }

    private static void printMenu() {
        System.out.println("\n------------- MAIN MENU -------------");
        System.out.println("1. View all invoices");
        System.out.println("2. View invoice details (items & returnable qty)");
        System.out.println("3. Add new invoice");
        System.out.println("4. Create return request");
        System.out.println("5. Review pending requests (Approve / Reject)");
        System.out.println("6. Process approved requests (Refund / Exchange)");
        System.out.println("7. Reports");
        System.out.println("0. Exit");
    }

    // ---------------- 1. invoices ----------------
    private static void showAllInvoices() throws ReturnException {
        List<Invoice> invoices = invoiceService.listInvoices();
        if (invoices.isEmpty()) {
            System.out.println("No invoices found.");
            return;
        }
        System.out.printf("%-12s %-20s %-12s%n", "INVOICE NO", "CUSTOMER", "DATE");
        for (Invoice inv : invoices) {
            System.out.printf("%-12s %-20s %-12s%n",
                    inv.getInvoiceNumber(), inv.getCustomerName(), inv.getPurchaseDate());
        }
    }

    private static void showInvoiceDetails() throws ReturnException {
        String number = readText("Enter invoice number: ");
        printInvoice(invoiceService.getInvoice(number));
    }

    private static void printInvoice(Invoice inv) {
        System.out.println("\nInvoice: " + inv.getInvoiceNumber() + "   Customer: " + inv.getCustomerName()
                + "   Date: " + inv.getPurchaseDate());
        System.out.printf("%-8s %-20s %-6s %-10s %-10s %-10s%n",
                "ITEM ID", "PRODUCT", "QTY", "PRICE", "USED", "REMAINING");
        for (InvoiceItem item : inv.getItems()) {
            System.out.printf("%-8d %-20s %-6d %-10.2f %-10d %-10d%s%n",
                    item.getInvoiceItemId(), item.getProductName(), item.getQuantity(),
                    item.getUnitPrice(), item.getUsedQuantity(), item.getRemainingQuantity(),
                    item.isReturnable() ? "" : "  (non-returnable)");
        }
    }

    private static void addInvoice() throws ReturnException {
        String number = readText("New invoice number: ");
        String customer = readText("Customer name: ");
        LocalDate date = readDate("Purchase date (yyyy-mm-dd): ");

        Invoice invoice = new Invoice(0, number, customer, date);

        List<Product> products = invoiceService.listProducts();
        System.out.println("\nAvailable products:");
        for (Product p : products) {
            System.out.println("  " + p.getProductId() + " - " + p.getProductName());
        }

        boolean more = true;
        while (more) {
            int productId = readInt("Product ID: ");
            if (invoiceService.findProduct(productId) == null) {
                System.out.println("That product does not exist.");
            } else {
                int qty = readInt("Quantity: ");
                double price = readDouble("Unit price: ");
                if (qty <= 0 || price < 0) {
                    System.out.println("Quantity must be > 0 and price cannot be negative.");
                } else {
                    invoice.addItem(new InvoiceItem(productId, qty, price));
                }
            }
            more = readText("Add another item? (y/n): ").equalsIgnoreCase("y");
        }
        invoiceService.addInvoice(invoice);
        System.out.println("Invoice saved successfully.");
    }

    // ---------------- 4. create return ----------------
    private static void createReturnRequest() throws ReturnException {
        String number = readText("Enter invoice number: ");
        Invoice invoice = invoiceService.getInvoice(number);
        printInvoice(invoice);

        int itemId = readInt("\nEnter ITEM ID to return: ");
        int qty = readInt("Quantity to return: ");
        String reason = readText("Reason for return: ");

        ReturnRequest r = returnService.createRequest(number, itemId, qty, reason);
        System.out.println("\nValidation passed. Return request #" + r.getReturnId()
                + " saved with status PENDING.");
    }

    // ---------------- 5. approve / reject ----------------
    private static void reviewPendingRequests() throws ReturnException {
        List<ReturnRequest> pending = returnService.listByStatus(ReturnStatus.PENDING);
        if (pending.isEmpty()) {
            System.out.println("No pending requests.");
            return;
        }
        System.out.println("\nPending requests:");
        for (ReturnRequest r : pending) {
            System.out.println("  " + r);
        }
        int id = readInt("\nEnter return ID to decide (0 to cancel): ");
        if (id == 0) {
            return;
        }
        String decision = readText("Approve or Reject? (A/R): ");
        if (decision.equalsIgnoreCase("A")) {
            returnService.approve(id);
            System.out.println("Request #" + id + " APPROVED.");
        } else if (decision.equalsIgnoreCase("R")) {
            String reason = readText("Rejection reason: ");
            returnService.reject(id, reason);
            System.out.println("Request #" + id + " REJECTED.");
        } else {
            System.out.println("Invalid option. Nothing changed.");
        }
    }

    // ---------------- 6. refund / exchange ----------------
    private static void processApprovedRequests() throws ReturnException {
        List<ReturnRequest> approved = returnService.listByStatus(ReturnStatus.APPROVED);
        if (approved.isEmpty()) {
            System.out.println("No approved requests waiting for refund/exchange.");
            return;
        }
        System.out.println("\nApproved requests:");
        for (ReturnRequest r : approved) {
            System.out.println("  " + r);
        }
        int id = readInt("\nEnter return ID to process (0 to cancel): ");
        if (id == 0) {
            return;
        }
        int type = readInt("1 = Refund, 2 = Exchange: ");
        if (type == 1) {
            double amount = returnService.previewRefund(id);
            System.out.printf("Refund amount (unit price x quantity) = %.2f%n", amount);
            String method = readText("Refund method (Cash/UPI/Card): ");
            String ref = readText("Reference number: ");
            returnService.refund(id, method, ref);
            System.out.println("Refund recorded. Request #" + id + " is now REFUNDED.");
        } else if (type == 2) {
            for (Product p : invoiceService.listProducts()) {
                System.out.println("  " + p.getProductId() + " - " + p.getProductName());
            }
            int productId = readInt("Replacement product ID: ");
            String notes = readText("Notes: ");
            returnService.exchange(id, productId, notes);
            System.out.println("Exchange recorded. Request #" + id + " is now EXCHANGED.");
        } else {
            System.out.println("Invalid option. Nothing changed.");
        }
    }

    // ---------------- 7. reports ----------------
    private static void showReports() throws ReturnException {
        System.out.println("\n=== Product-wise return frequency ===");
        Map<String, Integer> freq = reportService.productWiseReturnFrequency();
        for (Map.Entry<String, Integer> e : freq.entrySet()) {
            System.out.printf("%-20s : %d request(s)%n", e.getKey(), e.getValue());
        }
        if (freq.isEmpty()) System.out.println("(no data)");

        System.out.println("\n=== Product-wise refund totals ===");
        Map<String, Double> refunds = reportService.productWiseRefundTotals();
        double grand = 0;
        for (Map.Entry<String, Double> e : refunds.entrySet()) {
            System.out.printf("%-20s : %.2f%n", e.getKey(), e.getValue());
            grand += e.getValue();
        }
        if (refunds.isEmpty()) System.out.println("(no data)");
        else System.out.printf("%-20s : %.2f%n", "TOTAL REFUNDED", grand);

        System.out.println("\n=== Rejection summary (by reason) ===");
        Map<String, Integer> rejections = reportService.rejectionSummary();
        for (Map.Entry<String, Integer> e : rejections.entrySet()) {
            System.out.printf("%-30s : %d%n", e.getKey(), e.getValue());
        }
        if (rejections.isEmpty()) System.out.println("(no data)");

        System.out.println("\n=== Status summary ===");
        Map<ReturnStatus, Integer> statuses = reportService.statusSummary();
        for (ReturnStatus s : ReturnStatus.values()) {
            System.out.printf("%-10s : %d%n", s, statuses.getOrDefault(s, 0));
        }
    }

    // ---------------- input helpers ----------------
    private static String readText(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readText(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            try {
                return Double.parseDouble(readText(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            try {
                return LocalDate.parse(readText(prompt));
            } catch (DateTimeParseException e) {
                System.out.println("Use format yyyy-mm-dd, e.g. 2026-11-20.");
            }
        }
    }
}
