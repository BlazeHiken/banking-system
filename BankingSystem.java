//username: admin, password: admin123

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

// Main class to run the application
public class BankingSystem {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new LoginForm();
        });
    }
}

// Data classes to store information
class Account {
    private String accountNumber;
    private String customerName;
    private String email;
    private String phone;
    private String accountType;
    private double balance;
    private Date createdDate;
    private List<Transaction> transactions;

    public Account(String accountNumber, String customerName, String email, String phone, String accountType, double initialDeposit) {
        this.accountNumber = accountNumber;
        this.customerName = customerName;
        this.email = email;
        this.phone = phone;
        this.accountType = accountType;
        this.balance = initialDeposit;
        this.createdDate = new Date();
        this.transactions = new ArrayList<>();
        
        // Add initial deposit as first transaction
        if (initialDeposit > 0) {
            transactions.add(new Transaction("DEPOSIT", initialDeposit, "Initial Deposit"));
        }
    }

    // Getters and setters
    public String getAccountNumber() { return accountNumber; }
    public String getCustomerName() { return customerName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAccountType() { return accountType; }
    public double getBalance() { return balance; }
    public Date getCreatedDate() { return createdDate; }
    public List<Transaction> getTransactions() { return transactions; }
    
    public void setBalance(double balance) { this.balance = balance; }
    public void addTransaction(Transaction transaction) { transactions.add(transaction); }
}

class Transaction {
    private String type;
    private double amount;
    private String description;
    private Date timestamp;
    private String transactionId;

    public Transaction(String type, double amount, String description) {
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.timestamp = new Date();
        this.transactionId = "TXN" + System.currentTimeMillis();
    }

    // Getters
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public String getDescription() { return description; }
    public Date getTimestamp() { return timestamp; }
    public String getTransactionId() { return transactionId; }
}

class LoanApplication {
    private String applicationId;
    private String accountNumber;
    private String customerName;
    private String loanType;
    private double loanAmount;
    private int tenure;
    private String status;
    private Date applicationDate;

    public LoanApplication(String accountNumber, String customerName, String loanType, double loanAmount, int tenure) {
        this.applicationId = "LOAN" + System.currentTimeMillis();
        this.accountNumber = accountNumber;
        this.customerName = customerName;
        this.loanType = loanType;
        this.loanAmount = loanAmount;
        this.tenure = tenure;
        this.status = "PENDING";
        this.applicationDate = new Date();
    }

    // Getters
    public String getApplicationId() { return applicationId; }
    public String getAccountNumber() { return accountNumber; }
    public String getCustomerName() { return customerName; }
    public String getLoanType() { return loanType; }
    public double getLoanAmount() { return loanAmount; }
    public int getTenure() { return tenure; }
    public String getStatus() { return status; }
    public Date getApplicationDate() { return applicationDate; }
    
    public void setStatus(String status) { this.status = status; }
}

// Database simulation class
class BankDatabase {
    private static BankDatabase instance;
    private Map<String, Account> accounts;
    private List<LoanApplication> loanApplications;
    private Map<String, String> adminCredentials;

    private BankDatabase() {
        accounts = new HashMap<>();
        loanApplications = new ArrayList<>();
        adminCredentials = new HashMap<>();
        
        // Add default admin credentials
        adminCredentials.put("admin", "admin123");
        adminCredentials.put("manager", "manager123");
        
        // Add some sample accounts for testing
        createSampleData();
    }

    public static BankDatabase getInstance() {
        if (instance == null) {
            instance = new BankDatabase();
        }
        return instance;
    }

    private void createSampleData() {
        // Create sample accounts
        Account acc1 = new Account("ACC001", "John Doe", "john@email.com", "1234567890", "Savings", 5000.0);
        Account acc2 = new Account("ACC002", "Jane Smith", "jane@email.com", "0987654321", "Current", 10000.0);
        accounts.put("ACC001", acc1);
        accounts.put("ACC002", acc2);
        
        // Add some sample transactions
        acc1.addTransaction(new Transaction("DEPOSIT", 1000.0, "Cash Deposit"));
        acc1.addTransaction(new Transaction("WITHDRAWAL", 500.0, "ATM Withdrawal"));
        acc2.addTransaction(new Transaction("TRANSFER", 2000.0, "Online Transfer"));
    }

    public boolean validateAdmin(String username, String password) {
        return adminCredentials.containsKey(username) && adminCredentials.get(username).equals(password);
    }

    public String createAccount(String customerName, String email, String phone, String accountType, double initialDeposit) {
        String accountNumber = "ACC" + (accounts.size() + 1000);
        Account account = new Account(accountNumber, customerName, email, phone, accountType, initialDeposit);
        accounts.put(accountNumber, account);
        return accountNumber;
    }

    public Account getAccount(String accountNumber) {
        return accounts.get(accountNumber);
    }

    public boolean accountExists(String accountNumber) {
        return accounts.containsKey(accountNumber);
    }

    public boolean processTransaction(String accountNumber, String type, double amount, String description) {
        Account account = accounts.get(accountNumber);
        if (account == null) return false;

        if (type.equals("WITHDRAWAL") && account.getBalance() < amount) {
            return false; // Insufficient funds
        }

        if (type.equals("WITHDRAWAL")) {
            account.setBalance(account.getBalance() - amount);
        } else if (type.equals("DEPOSIT")) {
            account.setBalance(account.getBalance() + amount);
        }

        account.addTransaction(new Transaction(type, amount, description));
        return true;
    }

    public void addLoanApplication(LoanApplication loan) {
        loanApplications.add(loan);
    }

    public List<Account> getAllAccounts() {
        return new ArrayList<>(accounts.values());
    }

    public List<LoanApplication> getAllLoanApplications() {
        return new ArrayList<>(loanApplications);
    }
}

// FORM 1: Login Form
class LoginForm extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginForm() {
        setTitle("Banking System - Admin Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(25, 118, 210));
        JLabel headerLabel = new JLabel("BANKING MANAGEMENT SYSTEM", JLabel.CENTER);
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerPanel.add(headerLabel);

        // Main panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Username
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(new JLabel("Username:"), gbc);
        
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(0, 10, 10, 0);
        usernameField = new JTextField(15);
        mainPanel.add(usernameField, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.insets = new Insets(0, 0, 10, 0);
        mainPanel.add(new JLabel("Password:"), gbc);
        
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(0, 10, 10, 0);
        passwordField = new JPasswordField(15);
        mainPanel.add(passwordField, gbc);

        // Login button
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER; gbc.insets = new Insets(20, 0, 0, 0);
        JButton loginButton = new JButton("LOGIN");
        loginButton.setPreferredSize(new Dimension(100, 30));
        loginButton.setBackground(new Color(25, 118, 210));
        loginButton.setForeground(Color.BLACK);
        loginButton.addActionListener(e -> login());
        mainPanel.add(loginButton, gbc);

        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (BankDatabase.getInstance().validateAdmin(username, password)) {
            new LoginSuccessPage(username);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials! Try admin/admin123", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}

// OUTPUT PAGE 1: Login Success Dashboard
class LoginSuccessPage extends JFrame {
    private String adminName;

    public LoginSuccessPage(String adminName) {
        this.adminName = adminName;
        setTitle("Banking System - Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(25, 118, 210));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel welcomeLabel = new JLabel("Welcome, " + adminName.toUpperCase(), JLabel.LEFT);
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel dateLabel = new JLabel(new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date()), JLabel.RIGHT);
        dateLabel.setForeground(Color.WHITE);

        headerPanel.add(welcomeLabel, BorderLayout.WEST);
        headerPanel.add(dateLabel, BorderLayout.EAST);

        // Main content
        JPanel mainPanel = new JPanel(new GridLayout(3, 2, 20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Create buttons for different operations
        JButton createAccountBtn = createDashboardButton("Create New Account", "Add new customer account");
        JButton transactionBtn = createDashboardButton("Process Transaction", "Handle deposits/withdrawals");
        JButton loanBtn = createDashboardButton("Loan Application", "Process loan requests");
        JButton reportsBtn = createDashboardButton("View Reports", "Account and transaction reports");
        JButton accountSearchBtn = createDashboardButton("Search Account", "Find customer details");
        JButton logoutBtn = createDashboardButton("Logout", "Exit the system");

        // Add action listeners
        createAccountBtn.addActionListener(e -> { new AccountCreationForm(); dispose(); });
        transactionBtn.addActionListener(e -> { new TransactionForm(); dispose(); });
        loanBtn.addActionListener(e -> { new LoanApplicationForm(); dispose(); });
        reportsBtn.addActionListener(e -> { new ReportsPage(); dispose(); });
        accountSearchBtn.addActionListener(e -> { new AccountSearchForm(); dispose(); });
        logoutBtn.addActionListener(e -> { new LoginForm(); dispose(); });

        mainPanel.add(createAccountBtn);
        mainPanel.add(transactionBtn);
        mainPanel.add(loanBtn);
        mainPanel.add(reportsBtn);
        mainPanel.add(accountSearchBtn);
        mainPanel.add(logoutBtn);

        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
    }

    private JButton createDashboardButton(String title, String description) {
        JButton button = new JButton("<html><center><b>" + title + "</b><br><small>" + description + "</small></center></html>");
        button.setPreferredSize(new Dimension(200, 80));
        button.setFont(new Font("Arial", Font.PLAIN, 12));
        return button;
    }
}

// FORM 2: Account Creation Form
class AccountCreationForm extends JFrame {
    private JTextField nameField, emailField, phoneField;
    private JComboBox<String> accountTypeCombo;
    private JTextField initialDepositField;

    public AccountCreationForm() {
        setTitle("Create New Account");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);

        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(76, 175, 80));
        JLabel headerLabel = new JLabel("CREATE NEW ACCOUNT", JLabel.CENTER);
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerPanel.add(headerLabel);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Customer Name
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST; gbc.insets = new Insets(5, 0, 5, 10);
        formPanel.add(new JLabel("Customer Name:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        nameField = new JTextField(20);
        formPanel.add(nameField, gbc);

        // Email
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        emailField = new JTextField(20);
        formPanel.add(emailField, gbc);

        // Phone
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        phoneField = new JTextField(20);
        formPanel.add(phoneField, gbc);

        // Account Type
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Account Type:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        accountTypeCombo = new JComboBox<>(new String[]{"Savings", "Current", "Fixed Deposit"});
        formPanel.add(accountTypeCombo, gbc);

        // Initial Deposit
        gbc.gridx = 0; gbc.gridy = 4; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Initial Deposit:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        initialDepositField = new JTextField(20);
        formPanel.add(initialDepositField, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton createButton = new JButton("CREATE ACCOUNT");
        JButton backButton = new JButton("BACK TO DASHBOARD");
        
        createButton.setBackground(new Color(76, 175, 80));
        createButton.setForeground(Color.BLACK);
        createButton.addActionListener(e -> createAccount());
        
        backButton.addActionListener(e -> { new LoginSuccessPage("admin"); dispose(); });

        buttonPanel.add(createButton);
        buttonPanel.add(backButton);

        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void createAccount() {
        try {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String accountType = (String) accountTypeCombo.getSelectedItem();
            double initialDeposit = Double.parseDouble(initialDepositField.getText().trim());

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (initialDeposit < 0) {
                JOptionPane.showMessageDialog(this, "Initial deposit cannot be negative!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String accountNumber = BankDatabase.getInstance().createAccount(name, email, phone, accountType, initialDeposit);
            new AccountCreatedPage(accountNumber, name, accountType, initialDeposit);
            dispose();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid amount!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

// OUTPUT PAGE 2: Account Created Confirmation
class AccountCreatedPage extends JFrame {
    public AccountCreatedPage(String accountNumber, String customerName, String accountType, double initialDeposit) {
        setTitle("Account Created Successfully");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);

        initComponents(accountNumber, customerName, accountType, initialDeposit);
        setVisible(true);
    }

    private void initComponents(String accountNumber, String customerName, String accountType, double initialDeposit) {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(76, 175, 80));
        JLabel headerLabel = new JLabel("ACCOUNT CREATED SUCCESSFULLY!", JLabel.CENTER);
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerPanel.add(headerLabel);

        // Details panel
        JPanel detailsPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Success icon and message
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.insets = new Insets(0, 0, 20, 0);
        JLabel successLabel = new JLabel("✓ Account has been created successfully!", JLabel.CENTER);
        successLabel.setFont(new Font("Arial", Font.BOLD, 14));
        successLabel.setForeground(new Color(76, 175, 80));
        detailsPanel.add(successLabel, gbc);

        // Account details
        gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.WEST; gbc.insets = new Insets(5, 0, 5, 20);
        
        gbc.gridx = 0; gbc.gridy = 1;
        detailsPanel.add(new JLabel("Account Number:"), gbc);
        gbc.gridx = 1;
        JLabel accNumLabel = new JLabel(accountNumber);
        accNumLabel.setFont(new Font("Arial", Font.BOLD, 12));
        detailsPanel.add(accNumLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        detailsPanel.add(new JLabel("Customer Name:"), gbc);
        gbc.gridx = 1;
        detailsPanel.add(new JLabel(customerName), gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        detailsPanel.add(new JLabel("Account Type:"), gbc);
        gbc.gridx = 1;
        detailsPanel.add(new JLabel(accountType), gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        detailsPanel.add(new JLabel("Initial Deposit:"), gbc);
        gbc.gridx = 1;
        detailsPanel.add(new JLabel("$" + String.format("%.2f", initialDeposit)), gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        detailsPanel.add(new JLabel("Date Created:"), gbc);
        gbc.gridx = 1;
        detailsPanel.add(new JLabel(new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date())), gbc);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton backButton = new JButton("BACK TO DASHBOARD");
        JButton createAnotherButton = new JButton("CREATE ANOTHER ACCOUNT");
        
        backButton.addActionListener(e -> { new LoginSuccessPage("admin"); dispose(); });
        createAnotherButton.addActionListener(e -> { new AccountCreationForm(); dispose(); });

        buttonPanel.add(backButton);
        buttonPanel.add(createAnotherButton);

        add(headerPanel, BorderLayout.NORTH);
        add(detailsPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
}

// FORM 3: Transaction Form
class TransactionForm extends JFrame {
    private JTextField accountNumberField, amountField, descriptionField;
    private JComboBox<String> transactionTypeCombo;

    public TransactionForm() {
        setTitle("Process Transaction");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 350);
        setLocationRelativeTo(null);

        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(255, 152, 0));
        JLabel headerLabel = new JLabel("PROCESS TRANSACTION", JLabel.CENTER);
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerPanel.add(headerLabel);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Account Number
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST; gbc.insets = new Insets(5, 0, 5, 10);
        formPanel.add(new JLabel("Account Number:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        accountNumberField = new JTextField(20);
        formPanel.add(accountNumberField, gbc);

        // Transaction Type
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Transaction Type:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        transactionTypeCombo = new JComboBox<>(new String[]{"DEPOSIT", "WITHDRAWAL"});
        formPanel.add(transactionTypeCombo, gbc);

        // Amount
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Amount:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        amountField = new JTextField(20);
        formPanel.add(amountField, gbc);

        // Description
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        descriptionField = new JTextField(20);
        formPanel.add(descriptionField, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton processButton = new JButton("PROCESS TRANSACTION");
        JButton backButton = new JButton("BACK TO DASHBOARD");
        
        processButton.setBackground(new Color(255, 152, 0));
        processButton.setForeground(Color.BLACK);
        processButton.addActionListener(e -> processTransaction());
        
        backButton.addActionListener(e -> { new LoginSuccessPage("admin"); dispose(); });

        buttonPanel.add(processButton);
        buttonPanel.add(backButton);

        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void processTransaction() {
        try {
            String accountNumber = accountNumberField.getText().trim();
            String transactionType = (String) transactionTypeCombo.getSelectedItem();
            double amount = Double.parseDouble(amountField.getText().trim());
            String description = descriptionField.getText().trim();

            if (accountNumber.isEmpty() || description.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Amount must be positive!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!BankDatabase.getInstance().accountExists(accountNumber)) {
                JOptionPane.showMessageDialog(this, "Account not found!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean success = BankDatabase.getInstance().processTransaction(accountNumber, transactionType, amount, description);
            
            if (success) {
                Account account = BankDatabase.getInstance().getAccount(accountNumber);
                new TransactionSuccessPage(accountNumber, transactionType, amount, description, account.getBalance());
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Transaction failed! Insufficient funds.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid amount!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

// OUTPUT PAGE 3: Transaction Success
class TransactionSuccessPage extends JFrame {
    public TransactionSuccessPage(String accountNumber, String transactionType, double amount, String description, double newBalance) {
        setTitle("Transaction Successful");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);

        initComponents(accountNumber, transactionType, amount, description, newBalance);
        setVisible(true);
    }

    private void initComponents(String accountNumber, String transactionType, double amount, String description, double newBalance) {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(76, 175, 80));
        JLabel headerLabel = new JLabel("TRANSACTION SUCCESSFUL!", JLabel.CENTER);
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerPanel.add(headerLabel);

        // Receipt panel
        JPanel receiptPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        receiptPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Success message
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.insets = new Insets(0, 0, 20, 0);
        JLabel successLabel = new JLabel("✓ Transaction completed successfully!", JLabel.CENTER);
        successLabel.setFont(new Font("Arial", Font.BOLD, 14));
        successLabel.setForeground(new Color(76, 175, 80));
        receiptPanel.add(successLabel, gbc);

        // Transaction details
        gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.WEST; gbc.insets = new Insets(5, 0, 5, 20);
        
        gbc.gridx = 0; gbc.gridy = 1;
        receiptPanel.add(new JLabel("Transaction ID:"), gbc);
        gbc.gridx = 1;
        receiptPanel.add(new JLabel("TXN" + System.currentTimeMillis()), gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        receiptPanel.add(new JLabel("Account Number:"), gbc);
        gbc.gridx = 1;
        receiptPanel.add(new JLabel(accountNumber), gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        receiptPanel.add(new JLabel("Transaction Type:"), gbc);
        gbc.gridx = 1;
        JLabel typeLabel = new JLabel(transactionType);
        typeLabel.setFont(new Font("Arial", Font.BOLD, 12));
        receiptPanel.add(typeLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        receiptPanel.add(new JLabel("Amount:"), gbc);
        gbc.gridx = 1;
        JLabel amountLabel = new JLabel("$" + String.format("%.2f", amount));
        amountLabel.setFont(new Font("Arial", Font.BOLD, 12));
        receiptPanel.add(amountLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        receiptPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        receiptPanel.add(new JLabel(description), gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        receiptPanel.add(new JLabel("New Balance:"), gbc);
        gbc.gridx = 1;
        JLabel balanceLabel = new JLabel("$" + String.format("%.2f", newBalance));
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 12));
        balanceLabel.setForeground(new Color(25, 118, 210));
        receiptPanel.add(balanceLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 7;
        receiptPanel.add(new JLabel("Date & Time:"), gbc);
        gbc.gridx = 1;
        receiptPanel.add(new JLabel(new SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(new Date())), gbc);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton backButton = new JButton("BACK TO DASHBOARD");
        JButton newTransactionButton = new JButton("NEW TRANSACTION");
        
        backButton.addActionListener(e -> { new LoginSuccessPage("admin"); dispose(); });
        newTransactionButton.addActionListener(e -> { new TransactionForm(); dispose(); });

        buttonPanel.add(backButton);
        buttonPanel.add(newTransactionButton);

        add(headerPanel, BorderLayout.NORTH);
        add(receiptPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
}

// FORM 4: Loan Application Form
class LoanApplicationForm extends JFrame {
    private JTextField accountNumberField, loanAmountField;
    private JComboBox<String> loanTypeCombo, tenureCombo;

    public LoanApplicationForm() {
        setTitle("Loan Application");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 350);
        setLocationRelativeTo(null);

        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(156, 39, 176));
        JLabel headerLabel = new JLabel("LOAN APPLICATION", JLabel.CENTER);
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerPanel.add(headerLabel);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Account Number
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST; gbc.insets = new Insets(5, 0, 5, 10);
        formPanel.add(new JLabel("Account Number:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        accountNumberField = new JTextField(20);
        formPanel.add(accountNumberField, gbc);

        // Loan Type
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Loan Type:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        loanTypeCombo = new JComboBox<>(new String[]{"Personal Loan", "Home Loan", "Car Loan", "Business Loan", "Education Loan"});
        formPanel.add(loanTypeCombo, gbc);

        // Loan Amount
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Loan Amount:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        loanAmountField = new JTextField(20);
        formPanel.add(loanAmountField, gbc);

        // Tenure
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Tenure (Years):"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        tenureCombo = new JComboBox<>(new String[]{"1", "2", "3", "5", "7", "10", "15", "20", "25", "30"});
        formPanel.add(tenureCombo, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton applyButton = new JButton("SUBMIT APPLICATION");
        JButton backButton = new JButton("BACK TO DASHBOARD");
        
        applyButton.setBackground(new Color(156, 39, 176));
        applyButton.setForeground(Color.BLACK);
        applyButton.addActionListener(e -> submitLoanApplication());
        
        backButton.addActionListener(e -> { new LoginSuccessPage("admin"); dispose(); });

        buttonPanel.add(applyButton);
        buttonPanel.add(backButton);

        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void submitLoanApplication() {
        try {
            String accountNumber = accountNumberField.getText().trim();
            String loanType = (String) loanTypeCombo.getSelectedItem();
            double loanAmount = Double.parseDouble(loanAmountField.getText().trim());
            int tenure = Integer.parseInt((String) tenureCombo.getSelectedItem());

            if (accountNumber.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter account number!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (loanAmount <= 0) {
                JOptionPane.showMessageDialog(this, "Loan amount must be positive!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Account account = BankDatabase.getInstance().getAccount(accountNumber);
            if (account == null) {
                JOptionPane.showMessageDialog(this, "Account not found!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            LoanApplication loan = new LoanApplication(accountNumber, account.getCustomerName(), loanType, loanAmount, tenure);
            BankDatabase.getInstance().addLoanApplication(loan);
            
            new LoanApplicationSuccessPage(loan);
            dispose();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

// OUTPUT PAGE 4: Loan Application Success
class LoanApplicationSuccessPage extends JFrame {
    public LoanApplicationSuccessPage(LoanApplication loan) {
        setTitle("Loan Application Submitted");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 450);
        setLocationRelativeTo(null);

        initComponents(loan);
        setVisible(true);
    }

    private void initComponents(LoanApplication loan) {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(76, 175, 80));
        JLabel headerLabel = new JLabel("LOAN APPLICATION SUBMITTED!", JLabel.CENTER);
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerPanel.add(headerLabel);

        // Details panel
        JPanel detailsPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Success message
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.insets = new Insets(0, 0, 20, 0);
        JLabel successLabel = new JLabel("✓ Your loan application has been submitted successfully!", JLabel.CENTER);
        successLabel.setFont(new Font("Arial", Font.BOLD, 14));
        successLabel.setForeground(new Color(76, 175, 80));
        detailsPanel.add(successLabel, gbc);

        // Application details
        gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.WEST; gbc.insets = new Insets(5, 0, 5, 20);
        
        gbc.gridx = 0; gbc.gridy = 1;
        detailsPanel.add(new JLabel("Application ID:"), gbc);
        gbc.gridx = 1;
        JLabel appIdLabel = new JLabel(loan.getApplicationId());
        appIdLabel.setFont(new Font("Arial", Font.BOLD, 12));
        detailsPanel.add(appIdLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        detailsPanel.add(new JLabel("Account Number:"), gbc);
        gbc.gridx = 1;
        detailsPanel.add(new JLabel(loan.getAccountNumber()), gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        detailsPanel.add(new JLabel("Customer Name:"), gbc);
        gbc.gridx = 1;
        detailsPanel.add(new JLabel(loan.getCustomerName()), gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        detailsPanel.add(new JLabel("Loan Type:"), gbc);
        gbc.gridx = 1;
        detailsPanel.add(new JLabel(loan.getLoanType()), gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        detailsPanel.add(new JLabel("Loan Amount:"), gbc);
        gbc.gridx = 1;
        JLabel amountLabel = new JLabel("$" + String.format("%.2f", loan.getLoanAmount()));
        amountLabel.setFont(new Font("Arial", Font.BOLD, 12));
        detailsPanel.add(amountLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        detailsPanel.add(new JLabel("Tenure:"), gbc);
        gbc.gridx = 1;
        detailsPanel.add(new JLabel(loan.getTenure() + " years"), gbc);

        gbc.gridx = 0; gbc.gridy = 7;
        detailsPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        JLabel statusLabel = new JLabel(loan.getStatus());
        statusLabel.setForeground(new Color(255, 152, 0));
        statusLabel.setFont(new Font("Arial", Font.BOLD, 12));
        detailsPanel.add(statusLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 8;
        detailsPanel.add(new JLabel("Application Date:"), gbc);
        gbc.gridx = 1;
        detailsPanel.add(new JLabel(new SimpleDateFormat("dd-MM-yyyy HH:mm").format(loan.getApplicationDate())), gbc);

        // Info message
        gbc.gridx = 0; gbc.gridy = 9; gbc.gridwidth = 2; gbc.insets = new Insets(20, 0, 0, 0);
        JLabel infoLabel = new JLabel("<html><center>Your application will be reviewed within 3-5 business days.<br>You will be contacted via email/phone.</center></html>", JLabel.CENTER);
        infoLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        detailsPanel.add(infoLabel, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton backButton = new JButton("BACK TO DASHBOARD");
        JButton newApplicationButton = new JButton("NEW APPLICATION");
        
        backButton.addActionListener(e -> { new LoginSuccessPage("admin"); dispose(); });
        newApplicationButton.addActionListener(e -> { new LoanApplicationForm(); dispose(); });

        buttonPanel.add(backButton);
        buttonPanel.add(newApplicationButton);

        add(headerPanel, BorderLayout.NORTH);
        add(detailsPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
}

// FORM 5: Account Search Form
class AccountSearchForm extends JFrame {
    private JTextField searchField;
    private JComboBox<String> searchTypeCombo;

    public AccountSearchForm() {
        setTitle("Search Account");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 250);
        setLocationRelativeTo(null);

        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(33, 150, 243));
        JLabel headerLabel = new JLabel("SEARCH ACCOUNT", JLabel.CENTER);
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerPanel.add(headerLabel);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Search Type
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST; gbc.insets = new Insets(5, 0, 5, 10);
        formPanel.add(new JLabel("Search By:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        searchTypeCombo = new JComboBox<>(new String[]{"Account Number", "Customer Name"});
        formPanel.add(searchTypeCombo, gbc);

        // Search Field
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Search Value:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        searchField = new JTextField(20);
        formPanel.add(searchField, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton searchButton = new JButton("SEARCH");
        JButton backButton = new JButton("BACK TO DASHBOARD");
        
        searchButton.setBackground(new Color(33, 150, 243));
        searchButton.setForeground(Color.BLACK);
        searchButton.addActionListener(e -> searchAccount());
        
        backButton.addActionListener(e -> { new LoginSuccessPage("admin"); dispose(); });

        buttonPanel.add(searchButton);
        buttonPanel.add(backButton);

        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void searchAccount() {
        String searchValue = searchField.getText().trim();
        String searchType = (String) searchTypeCombo.getSelectedItem();

        if (searchValue.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter search value!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<Account> foundAccounts = new ArrayList<>();
        
        if (searchType.equals("Account Number")) {
            Account account = BankDatabase.getInstance().getAccount(searchValue);
            if (account != null) {
                foundAccounts.add(account);
            }
        } else { // Search by Customer Name
            for (Account account : BankDatabase.getInstance().getAllAccounts()) {
                if (account.getCustomerName().toLowerCase().contains(searchValue.toLowerCase())) {
                    foundAccounts.add(account);
                }
            }
        }

        new AccountSearchResultsPage(foundAccounts, searchType, searchValue);
        dispose();
    }
}

// OUTPUT PAGE 5: Account Search Results
class AccountSearchResultsPage extends JFrame {
    public AccountSearchResultsPage(List<Account> accounts, String searchType, String searchValue) {
        setTitle("Search Results");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        initComponents(accounts, searchType, searchValue);
        setVisible(true);
    }

    private void initComponents(List<Account> accounts, String searchType, String searchValue) {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(33, 150, 243));
        JLabel headerLabel = new JLabel("SEARCH RESULTS", JLabel.CENTER);
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerPanel.add(headerLabel);

        // Results panel
        JPanel resultsPanel = new JPanel(new BorderLayout());
        resultsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Search info
        JLabel searchInfoLabel = new JLabel("Search: " + searchType + " = '" + searchValue + "' | Found " + accounts.size() + " result(s)");
        searchInfoLabel.setFont(new Font("Arial", Font.BOLD, 12));
        resultsPanel.add(searchInfoLabel, BorderLayout.NORTH);

        if (accounts.isEmpty()) {
            JLabel noResultsLabel = new JLabel("No accounts found matching your search criteria.", JLabel.CENTER);
            noResultsLabel.setFont(new Font("Arial", Font.ITALIC, 14));
            resultsPanel.add(noResultsLabel, BorderLayout.CENTER);
        } else {
            // Create table with account details
            String[] columnNames = {"Account No.", "Customer Name", "Email", "Phone", "Type", "Balance", "Created"};
            DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);

            for (Account account : accounts) {
                Object[] rowData = {
                    account.getAccountNumber(),
                    account.getCustomerName(),
                    account.getEmail(),
                    account.getPhone(),
                    account.getAccountType(),
                    "$" + String.format("%.2f", account.getBalance()),
                    new SimpleDateFormat("dd-MM-yyyy").format(account.getCreatedDate())
                };
                tableModel.addRow(rowData);
            }

            JTable table = new JTable(tableModel);
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            table.getTableHeader().setBackground(new Color(33, 150, 243));
            table.getTableHeader().setForeground(Color.WHITE);
            
            JScrollPane scrollPane = new JScrollPane(table);
            resultsPanel.add(scrollPane, BorderLayout.CENTER);

            // Account details button
            JPanel detailsPanel = new JPanel();
            JButton viewDetailsButton = new JButton("VIEW ACCOUNT DETAILS");
            viewDetailsButton.addActionListener(e -> {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    Account selectedAccount = accounts.get(selectedRow);
                    showAccountDetails(selectedAccount);
                } else {
                    JOptionPane.showMessageDialog(this, "Please select an account to view details!", "No Selection", JOptionPane.WARNING_MESSAGE);
                }
            });
            detailsPanel.add(viewDetailsButton);
            resultsPanel.add(detailsPanel, BorderLayout.SOUTH);
        }

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton newSearchButton = new JButton("NEW SEARCH");
        JButton backButton = new JButton("BACK TO DASHBOARD");
        
        newSearchButton.addActionListener(e -> { new AccountSearchForm(); dispose(); });
        backButton.addActionListener(e -> { new LoginSuccessPage("admin"); dispose(); });

        buttonPanel.add(newSearchButton);
        buttonPanel.add(backButton);

        add(headerPanel, BorderLayout.NORTH);
        add(resultsPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void showAccountDetails(Account account) {
        JFrame detailsFrame = new JFrame("Account Details - " + account.getAccountNumber());
        detailsFrame.setSize(600, 500);
        detailsFrame.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout());
        
        // Account info
        JPanel infoPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 15);

        gbc.gridx = 0; gbc.gridy = 0; infoPanel.add(new JLabel("Account Number:"), gbc);
        gbc.gridx = 1; infoPanel.add(new JLabel(account.getAccountNumber()), gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; infoPanel.add(new JLabel("Customer Name:"), gbc);
        gbc.gridx = 1; infoPanel.add(new JLabel(account.getCustomerName()), gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; infoPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; infoPanel.add(new JLabel(account.getEmail()), gbc);
        
        gbc.gridx = 0; gbc.gridy = 3; infoPanel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1; infoPanel.add(new JLabel(account.getPhone()), gbc);
        
        gbc.gridx = 0; gbc.gridy = 4; infoPanel.add(new JLabel("Account Type:"), gbc);
        gbc.gridx = 1; infoPanel.add(new JLabel(account.getAccountType()), gbc);
        
        gbc.gridx = 0; gbc.gridy = 5; infoPanel.add(new JLabel("Balance:"), gbc);
        gbc.gridx = 1; 
        JLabel balanceLabel = new JLabel("$" + String.format("%.2f", account.getBalance()));
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 12));
        balanceLabel.setForeground(new Color(25, 118, 210));
        infoPanel.add(balanceLabel, gbc);

        // Transaction history
        String[] txnColumns = {"Date", "Type", "Amount", "Description"};
        DefaultTableModel txnModel = new DefaultTableModel(txnColumns, 0);
        
        for (Transaction txn : account.getTransactions()) {
            Object[] rowData = {
                new SimpleDateFormat("dd-MM-yyyy HH:mm").format(txn.getTimestamp()),
                txn.getType(),
                "$" + String.format("%.2f", txn.getAmount()),
                txn.getDescription()
            };
            txnModel.addRow(rowData);
        }

        JTable txnTable = new JTable(txnModel);
        JScrollPane txnScrollPane = new JScrollPane(txnTable);
        txnScrollPane.setBorder(BorderFactory.createTitledBorder("Transaction History"));

        panel.add(infoPanel, BorderLayout.NORTH);
        panel.add(txnScrollPane, BorderLayout.CENTER);

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> detailsFrame.dispose());
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(closeButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        detailsFrame.add(panel);
        detailsFrame.setVisible(true);
    }
}

// FORM 6: Reports Selection Form
class ReportsPage extends JFrame {
    public ReportsPage() {
        setTitle("Banking Reports");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);

        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(63, 81, 181));
        JLabel headerLabel = new JLabel("BANKING REPORTS CENTER", JLabel.CENTER);
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerPanel.add(headerLabel);

        // Main panel with report options
        JPanel mainPanel = new JPanel(new GridLayout(3, 2, 20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Create report buttons
        JButton accountSummaryBtn = createReportButton("Account Summary Report", "View all accounts overview");
        JButton transactionReportBtn = createReportButton("Transaction Report", "Detailed transaction history");
        JButton balanceReportBtn = createReportButton("Balance Report", "Current balance summary");
        JButton loanReportBtn = createReportButton("Loan Applications Report", "View all loan applications");
        JButton customReportBtn = createReportButton("Custom Date Range Report", "Reports for specific date range");
        JButton accountStatementBtn = createReportButton("Account Statement", "Individual account statement");

        // Add action listeners
        accountSummaryBtn.addActionListener(e -> generateAccountSummaryReport());
        transactionReportBtn.addActionListener(e -> {new TransactionReportForm(); dispose();});
        balanceReportBtn.addActionListener(e -> generateBalanceReport());
        loanReportBtn.addActionListener(e -> generateLoanReport());
        customReportBtn.addActionListener(e -> {new CustomReportForm(); dispose();});
        accountStatementBtn.addActionListener(e -> {new AccountStatementForm(); dispose();});

        mainPanel.add(accountSummaryBtn);
        mainPanel.add(transactionReportBtn);
        mainPanel.add(balanceReportBtn);
        mainPanel.add(loanReportBtn);
        mainPanel.add(customReportBtn);
        mainPanel.add(accountStatementBtn);

        // Back button
        JPanel buttonPanel = new JPanel();
        JButton backButton = new JButton("BACK TO DASHBOARD");
        backButton.addActionListener(e -> { new LoginSuccessPage("admin"); dispose(); });
        buttonPanel.add(backButton);

        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JButton createReportButton(String title, String description) {
        JButton button = new JButton("<html><center><b>" + title + "</b><br><small>" + description + "</small></center></html>");
        button.setPreferredSize(new Dimension(200, 80));
        button.setFont(new Font("Arial", Font.PLAIN, 11));
        button.setBackground(new Color(245, 245, 245));
        return button;
    }

    private void generateAccountSummaryReport() {
        List<Account> accounts = BankDatabase.getInstance().getAllAccounts();
        new AccountSummaryReportPage(accounts);
        dispose();
    }

    private void generateBalanceReport() {
        List<Account> accounts = BankDatabase.getInstance().getAllAccounts();
        new BalanceReportPage(accounts);
        dispose();
    }

    private void generateLoanReport() {
        List<LoanApplication> loans = BankDatabase.getInstance().getAllLoanApplications();
        new LoanReportPage(loans);
        dispose();
    }
}

// FORM 7: Transaction Report Form (Input)
class TransactionReportForm extends JFrame {
    private JTextField accountNumberField;
    private JComboBox<String> transactionTypeCombo;
    private JTextField fromDateField, toDateField;

    public TransactionReportForm() {
        setTitle("Transaction Report Parameters");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 350);
        setLocationRelativeTo(null);

        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(63, 81, 181));
        JLabel headerLabel = new JLabel("TRANSACTION REPORT PARAMETERS", JLabel.CENTER);
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 14));
        headerPanel.add(headerLabel);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Account Number (Optional)
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST; gbc.insets = new Insets(5, 0, 5, 10);
        formPanel.add(new JLabel("Account Number (Optional):"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        accountNumberField = new JTextField(20);
        formPanel.add(accountNumberField, gbc);

        // Transaction Type
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Transaction Type:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        transactionTypeCombo = new JComboBox<>(new String[]{"ALL", "DEPOSIT", "WITHDRAWAL", "TRANSFER"});
        formPanel.add(transactionTypeCombo, gbc);

        // From Date
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("From Date (dd-mm-yyyy):"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        fromDateField = new JTextField(20);
        fromDateField.setText("01-01-2024"); // Default value
        formPanel.add(fromDateField, gbc);

        // To Date
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("To Date (dd-mm-yyyy):"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        toDateField = new JTextField(20);
        toDateField.setText(new SimpleDateFormat("dd-MM-yyyy").format(new Date())); // Today's date
        formPanel.add(toDateField, gbc);

        // Info label
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.insets = new Insets(15, 0, 0, 0);
        JLabel infoLabel = new JLabel("<html><i>Leave account number empty to get report for all accounts</i></html>");
        infoLabel.setFont(new Font("Arial", Font.ITALIC, 10));
        formPanel.add(infoLabel, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton generateButton = new JButton("GENERATE REPORT");
        JButton backButton = new JButton("BACK TO REPORTS");
        
        generateButton.setBackground(new Color(63, 81, 181));
        generateButton.setForeground(Color.BLACK);
        generateButton.addActionListener(e -> generateTransactionReport());
        
        backButton.addActionListener(e -> { new ReportsPage(); dispose(); });

        buttonPanel.add(generateButton);
        buttonPanel.add(backButton);

        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void generateTransactionReport() {
        String accountNumber = accountNumberField.getText().trim();
        String transactionType = (String) transactionTypeCombo.getSelectedItem();
        String fromDateStr = fromDateField.getText().trim();
        String toDateStr = toDateField.getText().trim();

        // Simple validation
        if (fromDateStr.isEmpty() || toDateStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both dates!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        new TransactionReportPage(accountNumber, transactionType, fromDateStr, toDateStr);
        dispose();
    }
}

// FORM 8: Custom Report Form (Input)
class CustomReportForm extends JFrame {
    private JTextField fromDateField, toDateField;
    private JCheckBox includeAccountsCheck, includeTransactionsCheck, includeLoansCheck;

    public CustomReportForm() {
        setTitle("Custom Report Parameters");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 300);
        setLocationRelativeTo(null);

        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(63, 81, 181));
        JLabel headerLabel = new JLabel("CUSTOM REPORT PARAMETERS", JLabel.CENTER);
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 14));
        headerPanel.add(headerLabel);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Date Range
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST; gbc.insets = new Insets(5, 0, 5, 10);
        formPanel.add(new JLabel("From Date (dd-mm-yyyy):"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        fromDateField = new JTextField(15);
        fromDateField.setPreferredSize(new Dimension(150, 25));
        fromDateField.setText("01-01-2024");
        formPanel.add(fromDateField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        formPanel.add(new JLabel("To Date (dd-mm-yyyy):"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        toDateField = new JTextField(15);
        toDateField.setPreferredSize(new Dimension(150, 25));
        toDateField.setText(new SimpleDateFormat("dd-MM-yyyy").format(new Date()));
        formPanel.add(toDateField, gbc);

        // Include options
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.insets = new Insets(20, 0, 5, 0);
        JLabel optionsLabel = new JLabel("Include in Report:");
        optionsLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(optionsLabel, gbc);

        gbc.gridy = 3; gbc.insets = new Insets(5, 20, 5, 0);
        includeAccountsCheck = new JCheckBox("Account Summary", true);
        formPanel.add(includeAccountsCheck, gbc);

        gbc.gridy = 4;
        includeTransactionsCheck = new JCheckBox("Transaction Details", true);
        formPanel.add(includeTransactionsCheck, gbc);

        gbc.gridy = 5;
        includeLoansCheck = new JCheckBox("Loan Applications", true);
        formPanel.add(includeLoansCheck, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton generateButton = new JButton("GENERATE CUSTOM REPORT");
        JButton backButton = new JButton("BACK TO REPORTS");
        
        generateButton.setBackground(new Color(63, 81, 181));
        generateButton.setForeground(Color.BLACK);
        generateButton.addActionListener(e -> generateCustomReport());
        
        backButton.addActionListener(e -> { new ReportsPage(); dispose(); });

        buttonPanel.add(generateButton);
        buttonPanel.add(backButton);

        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void generateCustomReport() {
        String fromDateStr = fromDateField.getText().trim();
        String toDateStr = toDateField.getText().trim();

        if (fromDateStr.isEmpty() || toDateStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both dates!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!includeAccountsCheck.isSelected() && !includeTransactionsCheck.isSelected() && !includeLoansCheck.isSelected()) {
            JOptionPane.showMessageDialog(this, "Please select at least one report section!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        new CustomReportPage(fromDateStr, toDateStr, includeAccountsCheck.isSelected(), 
                           includeTransactionsCheck.isSelected(), includeLoansCheck.isSelected());
        dispose();
    }
}

// FORM 9: Account Statement Form (Input)
class AccountStatementForm extends JFrame {
    private JTextField accountNumberField;
    private JTextField fromDateField, toDateField;

    public AccountStatementForm() {
        setTitle("Account Statement Parameters");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 250);
        setLocationRelativeTo(null);

        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(63, 81, 181));
        JLabel headerLabel = new JLabel("ACCOUNT STATEMENT PARAMETERS", JLabel.CENTER);
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 14));
        headerPanel.add(headerLabel);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Account Number
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST; gbc.insets = new Insets(5, 0, 5, 10);
        formPanel.add(new JLabel("Account Number:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        accountNumberField = new JTextField(20);
        formPanel.add(accountNumberField, gbc);

        // From Date
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("From Date (dd-mm-yyyy):"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        fromDateField = new JTextField(20);
        fromDateField.setText("01-01-2024");
        formPanel.add(fromDateField, gbc);

        // To Date
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("To Date (dd-mm-yyyy):"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        toDateField = new JTextField(20);
        toDateField.setText(new SimpleDateFormat("dd-MM-yyyy").format(new Date()));
        formPanel.add(toDateField, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton generateButton = new JButton("GENERATE STATEMENT");
        JButton backButton = new JButton("BACK TO REPORTS");
        
        generateButton.setBackground(new Color(63, 81, 181));
        generateButton.setForeground(Color.BLACK);
        generateButton.addActionListener(e -> generateAccountStatement());
        
        backButton.addActionListener(e -> { new ReportsPage(); dispose(); });

        buttonPanel.add(generateButton);
        buttonPanel.add(backButton);

        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void generateAccountStatement() {
        String accountNumber = accountNumberField.getText().trim();
        String fromDateStr = fromDateField.getText().trim();
        String toDateStr = toDateField.getText().trim();

        if (accountNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter account number!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (fromDateStr.isEmpty() || toDateStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both dates!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Account account = BankDatabase.getInstance().getAccount(accountNumber);
        if (account == null) {
            JOptionPane.showMessageDialog(this, "Account not found!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        new AccountStatementPage(account, fromDateStr, toDateStr);
        //dispose();
    }
}

// OUTPUT PAGE 6: Account Summary Report
class AccountSummaryReportPage extends JFrame {
    public AccountSummaryReportPage(List<Account> accounts) {
        setTitle("Account Summary Report");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        initComponents(accounts);
        setVisible(true);
    }

    private void initComponents(List<Account> accounts) {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(63, 81, 181));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel titleLabel = new JLabel("ACCOUNT SUMMARY REPORT", JLabel.LEFT);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel dateLabel = new JLabel("Generated on: " + new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date()), JLabel.RIGHT);
        dateLabel.setForeground(Color.WHITE);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(dateLabel, BorderLayout.EAST);

        // Summary stats
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        double totalBalance = accounts.stream().mapToDouble(Account::getBalance).sum();
        int savingsCount = (int) accounts.stream().filter(a -> "Savings".equals(a.getAccountType())).count();
        int currentCount = (int) accounts.stream().filter(a -> "Current".equals(a.getAccountType())).count();
        int fdCount = (int) accounts.stream().filter(a -> "Fixed Deposit".equals(a.getAccountType())).count();

        statsPanel.add(createStatCard("Total Accounts", String.valueOf(accounts.size())));
        statsPanel.add(createStatCard("Total Balance", "$" + String.format("%.2f", totalBalance)));
        statsPanel.add(createStatCard("Savings Accounts", String.valueOf(savingsCount)));
        statsPanel.add(createStatCard("Current Accounts", String.valueOf(currentCount)));

        // Table
        String[] columnNames = {"Account No.", "Customer Name", "Email", "Phone", "Type", "Balance", "Created Date"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);

        for (Account account : accounts) {
            Object[] rowData = {
                account.getAccountNumber(),
                account.getCustomerName(),
                account.getEmail(),
                account.getPhone(),
                account.getAccountType(),
                "$" + String.format("%.2f", account.getBalance()),
                new SimpleDateFormat("dd-MM-yyyy").format(account.getCreatedDate())
            };
            tableModel.addRow(rowData);
        }

        JTable table = new JTable(tableModel);
        table.getTableHeader().setBackground(new Color(245, 245, 245));
        JScrollPane scrollPane = new JScrollPane(table);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton backButton = new JButton("BACK TO REPORTS");
        JButton printButton = new JButton("PRINT REPORT");
        
        backButton.addActionListener(e -> { new ReportsPage(); dispose(); });
        printButton.addActionListener(e -> JOptionPane.showMessageDialog(this, "Print functionality would be implemented here!"));

        buttonPanel.add(backButton);
        buttonPanel.add(printButton);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BorderLayout()); // or BoxLayout

        centerPanel.add(scrollPane, BorderLayout.NORTH);   // this will go on top
        centerPanel.add(statsPanel, BorderLayout.SOUTH);    // this will go just below

        add(headerPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createStatCard(String label, String value) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        card.setBackground(Color.WHITE);

        JLabel valueLabel = new JLabel(value, JLabel.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 18));
        valueLabel.setForeground(new Color(63, 81, 181));

        JLabel labelLabel = new JLabel(label, JLabel.CENTER);
        labelLabel.setFont(new Font("Arial", Font.PLAIN, 10));

        card.add(valueLabel, BorderLayout.CENTER);
        card.add(labelLabel, BorderLayout.SOUTH);

        return card;
    }
}

// OUTPUT PAGE 7: Transaction Report
class TransactionReportPage extends JFrame {
    public TransactionReportPage(String accountNumber, String transactionType, String fromDate, String toDate) {
        setTitle("Transaction Report");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        initComponents(accountNumber, transactionType, fromDate, toDate);
        setVisible(true);
    }

    private void initComponents(String accountNumber, String transactionType, String fromDate, String toDate) {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(63, 81, 181));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel titleLabel = new JLabel("TRANSACTION REPORT", JLabel.LEFT);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel dateLabel = new JLabel("Period: " + fromDate + " to " + toDate, JLabel.RIGHT);
        dateLabel.setForeground(Color.WHITE);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(dateLabel, BorderLayout.EAST);

        // Collect transactions based on criteria
        List<TransactionData> transactions = new ArrayList<>();
        List<Account> accounts = BankDatabase.getInstance().getAllAccounts();

        for (Account account : accounts) {
            // If specific account number is provided, filter by it
            if (!accountNumber.isEmpty() && !account.getAccountNumber().equals(accountNumber)) {
                continue;
            }

            for (Transaction txn : account.getTransactions()) {
                // Filter by transaction type if not "ALL"
                if (!transactionType.equals("ALL") && !txn.getType().equals(transactionType)) {
                    continue;
                }
                
                transactions.add(new TransactionData(account.getAccountNumber(), account.getCustomerName(), txn));
            }
        }

        // Summary stats
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        double totalDeposits = transactions.stream()
            .filter(t -> "DEPOSIT".equals(t.transaction.getType()))
            .mapToDouble(t -> t.transaction.getAmount()).sum();
        
        double totalWithdrawals = transactions.stream()
            .filter(t -> "WITHDRAWAL".equals(t.transaction.getType()))
            .mapToDouble(t -> t.transaction.getAmount()).sum();

        long depositCount = transactions.stream().filter(t -> "DEPOSIT".equals(t.transaction.getType())).count();
        long withdrawalCount = transactions.stream().filter(t -> "WITHDRAWAL".equals(t.transaction.getType())).count();

        statsPanel.add(createStatCard("Total Transactions", String.valueOf(transactions.size())));
        statsPanel.add(createStatCard("Total Deposits", "$" + String.format("%.2f", totalDeposits)));
        statsPanel.add(createStatCard("Total Withdrawals", "$" + String.format("%.2f", totalWithdrawals)));
        statsPanel.add(createStatCard("Net Amount", "$" + String.format("%.2f", totalDeposits - totalWithdrawals)));

        // Table
        String[] columnNames = {"Date", "Account No.", "Customer Name", "Type", "Amount", "Description"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);

        for (TransactionData txnData : transactions) {
            Object[] rowData = {
                new SimpleDateFormat("dd-MM-yyyy HH:mm").format(txnData.transaction.getTimestamp()),
                txnData.accountNumber,
                txnData.customerName,
                txnData.transaction.getType(),
                "$" + String.format("%.2f", txnData.transaction.getAmount()),
                txnData.transaction.getDescription()
            };
            tableModel.addRow(rowData);
        }

        JTable table = new JTable(tableModel);
        table.getTableHeader().setBackground(new Color(245, 245, 245));
        JScrollPane scrollPane = new JScrollPane(table);

        // Filter info
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        String filterInfo = "Filters: ";
        if (!accountNumber.isEmpty()) filterInfo += "Account: " + accountNumber + " | ";
        filterInfo += "Type: " + transactionType + " | Period: " + fromDate + " to " + toDate;
        
        JLabel filterLabel = new JLabel(filterInfo);
        filterLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        filterPanel.add(filterLabel);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton backButton = new JButton("BACK TO REPORTS");
        JButton printButton = new JButton("PRINT REPORT");
        
        backButton.addActionListener(e -> { new ReportsPage(); dispose(); });
        printButton.addActionListener(e -> JOptionPane.showMessageDialog(this, "Print functionality would be implemented here!"));

        buttonPanel.add(backButton);
        buttonPanel.add(printButton);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BorderLayout()); // or BoxLayout

        bottomPanel.add(statsPanel, BorderLayout.NORTH);   // this will go on top
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);    // this will go just below

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BorderLayout()); // or BoxLayout

        topPanel.add(headerPanel, BorderLayout.NORTH);   // this will go on top
        topPanel.add(filterPanel, BorderLayout.SOUTH);    // this will go just below

        add(topPanel, BorderLayout.NORTH);
        //add(statsPanel, BorderLayout.PAGE_END);
        //add(filterPanel, BorderLayout.BEFORE_FIRST_LINE);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createStatCard(String label, String value) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        card.setBackground(Color.WHITE);

        JLabel valueLabel = new JLabel(value, JLabel.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 14));
        valueLabel.setForeground(new Color(63, 81, 181));

        JLabel labelLabel = new JLabel(label, JLabel.CENTER);
        labelLabel.setFont(new Font("Arial", Font.PLAIN, 10));

        card.add(valueLabel, BorderLayout.CENTER);
        card.add(labelLabel, BorderLayout.SOUTH);

        return card;
    }

    // Helper class to store transaction data with account info
    private static class TransactionData {
        String accountNumber;
        String customerName;
        Transaction transaction;

        TransactionData(String accountNumber, String customerName, Transaction transaction) {
            this.accountNumber = accountNumber;
            this.customerName = customerName;
            this.transaction = transaction;
        }
    }
}

// OUTPUT PAGE 8: Balance Report
class BalanceReportPage extends JFrame {
    public BalanceReportPage(List<Account> accounts) {
        setTitle("Balance Report");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        initComponents(accounts);
        setVisible(true);
    }

    private void initComponents(List<Account> accounts) {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(63, 81, 181));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel titleLabel = new JLabel("BALANCE REPORT", JLabel.LEFT);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel dateLabel = new JLabel("Generated on: " + new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date()), JLabel.RIGHT);
        dateLabel.setForeground(Color.WHITE);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(dateLabel, BorderLayout.EAST);

        // Balance categories
        List<Account> highBalance = accounts.stream().filter(a -> a.getBalance() >= 10000).collect(java.util.stream.Collectors.toList());
        List<Account> mediumBalance = accounts.stream().filter(a -> a.getBalance() >= 1000 && a.getBalance() < 10000).collect(java.util.stream.Collectors.toList());
        List<Account> lowBalance = accounts.stream().filter(a -> a.getBalance() < 1000).collect(java.util.stream.Collectors.toList());

        // Summary stats
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        double totalBalance = accounts.stream().mapToDouble(Account::getBalance).sum();
        double avgBalance = accounts.isEmpty() ? 0 : totalBalance / accounts.size();

        statsPanel.add(createStatCard("Total Balance", "$" + String.format("%.2f", totalBalance)));
        statsPanel.add(createStatCard("Average Balance", "$" + String.format("%.2f", avgBalance)));
        statsPanel.add(createStatCard("High Balance (>$10K)", String.valueOf(highBalance.size())));
        statsPanel.add(createStatCard("Low Balance (<$1K)", String.valueOf(lowBalance.size())));

        // Table
        String[] columnNames = {"Account No.", "Customer Name", "Account Type", "Current Balance", "Balance Category"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);

        for (Account account : accounts) {
            String category;
            if (account.getBalance() >= 10000) category = "High";
            else if (account.getBalance() >= 1000) category = "Medium";
            else category = "Low";

            Object[] rowData = {
                account.getAccountNumber(),
                account.getCustomerName(),
                account.getAccountType(),
                "$" + String.format("%.2f", account.getBalance()),
                category
            };
            tableModel.addRow(rowData);
        }

        JTable table = new JTable(tableModel);
        table.getTableHeader().setBackground(new Color(245, 245, 245));
        
        // Color code rows based on balance
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    String category = (String) table.getValueAt(row, 4);
                    switch (category) {
                        case "High":
                            c.setBackground(new Color(200, 255, 200)); // Light green
                            break;
                        case "Medium":
                            c.setBackground(new Color(255, 255, 200)); // Light yellow
                            break;
                        case "Low":
                            c.setBackground(new Color(255, 200, 200)); // Light red
                            break;
                        default:
                            c.setBackground(Color.WHITE);
                    }
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton backButton = new JButton("BACK TO REPORTS");
        JButton printButton = new JButton("PRINT REPORT");
        
        backButton.addActionListener(e -> { new ReportsPage(); dispose(); });
        printButton.addActionListener(e -> JOptionPane.showMessageDialog(this, "Print functionality would be implemented here!"));

        buttonPanel.add(backButton);
        buttonPanel.add(printButton);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BorderLayout()); // or BoxLayout

        bottomPanel.add(statsPanel, BorderLayout.NORTH);   // this will go on top
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);    // this will go just below

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createStatCard(String label, String value) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        card.setBackground(Color.WHITE);

        JLabel valueLabel = new JLabel(value, JLabel.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 14));
        valueLabel.setForeground(new Color(63, 81, 181));

        JLabel labelLabel = new JLabel(label, JLabel.CENTER);
        labelLabel.setFont(new Font("Arial", Font.PLAIN, 10));

        card.add(valueLabel, BorderLayout.CENTER);
        card.add(labelLabel, BorderLayout.SOUTH);

        return card;
    }
}

// OUTPUT PAGE 9: Loan Report
class LoanReportPage extends JFrame {
    public LoanReportPage(List<LoanApplication> loans) {
        setTitle("Loan Applications Report");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        initComponents(loans);
        setVisible(true);
    }

    private void initComponents(List<LoanApplication> loans) {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(63, 81, 181));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel titleLabel = new JLabel("LOAN APPLICATIONS REPORT", JLabel.LEFT);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel dateLabel = new JLabel("Generated on: " + new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date()), JLabel.RIGHT);
        dateLabel.setForeground(Color.WHITE);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(dateLabel, BorderLayout.EAST);

        // Summary stats
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        long pendingCount = loans.stream().filter(l -> "PENDING".equals(l.getStatus())).count();
        long approvedCount = loans.stream().filter(l -> "APPROVED".equals(l.getStatus())).count();
        long rejectedCount = loans.stream().filter(l -> "REJECTED".equals(l.getStatus())).count();
        double totalLoanAmount = loans.stream().mapToDouble(LoanApplication::getLoanAmount).sum();

        statsPanel.add(createStatCard("Total Applications", String.valueOf(loans.size())));
        statsPanel.add(createStatCard("Pending", String.valueOf(pendingCount)));
        statsPanel.add(createStatCard("Approved", String.valueOf(approvedCount)));
        statsPanel.add(createStatCard("Total Amount", "$" + String.format("%.2f", totalLoanAmount)));

        // Table
        String[] columnNames = {"Application ID", "Account No.", "Customer Name", "Loan Type", "Amount", "Tenure", "Status", "Date Applied"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);

        for (LoanApplication loan : loans) {
            Object[] rowData = {
                loan.getApplicationId(),
                loan.getAccountNumber(),
                loan.getCustomerName(),
                loan.getLoanType(),
                "$" + String.format("%.2f", loan.getLoanAmount()),
                loan.getTenure() + " years",
                loan.getStatus(),
                new SimpleDateFormat("dd-MM-yyyy").format(loan.getApplicationDate())
            };
            tableModel.addRow(rowData);
        }

        JTable table = new JTable(tableModel);
        table.getTableHeader().setBackground(new Color(245, 245, 245));
        
        // Color code rows based on status
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    String status = (String) table.getValueAt(row, 6);
                    switch (status) {
                        case "APPROVED":
                            c.setBackground(new Color(200, 255, 200)); // Light green
                            break;
                        case "PENDING":
                            c.setBackground(new Color(255, 255, 200)); // Light yellow
                            break;
                        case "REJECTED":
                            c.setBackground(new Color(255, 200, 200)); // Light red
                            break;
                        default:
                            c.setBackground(Color.WHITE);
                    }
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton backButton = new JButton("BACK TO REPORTS");
        JButton printButton = new JButton("PRINT REPORT");
        
        backButton.addActionListener(e -> { new ReportsPage(); dispose(); });
        printButton.addActionListener(e -> JOptionPane.showMessageDialog(this, "Print functionality would be implemented here!"));

        buttonPanel.add(backButton);
        buttonPanel.add(printButton);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BorderLayout()); // or BoxLayout

        bottomPanel.add(statsPanel, BorderLayout.NORTH);   // this will go on top
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);    // this will go just below

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createStatCard(String label, String value) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        card.setBackground(Color.WHITE);

        JLabel valueLabel = new JLabel(value, JLabel.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 14));
        valueLabel.setForeground(new Color(63, 81, 181));

        JLabel labelLabel = new JLabel(label, JLabel.CENTER);
        labelLabel.setFont(new Font("Arial", Font.PLAIN, 10));

        card.add(valueLabel, BorderLayout.CENTER);
        card.add(labelLabel, BorderLayout.SOUTH);

        return card;
    }
}

// OUTPUT PAGE 10: Custom Report
class CustomReportPage extends JFrame {
    public CustomReportPage(String fromDate, String toDate, boolean includeAccounts, boolean includeTransactions, boolean includeLoans) {
        setTitle("Custom Report");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        initComponents(fromDate, toDate, includeAccounts, includeTransactions, includeLoans);
        setVisible(true);
    }

    private void initComponents(String fromDate, String toDate, boolean includeAccounts, boolean includeTransactions, boolean includeLoans) {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(63, 81, 181));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel titleLabel = new JLabel("CUSTOM REPORT", JLabel.LEFT);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel dateLabel = new JLabel("Period: " + fromDate + " to " + toDate, JLabel.RIGHT);
        dateLabel.setForeground(Color.WHITE);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(dateLabel, BorderLayout.EAST);

        // Main content with tabs
        JTabbedPane tabbedPane = new JTabbedPane();

        if (includeAccounts) {
            List<Account> accounts = BankDatabase.getInstance().getAllAccounts();
            JPanel accountPanel = createAccountSummaryPanel(accounts);
            tabbedPane.addTab("Account Summary", accountPanel);
        }

        if (includeTransactions) {
            JPanel transactionPanel = createTransactionSummaryPanel();
            tabbedPane.addTab("Transaction Summary", transactionPanel);
        }

        if (includeLoans) {
            List<LoanApplication> loans = BankDatabase.getInstance().getAllLoanApplications();
            JPanel loanPanel = createLoanSummaryPanel(loans);
            tabbedPane.addTab("Loan Summary", loanPanel);
        }

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton backButton = new JButton("BACK TO REPORTS");
        JButton printButton = new JButton("PRINT REPORT");
        
        backButton.addActionListener(e -> { new ReportsPage(); dispose(); });
        printButton.addActionListener(e -> JOptionPane.showMessageDialog(this, "Print functionality would be implemented here!"));

        buttonPanel.add(backButton);
        buttonPanel.add(printButton);
        
        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createAccountSummaryPanel(List<Account> accounts) {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Stats
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        double totalBalance = accounts.stream().mapToDouble(Account::getBalance).sum();
        int savingsCount = (int) accounts.stream().filter(a -> "Savings".equals(a.getAccountType())).count();
        int currentCount = (int) accounts.stream().filter(a -> "Current".equals(a.getAccountType())).count();

        statsPanel.add(createStatCard("Total Accounts", String.valueOf(accounts.size())));
        statsPanel.add(createStatCard("Total Balance", "$" + String.format("%.2f", totalBalance)));
        statsPanel.add(createStatCard("Savings/Current", savingsCount + "/" + currentCount));

        // Table
        String[] columnNames = {"Account No.", "Customer Name", "Type", "Balance"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);

        for (Account account : accounts) {
            Object[] rowData = {
                account.getAccountNumber(),
                account.getCustomerName(),
                account.getAccountType(),
                "$" + String.format("%.2f", account.getBalance())
            };
            tableModel.addRow(rowData);
        }

        JTable table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        panel.add(statsPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createTransactionSummaryPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Collect all transactions
        List<Transaction> allTransactions = new ArrayList<>();
        for (Account account : BankDatabase.getInstance().getAllAccounts()) {
            allTransactions.addAll(account.getTransactions());
        }

        // Stats
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        double totalDeposits = allTransactions.stream()
            .filter(t -> "DEPOSIT".equals(t.getType()))
            .mapToDouble(Transaction::getAmount).sum();
        
        double totalWithdrawals = allTransactions.stream()
            .filter(t -> "WITHDRAWAL".equals(t.getType()))
            .mapToDouble(Transaction::getAmount).sum();

        statsPanel.add(createStatCard("Total Transactions", String.valueOf(allTransactions.size())));
        statsPanel.add(createStatCard("Total Deposits", "$" + String.format("%.2f", totalDeposits)));
        statsPanel.add(createStatCard("Total Withdrawals", "$" + String.format("%.2f", totalWithdrawals)));

        // Table showing transaction summary by type
        String[] columnNames = {"Transaction Type", "Count", "Total Amount"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);

        Map<String, Double> typeAmounts = new HashMap<>();
        Map<String, Integer> typeCounts = new HashMap<>();

        for (Transaction txn : allTransactions) {
            typeAmounts.merge(txn.getType(), txn.getAmount(), Double::sum);
            typeCounts.merge(txn.getType(), 1, Integer::sum);
        }

        for (String type : typeAmounts.keySet()) {
            Object[] rowData = {
                type,
                typeCounts.get(type),
                "$" + String.format("%.2f", typeAmounts.get(type))
            };
            tableModel.addRow(rowData);
        }

        JTable table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        panel.add(statsPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createLoanSummaryPanel(List<LoanApplication> loans) {
        JPanel panel = new JPanel(new BorderLayout());

        // Stats
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        long pendingCount = loans.stream().filter(l -> "PENDING".equals(l.getStatus())).count();
        double totalAmount = loans.stream().mapToDouble(LoanApplication::getLoanAmount).sum();

        statsPanel.add(createStatCard("Total Applications", String.valueOf(loans.size())));
        statsPanel.add(createStatCard("Pending Applications", String.valueOf(pendingCount)));
        statsPanel.add(createStatCard("Total Loan Amount", "$" + String.format("%.2f", totalAmount)));

        // Table showing loan summary by type
        String[] columnNames = {"Loan Type", "Count", "Total Amount"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);

        Map<String, Double> typeAmounts = new HashMap<>();
        Map<String, Integer> typeCounts = new HashMap<>();

        for (LoanApplication loan : loans) {
            typeAmounts.merge(loan.getLoanType(), loan.getLoanAmount(), Double::sum);
            typeCounts.merge(loan.getLoanType(), 1, Integer::sum);
        }

        for (String type : typeAmounts.keySet()) {
            Object[] rowData = {
                type,
                typeCounts.get(type),
                "$" + String.format("%.2f", typeAmounts.get(type))
            };
            tableModel.addRow(rowData);
        }

        JTable table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        panel.add(statsPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStatCard(String label, String value) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        card.setBackground(Color.WHITE);

        JLabel valueLabel = new JLabel(value, JLabel.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 14));
        valueLabel.setForeground(new Color(63, 81, 181));

        JLabel labelLabel = new JLabel(label, JLabel.CENTER);
        labelLabel.setFont(new Font("Arial", Font.PLAIN, 10));

        card.add(valueLabel, BorderLayout.CENTER);
        card.add(labelLabel, BorderLayout.SOUTH);

        return card;
    }
}

// OUTPUT PAGE 11: Account Statement
class AccountStatementPage extends JFrame {
    public AccountStatementPage(Account account, String fromDate, String toDate) {
        setTitle("Account Statement - " + account.getAccountNumber());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 700);
        setLocationRelativeTo(null);

        initComponents(account, fromDate, toDate);
        setVisible(true);
    }

    private void initComponents(Account account, String fromDate, String toDate) {
        setLayout(new BorderLayout());

        // Header with bank letterhead style
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JPanel bankInfoPanel = new JPanel(new GridLayout(3, 1));
        bankInfoPanel.add(new JLabel("BANKING MANAGEMENT SYSTEM", JLabel.CENTER));
        bankInfoPanel.add(new JLabel("123 Banking Street, Financial District", JLabel.CENTER));
        bankInfoPanel.add(new JLabel("Phone: +1-555-BANK (2265) | Email: info@bankingsystem.com", JLabel.CENTER));
        
        JLabel statementTitle = new JLabel("ACCOUNT STATEMENT", JLabel.CENTER);
        statementTitle.setFont(new Font("Arial", Font.BOLD, 18));

        headerPanel.add(bankInfoPanel, BorderLayout.NORTH);
        headerPanel.add(statementTitle, BorderLayout.CENTER);

        // Account details
        JPanel accountInfoPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        accountInfoPanel.setBorder(BorderFactory.createTitledBorder("Account Information"));
        accountInfoPanel.setBackground(Color.WHITE);

        gbc.anchor = GridBagConstraints.WEST; gbc.insets = new Insets(5, 10, 5, 20);

        gbc.gridx = 0; gbc.gridy = 0; accountInfoPanel.add(new JLabel("Account Number:"), gbc);
        gbc.gridx = 1; accountInfoPanel.add(new JLabel(account.getAccountNumber()), gbc);
        gbc.gridx = 2; accountInfoPanel.add(new JLabel("Statement Period:"), gbc);
        gbc.gridx = 3; accountInfoPanel.add(new JLabel(fromDate + " to " + toDate), gbc);

        gbc.gridx = 0; gbc.gridy = 1; accountInfoPanel.add(new JLabel("Account Holder:"), gbc);
        gbc.gridx = 1; accountInfoPanel.add(new JLabel(account.getCustomerName()), gbc);
        gbc.gridx = 2; accountInfoPanel.add(new JLabel("Account Type:"), gbc);
        gbc.gridx = 3; accountInfoPanel.add(new JLabel(account.getAccountType()), gbc);

        gbc.gridx = 0; gbc.gridy = 2; accountInfoPanel.add(new JLabel("Current Balance:"), gbc);
        gbc.gridx = 1; 
        JLabel balanceLabel = new JLabel("$" + String.format("%.2f", account.getBalance()));
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 12));
        balanceLabel.setForeground(new Color(0, 128, 0));
        accountInfoPanel.add(balanceLabel, gbc);
        gbc.gridx = 2; accountInfoPanel.add(new JLabel("Generated On:"), gbc);
        gbc.gridx = 3; accountInfoPanel.add(new JLabel(new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date())), gbc);

        // Transaction summary
        JPanel summaryPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Transaction Summary"));
        summaryPanel.setBackground(Color.WHITE);

        List<Transaction> transactions = account.getTransactions();
        double totalDeposits = transactions.stream().filter(t -> "DEPOSIT".equals(t.getType())).mapToDouble(Transaction::getAmount).sum();
        double totalWithdrawals = transactions.stream().filter(t -> "WITHDRAWAL".equals(t.getType())).mapToDouble(Transaction::getAmount).sum();
        long depositCount = transactions.stream().filter(t -> "DEPOSIT".equals(t.getType())).count();
        long withdrawalCount = transactions.stream().filter(t -> "WITHDRAWAL".equals(t.getType())).count();

        summaryPanel.add(createSummaryCard("Total Deposits", String.valueOf(depositCount), "$" + String.format("%.2f", totalDeposits)));
        summaryPanel.add(createSummaryCard("Total Withdrawals", String.valueOf(withdrawalCount), "$" + String.format("%.2f", totalWithdrawals)));
        summaryPanel.add(createSummaryCard("Net Amount", "", "$" + String.format("%.2f", totalDeposits - totalWithdrawals)));
        summaryPanel.add(createSummaryCard("Total Transactions", String.valueOf(transactions.size()), ""));

        // Transaction table
        String[] columnNames = {"Date", "Transaction ID", "Description", "Type", "Amount", "Balance"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);

        // Sort transactions by date
        transactions.sort((t1, t2) -> t1.getTimestamp().compareTo(t2.getTimestamp()));

        double runningBalance = 0;
        for (Transaction txn : transactions) {
            if ("DEPOSIT".equals(txn.getType())) {
                runningBalance += txn.getAmount();
            } else if ("WITHDRAWAL".equals(txn.getType())) {
                runningBalance -= txn.getAmount();
            }

            Object[] rowData = {
                new SimpleDateFormat("dd-MM-yyyy HH:mm").format(txn.getTimestamp()),
                txn.getTransactionId(),
                txn.getDescription(),
                txn.getType(),
                ("WITHDRAWAL".equals(txn.getType()) ? "-" : "+") + "$" + String.format("%.2f", txn.getAmount()),
                "$" + String.format("%.2f", runningBalance)
            };
            tableModel.addRow(rowData);
        }

        JTable table = new JTable(tableModel);
        table.getTableHeader().setBackground(new Color(245, 245, 245));
        table.setRowHeight(25);
        
        // Color code transaction types
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected && column == 4) { // Amount column
                    String amount = (String) value;
                    if (amount.startsWith("-")) {
                        c.setForeground(Color.RED);
                    } else {
                        c.setForeground(new Color(0, 128, 0));
                    }
                } else if (!isSelected) {
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Transaction Details"));

        // Footer with disclaimer
        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(Color.WHITE);
        JLabel disclaimerLabel = new JLabel("<html><center><i>This is a computer generated statement and does not require signature.<br>For any queries, please contact customer service.</i></center></html>");
        disclaimerLabel.setFont(new Font("Arial", Font.ITALIC, 10));
        footerPanel.add(disclaimerLabel);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton backButton = new JButton("BACK TO REPORTS");
        JButton printButton = new JButton("PRINT STATEMENT");
        
        backButton.addActionListener(e -> { new ReportsPage(); dispose(); });
        printButton.addActionListener(e -> JOptionPane.showMessageDialog(this, "Print functionality would be implemented here!"));

        buttonPanel.add(backButton);
        buttonPanel.add(printButton);

        // Main content panel
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.add(accountInfoPanel, BorderLayout.NORTH);
        contentPanel.add(summaryPanel, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.PAGE_END);
        add(scrollPane, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.AFTER_LAST_LINE);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createSummaryCard(String title, String count, String amount) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        card.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 10));

        JPanel valuePanel = new JPanel(new GridLayout(2, 1));
        if (!count.isEmpty()) {
            JLabel countLabel = new JLabel(count, JLabel.CENTER);
            countLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            valuePanel.add(countLabel);
        }
        if (!amount.isEmpty()) {
            JLabel amountLabel = new JLabel(amount, JLabel.CENTER);
            amountLabel.setFont(new Font("Arial", Font.BOLD, 12));
            amountLabel.setForeground(new Color(63, 81, 181));
            valuePanel.add(amountLabel);
        }

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valuePanel, BorderLayout.CENTER);

        return card;
    }
}