import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    private String type;
    private String description;
    private double amount;
    private String category;
    private String date;

    private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    public Transaction(String type, String description, double amount, String category) {
        this.type        = type;
        this.description = description;
        this.amount      = amount;
        this.category    = category;
        this.date        = LocalDateTime.now().format(FORMATTER);
    }

    public Transaction(String type, String description, double amount, String category, String date) {
        this.type        = type;
        this.description = description;
        this.amount      = amount;
        this.category    = category;
        this.date        = date;
    }

    public String getType()        { return type; }
    public String getDescription() { return description; }
    public double getAmount()      { return amount; }
    public String getCategory()    { return category; }
    public String getDate()        { return date; }

    public String toFileString() {
        return type + "|" + description + "|" + amount + "|" + category + "|" + date;
    }

    public static Transaction fromFileString(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 5) return null;
        return new Transaction(parts[0], parts[1],
            Double.parseDouble(parts[2]), parts[3], parts[4]);
    }

    @Override
    public String toString() {
        String sign = type.equals("CREDIT") ? "+" : "-";
        return String.format("%-16s | %-12s | %-25s | %-14s | %s%.2f",
            date, category, description, type, sign, amount);
    }
}
