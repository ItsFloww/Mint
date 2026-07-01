import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class BankGUI extends JFrame {

    private static final Color PRIMARY = new Color(0x0D1B2A);
    private static final Color PRIMARY_LIGHT = new Color(0x1B2838);
    private static final Color ACCENT = new Color(0x00BFA5);
    private static final Color SURFACE = Color.WHITE;
    private static final Color BACKGROUND = new Color(0xF0F2F5);
    private static final Color SUCCESS = new Color(0x2E7D32);
    private static final Color ERROR = new Color(0xC62828);
    private static final Color TEXT_PRIMARY = new Color(0x0D1B2A);
    private static final Color TEXT_SECONDARY = new Color(0x607080);
    private static final Color TEXT_MUTED = new Color(0x90A0B0);
    private static final Color DIVIDER = new Color(0xE0E4E8);
    private static final Color INPUT_BG = new Color(0xF5F7FA);
    private static final Color INPUT_BORDER = new Color(0xD0D5DD);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_TINY = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font FONT_HUGE = new Font("Segoe UI", Font.BOLD, 30);
    private static final Font FONT_LARGE = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font FONT_MEDIUM = new Font("Segoe UI", Font.BOLD, 15);

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("MMM dd, yyyy  hh:mm a");

    private final Map<String, Account> accounts = new LinkedHashMap<>();
    private final ValidationService validationService = new ValidationService();
    private final AtomicInteger accountCounter = new AtomicInteger(1000);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);

    private Account currentAccount;
    private JLabel balanceLabel;
    private JLabel accountNameLabel;
    private JLabel accountNumberLabel;
    private JPanel txListPanel;

    private JTextField loginAccountField;
    private JPasswordField loginPinField;
    private JLabel loginErrorLabel;

    private JTextField createNameField;
    private JTextField createEmailField;
    private JTextField createPhoneField;
    private JPasswordField createPinField;
    private JLabel createErrorLabel;

    private JTextField depositAmountField;
    private JLabel depositErrorLabel;

    private JTextField withdrawAmountField;
    private JLabel withdrawErrorLabel;

    public BankGUI() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}

        setTitle("Mint Bank");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(680, 760));
        setMinimumSize(new Dimension(460, 760));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND);

        setLayout(new BorderLayout());
        add(createHeader(), BorderLayout.NORTH);

        cardPanel.setBackground(BACKGROUND);
        cardPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        cardPanel.add(createLoginPanel(), "login");
        cardPanel.add(createRegisterPanel(), "register");
        cardPanel.add(createDashboardPanel(), "dashboard");
        cardPanel.add(createDepositPanel(), "deposit");
        cardPanel.add(createWithdrawPanel(), "withdraw");

        add(cardPanel, BorderLayout.CENTER);

        cardLayout.show(cardPanel, "login");
    }

    // ─── Header ──────────────────────────────────────────────
    private JPanel createHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(PRIMARY);
        h.setPreferredSize(new Dimension(0, 60));
        h.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        JLabel brand = new JLabel("Mint Bank");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 22));
        brand.setForeground(Color.WHITE);
        h.add(brand, BorderLayout.WEST);

        return h;
    }

    // ─── Card wrapper (white rounded card) ───────────────────
    private JPanel wrapCard(JPanel inner) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DIVIDER, 1),
                BorderFactory.createEmptyBorder(28, 28, 28, 28)));
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(BACKGROUND);
        wrap.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        wrap.add(card, BorderLayout.CENTER);
        inner.setBackground(SURFACE);
        card.add(inner, BorderLayout.CENTER);
        return wrap;
    }

    // ─── Styled button ───────────────────────────────────────
    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(FONT_BOLD);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(0, 44));
        return b;
    }

    // ─── Styled input ────────────────────────────────────────
    private JTextField input() {
        JTextField t = new JTextField();
        t.setFont(FONT_REGULAR);
        t.setBackground(INPUT_BG);
        t.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INPUT_BORDER, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        t.setOpaque(true);
        return t;
    }

    private JPasswordField pinInput() {
        JPasswordField p = new JPasswordField();
        p.setFont(FONT_REGULAR);
        p.setBackground(INPUT_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INPUT_BORDER, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        p.setOpaque(true);
        return p;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_BOLD);
        l.setForeground(TEXT_PRIMARY);
        return l;
    }

    private JLabel errorLabel() {
        JLabel l = new JLabel(" ");
        l.setFont(FONT_SMALL);
        l.setForeground(ERROR);
        l.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        return l;
    }

    private JPanel fillWidth(JComponent c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(SURFACE);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    // ─── Login Panel ─────────────────────────────────────────
    private JPanel createLoginPanel() {
        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(SURFACE);

        JLabel title = new JLabel("Welcome Back");
        title.setFont(FONT_LARGE);
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(LEFT_ALIGNMENT);
        inner.add(title);

        JLabel subtitle = new JLabel("Sign in to your account");
        subtitle.setFont(FONT_REGULAR);
        subtitle.setForeground(TEXT_SECONDARY);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        subtitle.setBorder(BorderFactory.createEmptyBorder(4, 0, 24, 0));
        inner.add(subtitle);

        inner.add(fieldLabel("Account Number"));
        inner.add(Box.createRigidArea(new Dimension(0, 6)));
        loginAccountField = input();
        inner.add(loginAccountField);

        inner.add(Box.createRigidArea(new Dimension(0, 16)));
        inner.add(fieldLabel("PIN"));
        inner.add(Box.createRigidArea(new Dimension(0, 6)));
        loginPinField = pinInput();
        inner.add(loginPinField);

        inner.add(Box.createRigidArea(new Dimension(0, 8)));
        loginErrorLabel = errorLabel();
        loginErrorLabel.setAlignmentX(LEFT_ALIGNMENT);
        inner.add(loginErrorLabel);

        inner.add(Box.createRigidArea(new Dimension(0, 20)));
        JButton signInBtn = btn("Sign In", ACCENT);
        inner.add(fillWidth(signInBtn));
        signInBtn.addActionListener(e -> handleLogin());

        inner.add(Box.createRigidArea(new Dimension(0, 14)));
        JPanel registerRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        registerRow.setBackground(SURFACE);
        JLabel noAccount = new JLabel("Don't have an account? ");
        noAccount.setFont(FONT_REGULAR);
        noAccount.setForeground(TEXT_SECONDARY);
        registerRow.add(noAccount);
        JLabel regLink = new JLabel("Create one");
        regLink.setFont(FONT_BOLD);
        regLink.setForeground(ACCENT);
        regLink.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        registerRow.add(regLink);
        inner.add(registerRow);

        regLink.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                clearCreateFields();
                cardLayout.show(cardPanel, "register");
            }
        });

        inner.add(Box.createVerticalGlue());

        JPanel outer = wrapCard(inner);

        getRootPane().setDefaultButton(signInBtn);

        return outer;
    }

    // ─── Register Panel ──────────────────────────────────────
    private JPanel createRegisterPanel() {
        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(SURFACE);

        JLabel title = new JLabel("Create Account");
        title.setFont(FONT_LARGE);
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(LEFT_ALIGNMENT);
        inner.add(title);

        JLabel subtitle = new JLabel("Open a new Mint Bank account");
        subtitle.setFont(FONT_REGULAR);
        subtitle.setForeground(TEXT_SECONDARY);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        subtitle.setBorder(BorderFactory.createEmptyBorder(4, 0, 24, 0));
        inner.add(subtitle);

        inner.add(fieldLabel("Full Name"));
        inner.add(Box.createRigidArea(new Dimension(0, 6)));
        createNameField = input();
        inner.add(createNameField);

        inner.add(Box.createRigidArea(new Dimension(0, 14)));
        inner.add(fieldLabel("Email Address"));
        inner.add(Box.createRigidArea(new Dimension(0, 6)));
        createEmailField = input();
        inner.add(createEmailField);

        inner.add(Box.createRigidArea(new Dimension(0, 14)));
        inner.add(fieldLabel("Phone Number"));
        inner.add(Box.createRigidArea(new Dimension(0, 6)));
        createPhoneField = input();
        ((AbstractDocument) createPhoneField.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int off, String text, AttributeSet attr) throws BadLocationException {
                if (text != null && text.matches("\\d*")) super.insertString(fb, off, text, attr);
            }
            @Override
            public void replace(FilterBypass fb, int off, int len, String text, AttributeSet attr) throws BadLocationException {
                if (text != null && text.matches("\\d*")) super.replace(fb, off, len, text, attr);
            }
        });
        inner.add(createPhoneField);

        inner.add(Box.createRigidArea(new Dimension(0, 14)));
        inner.add(fieldLabel("PIN (4 digits)"));
        inner.add(Box.createRigidArea(new Dimension(0, 6)));
        createPinField = pinInput();
        inner.add(createPinField);

        inner.add(Box.createRigidArea(new Dimension(0, 8)));
        createErrorLabel = errorLabel();
        createErrorLabel.setAlignmentX(LEFT_ALIGNMENT);
        inner.add(createErrorLabel);

        inner.add(Box.createRigidArea(new Dimension(0, 20)));
        JButton createBtn = btn("Create Account", PRIMARY);
        inner.add(fillWidth(createBtn));
        createBtn.addActionListener(e -> handleRegister());

        inner.add(Box.createRigidArea(new Dimension(0, 14)));
        JPanel backRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        backRow.setBackground(SURFACE);
        JLabel backLink = new JLabel("Already have an account? Sign in");
        backLink.setFont(FONT_BOLD);
        backLink.setForeground(ACCENT);
        backLink.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        backRow.add(backLink);
        inner.add(backRow);

        backLink.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                clearLoginFields();
                cardLayout.show(cardPanel, "login");
            }
        });

        inner.add(Box.createVerticalGlue());

        return wrapCard(inner);
    }

    // ─── Dashboard Panel ─────────────────────────────────────
    private JPanel createDashboardPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BACKGROUND);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(BACKGROUND);
        top.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JPanel greeting = new JPanel(new GridLayout(2, 1, 0, 2));
        greeting.setBackground(BACKGROUND);
        accountNameLabel = new JLabel("Welcome back,");
        accountNameLabel.setFont(FONT_MEDIUM);
        accountNameLabel.setForeground(TEXT_PRIMARY);
        greeting.add(accountNameLabel);
        accountNumberLabel = new JLabel("Account");
        accountNumberLabel.setFont(FONT_SMALL);
        accountNumberLabel.setForeground(TEXT_MUTED);
        greeting.add(accountNumberLabel);
        top.add(greeting, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Log out");
        logoutBtn.setFont(FONT_SMALL);
        logoutBtn.setForeground(TEXT_SECONDARY);
        logoutBtn.setBackground(new Color(0xE8EAED));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setOpaque(true);
        logoutBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> handleLogout());
        top.add(logoutBtn, BorderLayout.EAST);

        outer.add(top, BorderLayout.NORTH);

        // Balance card
        JPanel balanceCard = new JPanel(new BorderLayout());
        balanceCard.setBackground(PRIMARY);
        balanceCard.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JLabel balTitle = new JLabel("Current Balance");
        balTitle.setFont(FONT_SMALL);
        balTitle.setForeground(new Color(0x90A4AE));
        balanceCard.add(balTitle, BorderLayout.NORTH);

        balanceLabel = new JLabel("PHP 0.00");
        balanceLabel.setFont(FONT_HUGE);
        balanceLabel.setForeground(Color.WHITE);
        balanceLabel.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        balanceCard.add(balanceLabel, BorderLayout.CENTER);

        // Quick Actions
        JPanel actionsPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        actionsPanel.setBackground(BACKGROUND);
        actionsPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JButton depBtn = createActionBtn("Deposit", ACCENT);
        depBtn.addActionListener(e -> {
            depositAmountField.setText("");
            depositErrorLabel.setText(" ");
            cardLayout.show(cardPanel, "deposit");
        });
        JButton wdBtn = createActionBtn("Withdraw", new Color(0xEB5E28));
        wdBtn.addActionListener(e -> {
            withdrawAmountField.setText("");
            withdrawErrorLabel.setText(" ");
            cardLayout.show(cardPanel, "withdraw");
        });
        JButton refBtn = createActionBtn("Refresh", PRIMARY);
        refBtn.addActionListener(e -> refreshDashboard());

        actionsPanel.add(depBtn);
        actionsPanel.add(wdBtn);
        actionsPanel.add(refBtn);

        // Wrapper for balance card + actions
        JPanel midWrap = new JPanel(new BorderLayout());
        midWrap.setBackground(BACKGROUND);
        midWrap.add(balanceCard, BorderLayout.NORTH);
        midWrap.add(actionsPanel, BorderLayout.CENTER);

        // Transactions section
        JPanel txSection = new JPanel(new BorderLayout());
        txSection.setBackground(SURFACE);
        txSection.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DIVIDER, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel txTitle = new JLabel("Transaction History");
        txTitle.setFont(FONT_MEDIUM);
        txTitle.setForeground(TEXT_PRIMARY);
        txSection.add(txTitle, BorderLayout.NORTH);

        txListPanel = new JPanel();
        txListPanel.setLayout(new BoxLayout(txListPanel, BoxLayout.Y_AXIS));
        txListPanel.setBackground(SURFACE);

        JScrollPane scroll = new JScrollPane(txListPanel);
        scroll.setBorder(null);
        scroll.setBackground(SURFACE);
        scroll.getViewport().setBackground(SURFACE);
        scroll.setPreferredSize(new Dimension(0, 200));
        txSection.add(scroll, BorderLayout.CENTER);

        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(BACKGROUND);
        mainContent.add(midWrap, BorderLayout.NORTH);
        mainContent.add(txSection, BorderLayout.CENTER);

        outer.add(mainContent, BorderLayout.CENTER);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(BACKGROUND);
        wrap.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        wrap.add(outer, BorderLayout.NORTH);

        JScrollPane outerScroll = new JScrollPane(wrap);
        outerScroll.setBorder(null);
        outerScroll.setBackground(BACKGROUND);
        outerScroll.getViewport().setBackground(BACKGROUND);
        outerScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JPanel full = new JPanel(new BorderLayout());
        full.setBackground(BACKGROUND);
        full.add(outerScroll, BorderLayout.CENTER);
        return full;
    }

    private JButton createActionBtn(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(FONT_BOLD);
        b.setForeground(Color.WHITE);
        b.setBackground(color);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(0, 48));
        return b;
    }

    // ─── Deposit Panel ───────────────────────────────────────
    private JPanel createDepositPanel() {
        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(SURFACE);

        JLabel title = new JLabel("Deposit Funds");
        title.setFont(FONT_LARGE);
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(LEFT_ALIGNMENT);
        inner.add(title);

        JLabel subtitle = new JLabel("Add money to your account");
        subtitle.setFont(FONT_REGULAR);
        subtitle.setForeground(TEXT_SECONDARY);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        subtitle.setBorder(BorderFactory.createEmptyBorder(4, 0, 24, 0));
        inner.add(subtitle);

        inner.add(fieldLabel("Amount (PHP)"));
        inner.add(Box.createRigidArea(new Dimension(0, 6)));
        depositAmountField = input();
        inner.add(depositAmountField);

        inner.add(Box.createRigidArea(new Dimension(0, 8)));
        depositErrorLabel = errorLabel();
        depositErrorLabel.setAlignmentX(LEFT_ALIGNMENT);
        inner.add(depositErrorLabel);

        inner.add(Box.createRigidArea(new Dimension(0, 20)));
        JButton confirmBtn = btn("Deposit", ACCENT);
        inner.add(fillWidth(confirmBtn));
        confirmBtn.addActionListener(e -> handleDeposit());

        inner.add(Box.createRigidArea(new Dimension(0, 12)));
        JButton backBtn = btn("Back to Dashboard", PRIMARY_LIGHT);
        inner.add(fillWidth(backBtn));
        backBtn.addActionListener(e -> refreshDashboard());

        inner.add(Box.createVerticalGlue());

        return wrapCard(inner);
    }

    // ─── Withdraw Panel ──────────────────────────────────────
    private JPanel createWithdrawPanel() {
        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(SURFACE);

        JLabel title = new JLabel("Withdraw Funds");
        title.setFont(FONT_LARGE);
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(LEFT_ALIGNMENT);
        inner.add(title);

        JLabel subtitle = new JLabel("Withdraw money from your account");
        subtitle.setFont(FONT_REGULAR);
        subtitle.setForeground(TEXT_SECONDARY);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        subtitle.setBorder(BorderFactory.createEmptyBorder(4, 0, 24, 0));
        inner.add(subtitle);

        inner.add(fieldLabel("Amount (PHP)"));
        inner.add(Box.createRigidArea(new Dimension(0, 6)));
        withdrawAmountField = input();
        inner.add(withdrawAmountField);

        inner.add(Box.createRigidArea(new Dimension(0, 8)));
        withdrawErrorLabel = errorLabel();
        withdrawErrorLabel.setAlignmentX(LEFT_ALIGNMENT);
        inner.add(withdrawErrorLabel);

        inner.add(Box.createRigidArea(new Dimension(0, 20)));
        JButton confirmBtn = btn("Withdraw", new Color(0xEB5E28));
        inner.add(fillWidth(confirmBtn));
        confirmBtn.addActionListener(e -> handleWithdraw());

        inner.add(Box.createRigidArea(new Dimension(0, 12)));
        JButton backBtn = btn("Back to Dashboard", PRIMARY_LIGHT);
        inner.add(fillWidth(backBtn));
        backBtn.addActionListener(e -> refreshDashboard());

        inner.add(Box.createVerticalGlue());

        return wrapCard(inner);
    }

    // ─── Handlers ────────────────────────────────────────────
    private void handleLogin() {
        loginErrorLabel.setText(" ");
        String accNum = loginAccountField.getText().trim();
        String pin = new String(loginPinField.getPassword()).trim();
        try {
            validationService.validatePin(pin);
            Account acc = findAccount(accNum);
            if (acc == null) throw new InvalidTransactionException("Account not found.");
            if (!acc.getPin().equals(pin)) throw new InvalidTransactionException("PIN is incorrect.");
            currentAccount = acc;
            clearLoginFields();
            refreshDashboard();
            cardLayout.show(cardPanel, "dashboard");
        } catch (InvalidTransactionException ex) {
            loginErrorLabel.setText(ex.getMessage());
        }
    }

    private void handleRegister() {
        createErrorLabel.setText(" ");
        try {
            String name = createNameField.getText().trim();
            String email = createEmailField.getText().trim();
            String phone = createPhoneField.getText().trim();
            String pin = new String(createPinField.getPassword()).trim();
            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || pin.isEmpty()) {
                throw new InvalidTransactionException("Please fill in all fields.");
            }
            validationService.validatePin(pin);
            validationService.validateEmail(email);
            validationService.validatePhone(phone);
            String accNum = "ACC-" + accountCounter.incrementAndGet();
            User user = new User(name, email, phone);
            Account account = new Account(accNum, user, pin);
            // record initial balance transaction
            Transaction initTx = new Transaction(generateTxId(), "DEPOSIT", account.getBalance(), account.getBalance());
            account.addTransaction(initTx);
            accounts.put(accNum, account);
            clearCreateFields();
            JPanel inner = new JPanel(new BorderLayout());
            inner.setBackground(SURFACE);
            inner.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

            JLabel successIcon = new JLabel("Account Created");
            successIcon.setFont(FONT_LARGE);
            successIcon.setForeground(SUCCESS);

            JLabel details = new JLabel("<html>"
                    + "Account Number: <b>" + accNum + "</b><br>"
                    + "Initial Balance: <b>PHP 5,000.00</b></html>");
            details.setFont(FONT_REGULAR);
            details.setForeground(TEXT_PRIMARY);
            details.setBorder(BorderFactory.createEmptyBorder(12, 0, 20, 0));

            JButton contBtn = btn("Sign In", ACCENT);
            contBtn.addActionListener(e -> {
                cardLayout.show(cardPanel, "login");
                loginAccountField.setText(accNum);
            });

            JPanel btnWrap = new JPanel(new BorderLayout());
            btnWrap.setBackground(SURFACE);
            btnWrap.add(contBtn, BorderLayout.CENTER);

            inner.add(successIcon, BorderLayout.NORTH);
            inner.add(details, BorderLayout.CENTER);
            inner.add(btnWrap, BorderLayout.SOUTH);

            JPanel wrap = wrapCard(inner);
            cardPanel.add(wrap, "register_success");
            cardLayout.show(cardPanel, "register_success");
        } catch (InvalidTransactionException ex) {
            createErrorLabel.setText(ex.getMessage());
        }
    }

    private void handleDeposit() {
        depositErrorLabel.setText(" ");
        try {
            double amount = validationService.parseCurrency(depositAmountField.getText());
            validationService.validateDeposit(amount);
            currentAccount.deposit(amount);
            // create and record transaction
            Transaction tx = new Transaction(generateTxId(), "DEPOSIT", amount, currentAccount.getBalance());
            currentAccount.addTransaction(tx);
            depositAmountField.setText("");
            refreshDashboard();
            JOptionPane.showMessageDialog(this, "Deposit successful\nTransaction ID: " + tx.getId() + "\nAmount: PHP " + String.format("%,.2f", tx.getAmount()) + "\nNew Balance: PHP " + String.format("%,.2f", currentAccount.getBalance()), "Deposit", JOptionPane.INFORMATION_MESSAGE);
        } catch (InvalidTransactionException ex) {
            depositErrorLabel.setText(ex.getMessage());
        }
    }

    private void handleWithdraw() {
        withdrawErrorLabel.setText(" ");
        try {
            double amount = validationService.parseCurrency(withdrawAmountField.getText());
            validationService.validateWithdrawal(amount, currentAccount.getBalance());
            currentAccount.withdraw(amount);
            Transaction tx = new Transaction(generateTxId(), "WITHDRAWAL", amount, currentAccount.getBalance());
            currentAccount.addTransaction(tx);
            withdrawAmountField.setText("");
            refreshDashboard();
            JOptionPane.showMessageDialog(this, "Withdrawal successful\nTransaction ID: " + tx.getId() + "\nAmount: PHP " + String.format("%,.2f", tx.getAmount()) + "\nRemaining Balance: PHP " + String.format("%,.2f", currentAccount.getBalance()), "Withdrawal", JOptionPane.INFORMATION_MESSAGE);
        } catch (InvalidTransactionException ex) {
            withdrawErrorLabel.setText(ex.getMessage());
        }
    }

    private void handleLogout() {
        currentAccount = null;
        clearLoginFields();
        cardLayout.show(cardPanel, "login");
    }

    // ─── Dashboard Refresh ───────────────────────────────────
    private void refreshDashboard() {
        if (currentAccount == null) return;
        accountNameLabel.setText("Welcome back, " + currentAccount.getOwner().getFullName());
        accountNumberLabel.setText(currentAccount.getOwner().getEmail());
        balanceLabel.setText("PHP " + String.format("%,.2f", currentAccount.getBalance()));
        rebuildTransactionList();
        cardLayout.show(cardPanel, "dashboard");
    }

    private void rebuildTransactionList() {
        txListPanel.removeAll();
        java.util.List<Transaction> txs = currentAccount.getTransactions();
        if (txs.isEmpty()) {
            JLabel empty = new JLabel("No transactions yet");
            empty.setFont(FONT_REGULAR);
            empty.setForeground(TEXT_MUTED);
            empty.setAlignmentX(LEFT_ALIGNMENT);
            empty.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
            txListPanel.add(empty);
        } else {
            for (int i = txs.size() - 1; i >= 0; i--) {
                Transaction tx = txs.get(i);
                txListPanel.add(createTxRow(tx));
                if (i > 0) {
                    JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
                    sep.setForeground(DIVIDER);
                    txListPanel.add(sep);
                }
            }
        }
        txListPanel.revalidate();
        txListPanel.repaint();
    }

    private JPanel createTxRow(Transaction tx) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(SURFACE);
        row.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));

        boolean isDeposit = tx.getType().equals("DEPOSIT");

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 1));
        left.setBackground(SURFACE);
        JLabel txIdLabel = new JLabel(tx.getId());
        txIdLabel.setFont(FONT_TINY);
        txIdLabel.setForeground(TEXT_MUTED);
        left.add(txIdLabel);
        JLabel actionLabel = new JLabel(isDeposit ? "Deposit" : "Withdrawal");
        actionLabel.setFont(FONT_BOLD);
        actionLabel.setForeground(TEXT_PRIMARY);
        left.add(actionLabel);
        row.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new GridLayout(2, 1, 0, 2));
        right.setBackground(SURFACE);

        String sign = isDeposit ? "+" : "-";
        Color amtColor = isDeposit ? SUCCESS : ERROR;
        JLabel amountLabel = new JLabel(sign + " PHP " + String.format("%,.2f", tx.getAmount()));
        amountLabel.setFont(FONT_BOLD);
        amountLabel.setForeground(amtColor);
        amountLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        JLabel dateLabel = new JLabel(tx.getTimestamp());
        dateLabel.setFont(FONT_TINY);
        dateLabel.setForeground(TEXT_MUTED);
        dateLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        right.add(amountLabel);
        right.add(dateLabel);
        row.add(right, BorderLayout.EAST);

        return row;
    }

    private void showTemporaryMessage(String msg, Color bg) {
        JPanel toast = new JPanel(new BorderLayout());
        toast.setBackground(bg);
        toast.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        JLabel toastLabel = new JLabel(msg);
        toastLabel.setFont(FONT_BOLD);
        toastLabel.setForeground(Color.WHITE);
        toastLabel.setHorizontalAlignment(SwingConstants.CENTER);
        toast.add(toastLabel, BorderLayout.CENTER);

        JPanel toastWrap = new JPanel(new BorderLayout());
        toastWrap.setBackground(BACKGROUND);
        toastWrap.add(toast, BorderLayout.NORTH);

        cardPanel.add(toastWrap, "toast");
        cardLayout.show(cardPanel, "toast");

        new Thread(() -> {
            try { Thread.sleep(1400); } catch (InterruptedException ignored) {}
            SwingUtilities.invokeLater(() -> {
                cardPanel.remove(toastWrap);
                refreshDashboard();
            });
        }).start();
    }

    // ─── Utilities ───────────────────────────────────────────
    private Account findAccount(String accountNumber) {
        return accounts.get(accountNumber);
    }

    private String generateTxId() {
        return "TX-" + System.currentTimeMillis() + "-" + (int)(Math.random() * 9000 + 1000);
    }

    private void clearLoginFields() {
        if (loginAccountField != null) loginAccountField.setText("");
        if (loginPinField != null) loginPinField.setText("");
        if (loginErrorLabel != null) loginErrorLabel.setText(" ");
    }

    private void clearCreateFields() {
        if (createNameField != null) createNameField.setText("");
        if (createEmailField != null) createEmailField.setText("");
        if (createPhoneField != null) createPhoneField.setText("");
        if (createPinField != null) createPinField.setText("");
        if (createErrorLabel != null) createErrorLabel.setText(" ");
    }

    // ─── Main ────────────────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BankGUI gui = new BankGUI();
            gui.setVisible(true);
        });
    }

}
