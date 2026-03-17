import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

public class LoginScreen extends JDialog {

    private static final String CREDS_FILE = "credentials.txt";
    private static final Color PRIMARY  = new Color(37, 99, 235);
    private static final Color WHITE    = Color.WHITE;
    private static final Color BG       = new Color(245, 247, 250);
    private static final Color MUTED    = new Color(100, 110, 130);
    private static final Color DANGER   = new Color(220, 38, 38);
    private static final Color SUCCESS  = new Color(22, 163, 74);
    private static final Color BORDER   = new Color(200, 210, 225);

    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JLabel         errorLabel;
    private boolean        loginSuccess = false;

    public LoginScreen() {
        super((Frame) null, "Smart Ledger — Login", true);
        if (!credentialsExist()) {
            showSetupScreen();
        } else {
            buildLoginUI();
        }
        setSize(380, 430);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }

    // ════════════════════════════════════════════════════════════════════
    //  FIRST TIME SETUP
    // ════════════════════════════════════════════════════════════════════
    private void showSetupScreen() {
        setTitle("Smart Ledger — Setup");
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);

        // Banner
        JPanel banner = buildBanner("First Time Setup", "Create your login credentials");
        root.add(banner, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JTextField newUser   = styledTextField();
        JPasswordField newPass  = styledPasswordField();
        JPasswordField confPass = styledPasswordField();
        JLabel errLbl = errorLbl();

        form.add(fieldLabel("Choose Username")); form.add(Box.createVerticalStrut(5));
        form.add(newUser);                       form.add(Box.createVerticalStrut(14));
        form.add(fieldLabel("Choose Password")); form.add(Box.createVerticalStrut(5));
        form.add(newPass);                       form.add(Box.createVerticalStrut(14));
        form.add(fieldLabel("Confirm Password")); form.add(Box.createVerticalStrut(5));
        form.add(confPass);                      form.add(Box.createVerticalStrut(8));
        form.add(errLbl);                        form.add(Box.createVerticalStrut(6));

        JButton saveBtn = actionButton("Create Account", PRIMARY);
        form.add(saveBtn);
        root.add(form, BorderLayout.CENTER);
        setContentPane(root);

        saveBtn.addActionListener(e -> {
            String u  = newUser.getText().trim();
            String p  = new String(newPass.getPassword()).trim();
            String cp = new String(confPass.getPassword()).trim();

            if (u.isEmpty() || p.isEmpty()) {
                errLbl.setText("Username and password cannot be empty."); return;
            }
            if (u.length() < 3) {
                errLbl.setText("Username must be at least 3 characters."); return;
            }
            if (p.length() < 4) {
                errLbl.setText("Password must be at least 4 characters."); return;
            }
            if (!p.equals(cp)) {
                errLbl.setText("Passwords do not match."); return;
            }
            saveCredentials(u, p);
            JOptionPane.showMessageDialog(this,
                "Account created! Please login now.",
                "Setup Complete", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            // Reopen as login
            LoginScreen ls = new LoginScreen();
            ls.setVisible(true);
            if (ls.isLoginSuccess()) loginSuccess = true;
        });
    }

    // ════════════════════════════════════════════════════════════════════
    //  LOGIN UI
    // ════════════════════════════════════════════════════════════════════
    private void buildLoginUI() {
        setTitle("Smart Ledger — Login");
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);

        root.add(buildBanner("Smart Ledger", "Business Account Manager"), BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        usernameField = styledTextField();
        passwordField = styledPasswordField();
        errorLabel    = errorLbl();

        form.add(fieldLabel("Username")); form.add(Box.createVerticalStrut(5));
        form.add(usernameField);          form.add(Box.createVerticalStrut(14));
        form.add(fieldLabel("Password")); form.add(Box.createVerticalStrut(5));
        form.add(passwordField);          form.add(Box.createVerticalStrut(8));
        form.add(errorLabel);             form.add(Box.createVerticalStrut(6));

        JButton loginBtn = actionButton("Login", PRIMARY);
        form.add(loginBtn);
        form.add(Box.createVerticalStrut(12));

        // Change password link
        JButton changeBtn = new JButton("Change Password");
        changeBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        changeBtn.setForeground(PRIMARY);
        changeBtn.setBackground(WHITE);
        changeBtn.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        changeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        changeBtn.setFocusPainted(false);
        changeBtn.setContentAreaFilled(false);
        changeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        changeBtn.addActionListener(e -> showChangePasswordDialog());
        form.add(changeBtn);

        root.add(form, BorderLayout.CENTER);
        setContentPane(root);

        ActionListener doLogin = e -> attemptLogin();
        loginBtn.addActionListener(doLogin);
        passwordField.addActionListener(doLogin);
        usernameField.addActionListener(doLogin);
    }

    // ════════════════════════════════════════════════════════════════════
    //  CHANGE PASSWORD DIALOG
    // ════════════════════════════════════════════════════════════════════
    private void showChangePasswordDialog() {
        JDialog dlg = new JDialog(this, "Change Password", true);
        dlg.setSize(340, 320);
        dlg.setLocationRelativeTo(this);
        dlg.setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(WHITE);

        JLabel hdr = new JLabel("  Change Password");
        hdr.setFont(new Font("Arial", Font.BOLD, 14));
        hdr.setForeground(WHITE);
        hdr.setOpaque(true);
        hdr.setBackground(PRIMARY);
        hdr.setPreferredSize(new Dimension(0, 40));
        root.add(hdr, BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPasswordField oldPass  = styledPasswordField();
        JPasswordField newPass  = styledPasswordField();
        JPasswordField confPass = styledPasswordField();
        JLabel errLbl = errorLbl();

        form.add(fieldLabel("Current Password")); form.add(Box.createVerticalStrut(5));
        form.add(oldPass);                        form.add(Box.createVerticalStrut(12));
        form.add(fieldLabel("New Password"));     form.add(Box.createVerticalStrut(5));
        form.add(newPass);                        form.add(Box.createVerticalStrut(12));
        form.add(fieldLabel("Confirm New Password")); form.add(Box.createVerticalStrut(5));
        form.add(confPass);                       form.add(Box.createVerticalStrut(8));
        form.add(errLbl);
        root.add(form, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        btnRow.setBackground(WHITE);
        JButton cancel = new JButton("Cancel");
        JButton save   = new JButton("Save");
        save.setBackground(PRIMARY);
        save.setForeground(Color.BLACK);
        save.setFont(new Font("Arial", Font.BOLD, 13));
        save.setFocusPainted(false);
        cancel.addActionListener(e -> dlg.dispose());
        save.addActionListener(e -> {
            String[] saved = loadCredentials();
            if (saved == null) { errLbl.setText("Error reading credentials."); return; }
            String op = new String(oldPass.getPassword()).trim();
            String np = new String(newPass.getPassword()).trim();
            String cp = new String(confPass.getPassword()).trim();
            if (!op.equals(saved[1])) { errLbl.setText("Current password is incorrect."); return; }
            if (np.length() < 4)      { errLbl.setText("New password min 4 characters."); return; }
            if (!np.equals(cp))        { errLbl.setText("New passwords do not match.");    return; }
            saveCredentials(saved[0], np);
            JOptionPane.showMessageDialog(dlg, "Password changed successfully!", "Done",
                JOptionPane.INFORMATION_MESSAGE);
            dlg.dispose();
        });
        btnRow.add(cancel); btnRow.add(save);
        root.add(btnRow, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    // ════════════════════════════════════════════════════════════════════
    //  LOGIN LOGIC
    // ════════════════════════════════════════════════════════════════════
    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter username and password."); return;
        }
        String[] saved = loadCredentials();
        if (saved != null && username.equals(saved[0]) && password.equals(saved[1])) {
            loginSuccess = true;
            dispose();
        } else {
            errorLabel.setText("Incorrect username or password.");
            passwordField.setText("");
            passwordField.requestFocus();
        }
    }

    // ════════════════════════════════════════════════════════════════════
    //  FILE HELPERS
    // ════════════════════════════════════════════════════════════════════
    private boolean credentialsExist() {
        return new File(CREDS_FILE).exists();
    }

    private void saveCredentials(String username, String password) {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(CREDS_FILE))) {
            w.write(username); w.newLine();
            w.write(password); w.newLine();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save credentials.", "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private String[] loadCredentials() {
        try (BufferedReader r = new BufferedReader(new FileReader(CREDS_FILE))) {
            String u = r.readLine();
            String p = r.readLine();
            if (u != null && p != null) return new String[]{u.trim(), p.trim()};
        } catch (IOException ignored) {}
        return null;
    }

    // ════════════════════════════════════════════════════════════════════
    //  UI HELPERS
    // ════════════════════════════════════════════════════════════════════
    private JPanel buildBanner(String title, String subtitle) {
        JPanel banner = new JPanel();
        banner.setLayout(new BoxLayout(banner, BoxLayout.Y_AXIS));
        banner.setBackground(PRIMARY);
        banner.setBorder(BorderFactory.createEmptyBorder(28, 20, 22, 20));

        JLabel icon = new JLabel("SL");
        icon.setFont(new Font("Arial", Font.BOLD, 26));
        icon.setForeground(WHITE);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel t = new JLabel(title);
        t.setFont(new Font("Arial", Font.BOLD, 18));
        t.setForeground(WHITE);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel s = new JLabel(subtitle);
        s.setFont(new Font("Arial", Font.PLAIN, 12));
        s.setForeground(new Color(180, 210, 255));
        s.setAlignmentX(Component.CENTER_ALIGNMENT);

        banner.add(icon);
        banner.add(Box.createVerticalStrut(10));
        banner.add(t);
        banner.add(Box.createVerticalStrut(4));
        banner.add(s);
        return banner;
    }

    private JTextField styledTextField() {
        JTextField f = new JTextField();
        f.setFont(new Font("Arial", Font.PLAIN, 14));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        return f;
    }

    private JPasswordField styledPasswordField() {
        JPasswordField f = new JPasswordField();
        f.setFont(new Font("Arial", Font.PLAIN, 14));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        return f;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", Font.PLAIN, 12));
        l.setForeground(MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JLabel errorLbl() {
        JLabel l = new JLabel(" ");
        l.setFont(new Font("Arial", Font.PLAIN, 12));
        l.setForeground(DANGER);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JButton actionButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public boolean isLoginSuccess() { return loginSuccess; }

    // ════════════════════════════════════════════════════════════════════
    //  MAIN
    // ════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            LoginScreen login = new LoginScreen();
            login.setVisible(true);
            if (login.isLoginSuccess()) new SmartLedgerGUI();
            else System.exit(0);
        });
    }
}
