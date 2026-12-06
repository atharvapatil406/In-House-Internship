import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Pattern;

public class BankApp {

    private static final Scanner scanner = new Scanner(System.in);
    private static final AccountDAO accountDAO = new AccountDAO();
    private static final TransactionDAO transactionDAO = new TransactionDAO();
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt("Enter your choice (1-10): ");

            switch (choice) {
                case 1:
                    handleCreateAccount();
                    break;
                case 2:
                    handleDeposit();
                    break;
                case 3:
                    handleWithdraw();
                    break;
                case 4:
                    handleFundTransfer();
                    break;
                case 5:
                    handleViewAccountDetails();
                    break;
                case 6:
                    handleViewAllAccounts();
                    break;
                case 7:
                    handleMiniStatement();
                    break;
                case 8:
                    handleBatchCreateAccounts();
                    break;
                case 9:
                    handleUpdateBalanceViaResultSet();
                    break;
                case 10:
                    running = false;
                    System.out.println("\nThank you for using Bank Account Management System. Goodbye!");
                    break;
                default:
                    System.out.println("\n[Error] Invalid option! Please choose between 1 and 10.\n");
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("===== Bank Account Management System =====");
        System.out.println("1. Create New Account");
        System.out.println("2. Deposit Money");
        System.out.println("3. Withdraw Money");
        System.out.println("4. Fund Transfer");
        System.out.println("5. View Account Details");
        System.out.println("6. View All Accounts");
        System.out.println("7. Mini Statement");
        System.out.println("8. Batch Create Accounts");
        System.out.println("9. Update Balance via Updatable ResultSet (Bonus)");
        System.out.println("10. Exit");
        System.out.println("==========================================");
    }

    private static void handleCreateAccount() {
        System.out.println("\n--- Create New Bank Account ---");
        String holder = readNonEmptyString("Account Holder Name: ");
        String email = readValidEmail("Email Address: ");
        String type = readAccountType("Account Type (Savings / Current): ");
        BigDecimal initialDeposit = readNonNegativeAmount("Initial Deposit Amount: ");
        Date createdDate = Date.valueOf(LocalDate.now());

        Account newAcc = new Account(holder, email, initialDeposit, type, createdDate);
        try {
            int generatedId = accountDAO.createAccount(newAcc);
            if (generatedId != -1) {
                System.out.println("[Success] Account created! Assigned Account ID: " + generatedId + "\n");
            } else {
                System.out.println("[Failed] Could not create account.\n");
            }
        } catch (SQLException e) {
            printSQLException(e);
        }
    }

    private static void handleDeposit() {
        System.out.println("\n--- Deposit Money ---");
        int accountId = readPositiveInt("Enter Account ID: ");
        BigDecimal amount = readPositiveAmount("Enter Deposit Amount: ");

        try {
            BigDecimal newBalance = accountDAO.deposit(accountId, amount);
            if (newBalance != null) {
                System.out.println("[Success] Deposited " + amount + " into Account #" + accountId +
                                   ". New Balance: " + newBalance + "\n");
            } else {
                System.out.println("[Error] Account ID " + accountId + " not found.\n");
            }
        } catch (SQLException e) {
            printSQLException(e);
        }
    }

    private static void handleWithdraw() {
        System.out.println("\n--- Withdraw Money ---");
        int accountId = readPositiveInt("Enter Account ID: ");
        BigDecimal amount = readPositiveAmount("Enter Withdrawal Amount: ");

        try {
            BigDecimal newBalance = accountDAO.withdraw(accountId, amount);
            if (newBalance != null) {
                System.out.println("[Success] Withdrew " + amount + " from Account #" + accountId +
                                   ". Remaining Balance: " + newBalance + "\n");
            } else {
                System.out.println("[Error] Account ID " + accountId + " not found.\n");
            }
        } catch (InsufficientBalanceException e) {
            System.out.println("\n[Business Exception] " + e.getMessage() + "\n");
        } catch (SQLException e) {
            printSQLException(e);
        }
    }

    private static void handleFundTransfer() {
        System.out.println("\n--- Atomic Fund Transfer ---");
        int fromId = readPositiveInt("Enter Sender Account ID: ");
        int toId = readPositiveInt("Enter Receiver Account ID: ");

        if (fromId == toId) {
            System.out.println("[Validation Error] Sender and Receiver Account IDs cannot be the same.\n");
            return;
        }

        BigDecimal amount = readPositiveAmount("Enter Transfer Amount: ");

        try {
            accountDAO.transferFunds(fromId, toId, amount);
            System.out.println("[Success] Transferred " + amount + " from Account #" + fromId +
                               " to Account #" + toId + " atomically!\n");
        } catch (InsufficientBalanceException e) {
            System.out.println("\n[Business Exception - Transaction Rolled Back] " + e.getMessage() + "\n");
        } catch (SQLException e) {
            System.out.println("\n[Database Error - Transaction Rolled Back]");
            printSQLException(e);
        }
    }

    private static void handleViewAccountDetails() {
        System.out.println("\n--- View Account Details ---");
        int accountId = readPositiveInt("Enter Account ID: ");

        try {
            Account acc = accountDAO.getAccountById(accountId);
            if (acc != null) {
                System.out.println("\n------------------------------------------");
                System.out.println("Account ID     : " + acc.getAccountId());
                System.out.println("Account Holder : " + acc.getAccountHolder());
                System.out.println("Email          : " + acc.getEmail());
                System.out.println("Account Type   : " + acc.getAccountType());
                System.out.println("Current Balance: " + acc.getBalance());
                System.out.println("Created Date   : " + acc.getCreatedDate());
                System.out.println("------------------------------------------\n");
            } else {
                System.out.println("[Error] No account found with ID: " + accountId + "\n");
            }
        } catch (SQLException e) {
            printSQLException(e);
        }
    }

    private static void handleViewAllAccounts() {
        System.out.println("\n--- All Bank Accounts (Dynamic ResultSetMetaData Headers) ---");
        try {
            accountDAO.displayAllAccountsWithMetadata();
        } catch (SQLException e) {
            printSQLException(e);
        }
    }

    private static void handleMiniStatement() {
        System.out.println("\n--- Mini Statement (Last 5 Transactions) ---");
        int accountId = readPositiveInt("Enter Account ID: ");

        try {
            Account acc = accountDAO.getAccountById(accountId);
            if (acc == null) {
                System.out.println("[Error] Account ID " + accountId + " does not exist.\n");
                return;
            }
            System.out.println("Account Holder: " + acc.getAccountHolder() + " | Current Balance: " + acc.getBalance());
            transactionDAO.printMiniStatement(accountId);
        } catch (SQLException e) {
            printSQLException(e);
        }
    }

    private static void handleBatchCreateAccounts() {
        System.out.println("\n--- Batch Account Creation ---");
        int count = readPositiveInt("How many accounts do you want to create in this batch? ");

        List<Account> batchList = new ArrayList<>();
        Date today = Date.valueOf(LocalDate.now());

        for (int i = 1; i <= count; i++) {
            System.out.println("\nEntering details for Account #" + i + ":");
            String holder = readNonEmptyString("  Account Holder Name: ");
            String email = readValidEmail("  Email Address: ");
            String type = readAccountType("  Account Type (Savings / Current): ");
            BigDecimal balance = readNonNegativeAmount("  Initial Deposit: ");
            batchList.add(new Account(holder, email, balance, type, today));
        }

        try {
            int[] results = accountDAO.createAccountsBatch(batchList);
            System.out.println("\n[Success] Batch execution completed! Created " + results.length + " account(s).\n");
        } catch (SQLException e) {
            System.out.println("\n[Batch Error - Rolled Back]");
            printSQLException(e);
        }
    }

    private static void handleUpdateBalanceViaResultSet() {
        System.out.println("\n--- Update Balance via Updatable ResultSet ---");
        int accountId = readPositiveInt("Enter Account ID to update: ");
        BigDecimal newBalance = readNonNegativeAmount("Enter New Balance: ");

        try {
            boolean updated = accountDAO.updateBalanceViaUpdatableResultSet(accountId, newBalance);
            if (updated) {
                System.out.println("[Success] Account #" + accountId + " balance updated to " +
                                   newBalance + " directly via Updatable ResultSet!\n");
            } else {
                System.out.println("[Error] Account ID " + accountId + " not found.\n");
            }
        } catch (SQLException e) {
            printSQLException(e);
        }
    }

    private static void printSQLException(SQLException e) {
        System.out.println("\n--- SQLException Details ---");
        while (e != null) {
            System.out.println("Error Code : " + e.getErrorCode());
            System.out.println("SQL State  : " + e.getSQLState());
            System.out.println("Message    : " + e.getMessage());
            e = e.getNextException();
        }
        System.out.println("----------------------------\n");
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("[Validation Error] Please enter a valid integer.");
            }
        }
    }

    private static int readPositiveInt(String prompt) {
        while (true) {
            int val = readInt(prompt);
            if (val > 0) {
                return val;
            }
            System.out.println("[Validation Error] Value must be greater than 0.");
        }
    }

    private static BigDecimal readPositiveAmount(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                BigDecimal val = new BigDecimal(input).setScale(2, RoundingMode.HALF_UP);
                if (val.compareTo(BigDecimal.ZERO) > 0) {
                    return val;
                }
                System.out.println("[Validation Error] Amount must be greater than 0.00.");
            } catch (NumberFormatException | ArithmeticException e) {
                System.out.println("[Validation Error] Please enter a valid decimal amount (e.g., 1500.50).");
            }
        }
    }

    private static BigDecimal readNonNegativeAmount(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                BigDecimal val = new BigDecimal(input).setScale(2, RoundingMode.HALF_UP);
                if (val.compareTo(BigDecimal.ZERO) >= 0) {
                    return val;
                }
                System.out.println("[Validation Error] Amount cannot be negative.");
            } catch (NumberFormatException | ArithmeticException e) {
                System.out.println("[Validation Error] Please enter a valid decimal amount (e.g., 5000.00).");
            }
        }
    }

    private static String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("[Validation Error] Field cannot be empty.");
        }
    }

    private static String readValidEmail(String prompt) {
        while (true) {
            System.out.print(prompt);
            String email = scanner.nextLine().trim();
            if (EMAIL_PATTERN.matcher(email).matches()) {
                return email;
            }
            System.out.println("[Validation Error] Invalid email format (e.g., user@bank.com).");
        }
    }

    private static String readAccountType(String prompt) {
        while (true) {
            System.out.print(prompt);
            String type = scanner.nextLine().trim();
            if (type.equalsIgnoreCase("Savings")) {
                return "Savings";
            } else if (type.equalsIgnoreCase("Current")) {
                return "Current";
            }
            System.out.println("[Validation Error] Account type must be 'Savings' or 'Current'.");
        }
    }
}
