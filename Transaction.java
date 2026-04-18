// Importing classes needed for date and time handling
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Transaction.java
 * This class represents a single financial transaction (income or expense).
 * It acts as a DATA MODEL — it only stores data, no business logic.
 * This is an example of ENCAPSULATION in Object-Oriented Programming.
 */
public class Transaction {

    // ── Private fields (Encapsulation — cannot be accessed directly from outside) ──
    private String type;         // Type of transaction: "CREDIT" (income) or "DEBIT" (expense)
    private String description;  // Short description e.g. "Sold 10 items"
    private double amount;       // Amount of money e.g. 500.0
    private String category;     // Category e.g. "Sales", "Rent", "Salary"
    private String date;         // Date and time when transaction was created

    // Date format pattern: day-month-year hours:minutes (e.g. 17-03-2026 10:30)
    private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    // ── CONSTRUCTOR 1: Used when creating a NEW transaction ───────────────
    // Date is automatically set to current date and time
    public Transaction(String type, String description, double amount, String category) {
        this.type        = type;
        this.description = description;
        this.amount      = amount;
        this.category    = category;
        this.date        = LocalDateTime.now().format(FORMATTER); // auto timestamp
    }

    // ── CONSTRUCTOR 2: Used when LOADING a transaction from file ──────────
    // Date is passed manually because it was already saved in the file
    public Transaction(String type, String description, double amount, String category, String date) {
        this.type        = type;
        this.description = description;
        this.amount      = amount;
        this.category    = category;
        this.date        = date; // use saved date instead of current time
    }

    // ── GETTERS: Public methods to safely read private fields ─────────────
    // No setters — once created, transaction data cannot be changed (Immutability)
    public String getType()        { return type; }
    public String getDescription() { return description; }
    public double getAmount()      { return amount; }
    public String getCategory()    { return category; }
    public String getDate()        { return date; }

    // ── toFileString(): Converts transaction to a single line for saving ──
    // Fields are joined using "|" as separator
    // Example output: CREDIT|wheat|10000.0|Sales|17-03-2026 18:40
    public String toFileString() {
        return type + "|" + description + "|" + amount + "|" + category + "|" + date;
    }

    // ── fromFileString(): Reads a saved line and creates a Transaction ────
    // This is a STATIC method — called without creating an object first
    // It splits the line by "|" and extracts each field
    public static Transaction fromFileString(String line) {
        String[] parts = line.split("\\|"); // split by pipe character

        // If line does not have exactly 5 parts, it is invalid — return null
        if (parts.length != 5) return null;

        // parts[0] = type, parts[1] = description, parts[2] = amount (String to double),
        // parts[3] = category, parts[4] = date
        return new Transaction(parts[0], parts[1],
            Double.parseDouble(parts[2]), // convert "10000.0" String to double number
            parts[3], parts[4]);
    }

    // ── toString(): Formats transaction as a readable table row ───────────
    // Used when printing transaction history in console
    // "+" shown for CREDIT, "-" shown for DEBIT
    @Override
    public String toString() {
        String sign = type.equals("CREDIT") ? "+" : "-";
        return String.format("%-16s | %-12s | %-25s | %-14s | %s%.2f",
            date, category, description, type, sign, amount);
    }
}