
package Service;

import DAO.AccountDAO;
import DAO.TransactionDAO;
import Model.Account;
import Model.Transaction;
import Util.ConnectionManager;
import Util.EmailVerify;
import Util.NumberGenerator;
import Util.PasswordUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

public class BankService {

    private final AccountDAO accountDAO;
    private final Scanner scanner;
    private final TransactionDAO transactionDAO;

    public BankService(Scanner scanner, AccountDAO accountDAO,
                       TransactionDAO transactionDAO) {
        this.scanner = scanner;
        this.accountDAO = accountDAO;
        this.transactionDAO = transactionDAO;
    }

    public boolean registerAccount(String accountHolderName,
                                   String email, String password) {

        accountHolderName = accountHolderName.toUpperCase();
        email = email.toUpperCase();

        long id = NumberGenerator.generateIdNumber();
        int accountNumber = NumberGenerator.generateAccountNumber();

        if (accountDAO.createAccount(id, accountNumber,
                accountHolderName, email, password, 0.00)) {

            Account account = accountDAO.findAccountByNumber(accountNumber);

            if (account != null) {
                System.out.println("Congratulations, "
                        + account.getAccountHolderName()
                        + " registered successfully!");

                System.out.println("Account Number : "
                        + account.getAccountNumber()
                        + " Account Id : " + account.getId());

                return true;
            }
        }

        return false;
    }

    public boolean getAccount(int accountNumber) {
        Account account = accountDAO.findAccountByNumber(accountNumber);
        return account != null;
    }

    // ACCOUNT DETAILS
    public boolean getAccountDetails(int accountNumber) {

        Account account = accountDAO.findAccountByNumber(accountNumber);

        if (account == null) {
            System.out.println("Account details not found.");
            return false;
        }

        System.out.println("\n====================================");
        System.out.println("          ACCOUNT DETAILS");
        System.out.println("====================================");
        System.out.println("Account ID      : " + account.getId());
        System.out.println("Account Number  : " + account.getAccountNumber());
        System.out.println("Holder Name     : " + account.getAccountHolderName());
        System.out.println("Email           : " + account.getEmail());
        System.out.println("Balance         : Rs. " + account.getBalance());
        System.out.println("====================================");

        return true;
    }

    // CHECK BALANCE
    public double getBalance(int accountNumber) throws SQLException {

        String query = "SELECT balance FROM accounts WHERE account_number = ?";

        try (Connection connection = ConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getDouble("balance");
                }
            }
        }

        throw new SQLException("Account not found: " + accountNumber);
    }

    // WITHDRAW
    public boolean withdraw(Account account, double amount,
                            String password) throws SQLException {

        if (account == null || amount <= 0) {
            return false;
        }

        if (!accountDAO.isSufficient(account.getAccountNumber(), amount)) {
            System.out.println("Insufficient Bank Balance");
            return false;
        }

        double newAmount = account.getBalance() - amount;

        if (account.getPassword().equals(password)) {

            accountDAO.updateBalance(account.getAccountNumber(), newAmount);
            account.setBalance(newAmount);

            try (Connection connection = ConnectionManager.getConnection()) {
                transactionDAO.saveTransaction(
                        connection,
                        NumberGenerator.generateTransIdNumber(),
                        account.getId(),
                        "DEBIT",
                        amount,
                        "ATM WITHDRAW"
                );
            }

            return true;
        }

        return false;
    }

    // DEPOSIT
    public boolean deposit(Account account, double amount,
                           String password) throws SQLException {

        if (account == null || amount <= 0) {
            return false;
        }

        double newAmount = account.getBalance() + amount;

        if (account.getPassword().equals(password)) {

            accountDAO.updateBalance(account.getAccountNumber(), newAmount);
            account.setBalance(newAmount);

            try (Connection connection = ConnectionManager.getConnection()) {
                transactionDAO.saveTransaction(
                        connection,
                        NumberGenerator.generateTransIdNumber(),
                        account.getId(),
                        "CREDIT",
                        amount,
                        "ATM DEPOSIT"
                );
            }

            return true;
        }

        return false;
    }

    // MONEY TRANSFER
    public boolean transferMoney(int senderAccountNo,
                                 int receiverAccountNo, double amount) {

        Account senderAccount = accountDAO.findAccountByNumber(senderAccountNo);
        Account receiverAccount = accountDAO.findAccountByNumber(receiverAccountNo);

        if (senderAccount == null || receiverAccount == null) {
            System.out.println("Account not found.");
            return false;
        }

        if (senderAccountNo == receiverAccountNo) {
            System.out.println("Cannot transfer to the same account.");
            return false;
        }

        String debit = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
        String credit = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";

        try (Connection connection = ConnectionManager.getConnection();
             PreparedStatement sender = connection.prepareStatement(debit);
             PreparedStatement receiver = connection.prepareStatement(credit)) {

            connection.setAutoCommit(false);

            if (amount <= 0) {
                System.out.println("Enter Valid amount");
                connection.rollback();
                return false;
            }

            if (!accountDAO.isSufficient(senderAccountNo, amount)) {
                System.out.println("Insufficient Balance");
                connection.rollback();
                return false;
            }

            sender.setDouble(1, amount);
            sender.setInt(2, senderAccountNo);

            receiver.setDouble(1, amount);
            receiver.setInt(2, receiverAccountNo);

            int senderRows = sender.executeUpdate();
            int receiverRows = receiver.executeUpdate();

            if (senderRows == 1 && receiverRows == 1) {

                connection.commit();

                try (Connection transactionConnection =
                             ConnectionManager.getConnection()) {

                    transactionDAO.saveTransaction(
                            transactionConnection,
                            NumberGenerator.generateTransIdNumber(),
                            senderAccount.getId(),
                            "DEBIT",
                            amount,
                            "MONEY TRANSFER "
                                    + senderAccount.getAccountHolderName()
                                    + " TO "
                                    + receiverAccount.getAccountHolderName()
                    );

                    transactionDAO.saveTransaction(
                            transactionConnection,
                            NumberGenerator.generateTransIdNumber(),
                            receiverAccount.getId(),
                            "CREDIT",
                            amount,
                            "MONEY RECEIVES TO "
                                    + receiverAccount.getAccountHolderName()
                                    + " FROM "
                                    + senderAccount.getAccountHolderName()
                    );
                }

                System.out.println("Transaction is Successful");
                return true;

            } else {
                connection.rollback();
                System.out.println("Transaction failed");
            }

        } catch (SQLException e) {
            System.out.println("Transfer error:");
            e.printStackTrace();
        }

        return false;
    }

    public boolean updateAccountName(int accountNumber, String name) {

        name = name.toUpperCase();

        if (accountDAO.updateAccountName(accountNumber, name)) {
            System.out.println("Name changed successfully");
            return true;
        } else {
            System.out.println("Inputs error");
        }

        return false;
    }

    public boolean updateAccountEmail(int accountNumber,
                                      String email, String name) {

        email = email.toUpperCase();
        name = name.toUpperCase();

        if (accountDAO.updateAccountEmail(accountNumber, email, name)) {
            System.out.println("Email changed successfully");
            return true;
        } else {
            System.out.println("Inputs error");
        }

        return false;
    }

    // CLOSE ACCOUNT
    public boolean closeAccount(int accountNumber, String password) {

        Account account = accountDAO.findAccountByNumber(accountNumber);

        if (account != null
                && account.getAccountNumber() == accountNumber
                && PasswordUtil.checkPassword(password, account.getPassword())) {

            return accountDAO.deleteAccount(account.getAccountNumber());

        } else {
            System.out.println("Invalid Account Number or Password");
        }

        return false;
    }

    // RESET PASSWORD
    public boolean reSetPassword(int accountNumber,
                                 String password, String newPassword) {

        Account account = accountDAO.findAccountByNumber(accountNumber);

        if (account != null
                && PasswordUtil.checkPassword(password, account.getPassword())) {

            return accountDAO.reSetPassword(accountNumber, newPassword);
        }

        return false;
    }

    // FORGOT PASSWORD
    public boolean forgotPassword(int accountNumber, String email) {

        Account account = accountDAO.findAccountByNumber(accountNumber);

        if (account == null) {
            System.out.println("Account not found");
            return false;
        }

        email = email.toUpperCase();

        if (account.getEmail().equals(email)) {

            int opt = 0000;

            System.out.println("Enter OTP sent to " + account.getEmail());

            if (scanner.nextInt() == opt) {

                System.out.print("Enter New password : ");
                String newPassword = scanner.next();

                newPassword = PasswordUtil.hashPassword(newPassword);

                return accountDAO.reSetPassword(
                        account.getAccountNumber(), newPassword
                );
            }

        } else {
            System.out.println("No email found");
        }

        return false;
    }

    // LOGIN
    public boolean login(int accountNumber, String password) {

        try {
            Account account = accountDAO.findAccountByNumber(accountNumber);

            if (account == null) {
                System.out.println("Data not found");
                return false;
            }

            boolean passwd = PasswordUtil.checkPassword(
                    password, account.getPassword()
            );

            if (accountNumber == account.getAccountNumber()) {

                if (passwd) {
                    System.out.println(
                            account.getAccountHolderName()
                                    + ", Successfully Login"
                    );
                    return true;

                } else {
                    System.out.println("Invalid Password");
                    System.out.println("Forget Password ?\nPress 1 : Reset Password");

                    if (scanner.nextInt() == 1) {

                        System.out.println("Enter Account Number: ");
                        int accountNumb = scanner.nextInt();

                        System.out.println("Enter Email Id: ");
                        String email = scanner.next();

                        if (EmailVerify.Email_Verify(email)) {
                            if (forgotPassword(accountNumb, email)) {
                                System.out.println("Password Re-set successfully");
                            }
                            return false;
                        } else {
                            System.out.println("Invalid email entered");
                        }

                    } else {
                        System.out.println("Enter Valid choice");
                    }
                }

            } else {
                System.out.println("Invalid Account Number");
            }

        } catch (Exception e) {
            System.out.println("Login error:");
            e.printStackTrace();
        }

        return false;
    }

    // TRANSACTION HISTORY
    public boolean displayTransaction(int accountNumber) throws SQLException {

        Account account = accountDAO.findAccountByNumber(accountNumber);

        if (account == null) {
            System.out.println("Account not found.");
            return false;
        }

        try (Connection connection = ConnectionManager.getConnection()) {

            List<Transaction> transactionList =
                    transactionDAO.getTransactionsByAccount(
                            connection, account.getId()
                    );

            System.out.println("--------------------------------------------------------------------------------------------------------------");
            System.out.println("ID          TYPE          AMOUNT          DATE                  DESCRIPTION");
            System.out.println("--------------------------------------------------------------------------------------------------------------");

            if (transactionList.isEmpty()) {
                System.out.println("No transaction records found.");
                return false;
            }

            for (Transaction transaction : transactionList) {

                long id = transaction.getId();
                String type = transaction.getType();
                double amount = transaction.getAmount();
                String description = transaction.getDescription();
                LocalDateTime date = transaction.getCreatedAt();

                System.out.printf(
                        "%-10d %-12s %-15.2f %-22s %-50s%n",
                        id, type, amount, date, description
                );
            }

            System.out.println("--------------------------------------------------------------------------------------------------------------");

            return true;
        }
    }
}
