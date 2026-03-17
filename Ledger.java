import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Ledger {
    private String shopName;
    private List<Transaction> transactions;

    public Ledger(String shopName) {
        this.shopName     = shopName;
        this.transactions = new ArrayList<>();
        loadFromFile();
    }

    public String getShopName() { return shopName; }

    // Each shop gets its own data file
    private String getFileName() {
        return "shop_" + shopName.replaceAll("[^a-zA-Z0-9]", "_") + ".txt";
    }

    // ── Add entries ───────────────────────────────────────────────────────
    public void addCredit(String description, double amount, String category) {
        transactions.add(new Transaction("CREDIT", description, amount, category));
        System.out.println("\n  ✔ Credit of Rs. " + String.format("%.2f", amount) + " added!");
        saveToFile();
    }

    public void addDebit(String description, double amount, String category) {
        transactions.add(new Transaction("DEBIT", description, amount, category));
        System.out.println("\n  ✔ Debit of Rs. " + String.format("%.2f", amount) + " added!");
        saveToFile();
    }

    // ── Calculations ──────────────────────────────────────────────────────
    public double getBalance() {
        double b = 0;
        for (Transaction t : transactions)
            b += t.getType().equals("CREDIT") ? t.getAmount() : -t.getAmount();
        return b;
    }

    public double getTotalIncome() {
        double total = 0;
        for (Transaction t : transactions)
            if (t.getType().equals("CREDIT")) total += t.getAmount();
        return total;
    }

    public double getTotalExpenses() {
        double total = 0;
        for (Transaction t : transactions)
            if (t.getType().equals("DEBIT")) total += t.getAmount();
        return total;
    }

    public int getTransactionCount() { return transactions.size(); }

    // ── Print transactions ────────────────────────────────────────────────
    public void printAllTransactions() {
        if (transactions.isEmpty()) { System.out.println("\n  No transactions yet."); return; }
        printHeader();
        for (Transaction t : transactions) System.out.println("  " + t);
        printFooter();
    }

    public void printCredits() {
        System.out.println("\n  --- INCOME / CREDIT ENTRIES ---");
        boolean found = false;
        for (Transaction t : transactions)
            if (t.getType().equals("CREDIT")) { System.out.println("  " + t); found = true; }
        if (!found) System.out.println("  No credit entries found.");
    }

    public void printDebits() {
        System.out.println("\n  --- EXPENSE / DEBIT ENTRIES ---");
        boolean found = false;
        for (Transaction t : transactions)
            if (t.getType().equals("DEBIT")) { System.out.println("  " + t); found = true; }
        if (!found) System.out.println("  No debit entries found.");
    }

    private void printHeader() {
        System.out.println("\n  " + "=".repeat(92));
        System.out.printf("  %-16s | %-12s | %-25s | %-14s | %s%n",
            "DATE & TIME", "CATEGORY", "DESCRIPTION", "TYPE", "AMOUNT (Rs.)");
        System.out.println("  " + "-".repeat(92));
    }

    private void printFooter() {
        System.out.println("  " + "=".repeat(92));
        System.out.printf("  %-58s Total Income   : Rs. %.2f%n", "", getTotalIncome());
        System.out.printf("  %-58s Total Expenses : Rs. %.2f%n", "", getTotalExpenses());
        System.out.printf("  %-58s Net Balance    : Rs. %.2f%n", "", getBalance());
        System.out.println("  " + "=".repeat(92));
    }

    // ── File I/O ──────────────────────────────────────────────────────────
    public void saveToFile() {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(getFileName()))) {
            w.write("SHOP:" + shopName);
            w.newLine();
            for (Transaction t : transactions) {
                w.write(t.toFileString());
                w.newLine();
            }
        } catch (IOException e) {
            System.out.println("  [Warning] Could not save: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        File file = new File(getFileName());
        if (!file.exists()) return;
        try (BufferedReader r = new BufferedReader(new FileReader(file))) {
            String line;
            boolean first = true;
            while ((line = r.readLine()) != null) {
                if (first) { first = false; continue; }
                Transaction t = Transaction.fromFileString(line);
                if (t != null) transactions.add(t);
            }
            if (!transactions.isEmpty())
                System.out.println("  ✔ Loaded " + transactions.size()
                    + " transaction(s) for [" + shopName + "]");
        } catch (IOException e) {
            System.out.println("  [Warning] Could not load: " + e.getMessage());
        }
    }

    // Delete this shop's saved data file
    public boolean deleteDataFile() {
        File f = new File(getFileName());
        return !f.exists() || f.delete();
    }
}
