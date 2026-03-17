import java.util.List;
import java.util.Scanner;

public class SmartLedger {

    static Scanner sc = new Scanner(System.in);
    static BusinessManager bm = new BusinessManager();
    static Ledger currentLedger = null;

    public static void main(String[] args) {
        printWelcomeBanner();

        // On first launch with no businesses, prompt to create one
        if (!bm.hasBusinesses()) {
            System.out.println("  No businesses found. Let's create your first one!");
            currentLedger = promptCreateBusiness();
        } else {
            // Auto-load the first business (most recent session)
            currentLedger = bm.loadBusiness(0);
            System.out.println("  Active business: [" + currentLedger.getShopName() + "]");
        }

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("  Enter your choice: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1": addCreditEntry();    break;
                case "2": addDebitEntry();     break;
                case "3": viewHistory();       break;
                case "4": checkBalance();      break;
                case "5":
                    currentLedger.saveToFile();
                    System.out.println("\n  ✔ Data saved successfully!");
                    pause();
                    break;
                case "6": manageBusinesses();  break;
                case "7":
                    printGoodbye();
                    running = false;
                    break;
                default:
                    System.out.println("\n  ✘ Invalid choice! Enter 1-7.");
                    pause();
            }
        }
        sc.close();
    }

    // ════════════════════════════════════════════════════════════════════
    //  BUSINESS MANAGER MENU
    // ════════════════════════════════════════════════════════════════════
    static void manageBusinesses() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("  ┌──────────────────────────────────────────┐");
            System.out.println("  │         MANAGE BUSINESSES                │");
            System.out.println("  ├──────────────────────────────────────────┤");
            System.out.println("  │   1.  View All Businesses                │");
            System.out.println("  │   2.  Switch to Another Business         │");
            System.out.println("  │   3.  Create New Business                │");
            System.out.println("  │   4.  Delete a Business                  │");
            System.out.println("  │   5.  Back to Main Menu                  │");
            System.out.println("  └──────────────────────────────────────────┘");
            System.out.print("  Choice: ");

            switch (sc.nextLine().trim()) {
                case "1": listBusinesses();     break;
                case "2": switchBusiness();     break;
                case "3":
                    currentLedger = promptCreateBusiness();
                    System.out.println("\n  ✔ Switched to new business: ["
                        + currentLedger.getShopName() + "]");
                    pause();
                    break;
                case "4": deleteBusiness();     break;
                case "5": back = true;          break;
                default:
                    System.out.println("  ✘ Invalid choice.");
                    pause();
            }
        }
    }

    // List all registered businesses
    static void listBusinesses() {
        List<String> names = bm.getBusinessNames();
        System.out.println("\n  --- REGISTERED BUSINESSES ---");
        System.out.println("  " + "-".repeat(40));
        for (int i = 0; i < names.size(); i++) {
            String marker = names.get(i).equals(currentLedger.getShopName()) ? " << ACTIVE" : "";
            System.out.printf("  %2d.  %s%s%n", (i + 1), names.get(i), marker);
        }
        System.out.println("  " + "-".repeat(40));
        System.out.println("  Total: " + names.size() + " business(es)");
        pause();
    }

    // Switch active business
    static void switchBusiness() {
        List<String> names = bm.getBusinessNames();
        if (names.size() <= 1) {
            System.out.println("\n  Only one business exists. Create another to switch.");
            pause();
            return;
        }
        System.out.println("\n  Select business to switch to:");
        for (int i = 0; i < names.size(); i++) {
            String marker = names.get(i).equals(currentLedger.getShopName()) ? " (current)" : "";
            System.out.printf("  %2d.  %s%s%n", (i + 1), names.get(i), marker);
        }
        System.out.print("  Enter number: ");
        try {
            int idx = Integer.parseInt(sc.nextLine().trim()) - 1;
            Ledger chosen = bm.loadBusiness(idx);
            if (chosen == null) {
                System.out.println("  ✘ Invalid selection.");
            } else {
                currentLedger = chosen;
                System.out.println("\n  ✔ Switched to [" + currentLedger.getShopName() + "]");
            }
        } catch (NumberFormatException e) {
            System.out.println("  ✘ Please enter a valid number.");
        }
        pause();
    }

    // Create a new business
    static Ledger promptCreateBusiness() {
        while (true) {
            System.out.print("\n  Enter new business/shop name: ");
            String name = sc.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("  ✘ Name cannot be empty.");
                continue;
            }
            if (bm.exists(name)) {
                System.out.println("  ✘ A business with that name already exists.");
                continue;
            }
            Ledger ledger = bm.createBusiness(name);
            System.out.println("  ✔ Business [" + name + "] created!");
            return ledger;
        }
    }

    // Delete a business
    static void deleteBusiness() {
        List<String> names = bm.getBusinessNames();
        if (names.isEmpty()) {
            System.out.println("\n  No businesses to delete.");
            pause();
            return;
        }
        System.out.println("\n  Select business to DELETE:");
        for (int i = 0; i < names.size(); i++)
            System.out.printf("  %2d.  %s%n", (i + 1), names.get(i));

        System.out.print("  Enter number (or 0 to cancel): ");
        try {
            int idx = Integer.parseInt(sc.nextLine().trim()) - 1;
            if (idx == -1) { System.out.println("  Cancelled."); pause(); return; }

            String nameToDelete = names.get(idx);

            // Confirm
            System.out.print("\n  ⚠  Are you sure you want to DELETE [" + nameToDelete
                + "] and ALL its data? (yes/no): ");
            String confirm = sc.nextLine().trim().toLowerCase();
            if (!confirm.equals("yes")) {
                System.out.println("  Cancelled. Business not deleted.");
                pause();
                return;
            }

            boolean wasActive = nameToDelete.equals(currentLedger.getShopName());
            bm.deleteBusiness(idx);
            System.out.println("\n  ✔ Business [" + nameToDelete + "] deleted.");

            // If we deleted the active business, switch to another or prompt new
            if (wasActive) {
                if (bm.hasBusinesses()) {
                    currentLedger = bm.loadBusiness(0);
                    System.out.println("  Auto-switched to [" + currentLedger.getShopName() + "]");
                } else {
                    System.out.println("  No businesses left. Please create a new one.");
                    currentLedger = promptCreateBusiness();
                }
            }
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            System.out.println("  ✘ Invalid selection.");
        }
        pause();
    }

    // ════════════════════════════════════════════════════════════════════
    //  LEDGER ACTIONS
    // ════════════════════════════════════════════════════════════════════
    static void addCreditEntry() {
        System.out.println("\n  ┌─────────────────────────────────┐");
        System.out.println("  │      ADD INCOME (CREDIT)        │");
        System.out.println("  └─────────────────────────────────┘");
        System.out.println("  Category:  1.Sales  2.Service  3.Investment  4.Loan  5.Other");
        System.out.print("  Choice: ");
        String cat = getCreditCategory(sc.nextLine().trim());
        System.out.print("  Description: ");
        String desc = sc.nextLine().trim();
        if (desc.isEmpty()) desc = "No description";
        double amount = getValidAmount();
        currentLedger.addCredit(desc, amount, cat);
        pause();
    }

    static void addDebitEntry() {
        System.out.println("\n  ┌─────────────────────────────────┐");
        System.out.println("  │      ADD EXPENSE (DEBIT)        │");
        System.out.println("  └─────────────────────────────────┘");
        System.out.println("  Category:  1.Purchase  2.Rent  3.Salary  4.Transport  5.Other");
        System.out.print("  Choice: ");
        String cat = getDebitCategory(sc.nextLine().trim());
        System.out.print("  Description: ");
        String desc = sc.nextLine().trim();
        if (desc.isEmpty()) desc = "No description";
        double amount = getValidAmount();
        currentLedger.addDebit(desc, amount, cat);
        pause();
    }

    static void viewHistory() {
        System.out.println("\n  1. All Transactions  2. Credits Only  3. Debits Only  4. Back");
        System.out.print("  Choice: ");
        switch (sc.nextLine().trim()) {
            case "1": currentLedger.printAllTransactions(); break;
            case "2": currentLedger.printCredits();         break;
            case "3": currentLedger.printDebits();          break;
            case "4": return;
            default:  System.out.println("  Invalid choice.");
        }
        pause();
    }

    static void checkBalance() {
        double balance  = currentLedger.getBalance();
        double income   = currentLedger.getTotalIncome();
        double expenses = currentLedger.getTotalExpenses();
        int    count    = currentLedger.getTransactionCount();

        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════╗");
        System.out.printf ("  ║   BALANCE SUMMARY                            ║%n");
        System.out.printf ("  ║   Business : %-31s║%n", currentLedger.getShopName());
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.printf ("  ║   Transactions   : %-25d║%n", count);
        System.out.printf ("  ║   Total Income   : Rs. %-21.2f║%n", income);
        System.out.printf ("  ║   Total Expenses : Rs. %-21.2f║%n", expenses);
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.printf ("  ║   NET BALANCE    : Rs. %-21.2f║%n", balance);
        System.out.println("  ╚══════════════════════════════════════════════╝");
        System.out.println(balance < 0 ? "\n  ⚠  Warning: Negative balance!"
                         : balance == 0 ? "\n  ℹ  Balance is zero."
                         : "\n  ✔  Business is in profit!");
        pause();
    }

    // ════════════════════════════════════════════════════════════════════
    //  HELPERS
    // ════════════════════════════════════════════════════════════════════
    static double getValidAmount() {
        while (true) {
            System.out.print("  Amount (Rs.): ");
            try {
                double a = Double.parseDouble(sc.nextLine().trim());
                if (a <= 0) System.out.println("  ✘ Must be greater than 0.");
                else return a;
            } catch (NumberFormatException e) {
                System.out.println("  ✘ Invalid amount.");
            }
        }
    }

    static String getCreditCategory(String c) {
        switch (c) {
            case "1": return "Sales";
            case "2": return "Service";
            case "3": return "Investment";
            case "4": return "Loan";
            default:  return "Other Income";
        }
    }

    static String getDebitCategory(String c) {
        switch (c) {
            case "1": return "Purchase";
            case "2": return "Rent/Utility";
            case "3": return "Salary";
            case "4": return "Transport";
            default:  return "Other Expense";
        }
    }

    static void pause() {
        System.out.print("\n  Press Enter to continue...");
        sc.nextLine();
    }

    static void printMenu() {
        String shop = currentLedger.getShopName();
        System.out.println();
        System.out.println("  ┌──────────────────────────────────────────────┐");
        System.out.printf ("  │  SMART LEDGER  >>  %-25s│%n", "[" + shop + "]");
        System.out.println("  ├──────────────────────────────────────────────┤");
        System.out.println("  │   1.  Add Income Entry   (Credit)            │");
        System.out.println("  │   2.  Add Expense Entry  (Debit)             │");
        System.out.println("  │   3.  View Transaction History               │");
        System.out.println("  │   4.  Check Balance Summary                  │");
        System.out.println("  │   5.  Save Data to File                      │");
        System.out.println("  │   6.  Manage Businesses  (Add/Switch/Delete) │");
        System.out.println("  │   7.  Exit                                   │");
        System.out.println("  └──────────────────────────────────────────────┘");
    }

    static void printWelcomeBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════╗");
        System.out.println("  ║                                                  ║");
        System.out.println("  ║        SMART LEDGER  v2.0                        ║");
        System.out.println("  ║        Multi-Business Account Manager            ║");
        System.out.println("  ║                                                  ║");
        System.out.println("  ╚══════════════════════════════════════════════════╝");
        System.out.println();
    }

    static void printGoodbye() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════╗");
        System.out.println("  ║   Thank you for using Smart Ledger!      ║");
        System.out.println("  ║   All data has been saved.               ║");
        System.out.println("  ║   Goodbye! Have a great business day.    ║");
        System.out.println("  ╚══════════════════════════════════════════╝");
        System.out.println();
    }
}
