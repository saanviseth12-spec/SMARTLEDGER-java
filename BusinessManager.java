import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class BusinessManager {

    private static final String REGISTRY_FILE = "businesses.txt";
    private List<String> businessNames;

    public BusinessManager() {
        businessNames = new ArrayList<>();
        loadRegistry();
    }

    // ── Registry: list of all shop names ─────────────────────────────────
    private void loadRegistry() {
        File f = new File(REGISTRY_FILE);
        if (!f.exists()) return;
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) businessNames.add(line);
            }
        } catch (IOException e) {
            System.out.println("  [Warning] Could not load business list.");
        }
    }

    private void saveRegistry() {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(REGISTRY_FILE))) {
            for (String name : businessNames) {
                w.write(name);
                w.newLine();
            }
        } catch (IOException e) {
            System.out.println("  [Warning] Could not save business list.");
        }
    }

    // ── Public API ────────────────────────────────────────────────────────
    public List<String> getBusinessNames() {
        return businessNames;
    }

    public boolean hasBusinesses() {
        return !businessNames.isEmpty();
    }

    public boolean exists(String name) {
        for (String n : businessNames)
            if (n.equalsIgnoreCase(name)) return true;
        return false;
    }

    // Add a new business and return its Ledger
    public Ledger createBusiness(String name) {
        businessNames.add(name);
        saveRegistry();
        return new Ledger(name);
    }

    // Delete a business by index (0-based), returns true on success
    public boolean deleteBusiness(int index) {
        if (index < 0 || index >= businessNames.size()) return false;
        String name = businessNames.get(index);
        Ledger ledger = new Ledger(name);
        ledger.deleteDataFile();           // remove the shop's data file
        businessNames.remove(index);
        saveRegistry();
        return true;
    }

    // Load a ledger for an existing business
    public Ledger loadBusiness(int index) {
        if (index < 0 || index >= businessNames.size()) return null;
        return new Ledger(businessNames.get(index));
    }

    public int getCount() {
        return businessNames.size();
    }
}
