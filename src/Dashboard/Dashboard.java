
package Dashboard;

import DAO.AccountDAO;
import DAO.TransactionDAO;
import Model.Account;
import Service.BankService;
import Util.EmailVerify;
import Util.PasswordUtil;

import java.sql.SQLException;
import java.util.Scanner;

public class Dashboard {

    private final BankService bankService;
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;
    private Account account;
    private final Scanner scanner;

    public Dashboard(BankService bankService, Scanner scanner,
                     AccountDAO accountDAO, TransactionDAO transactionDAO) {

        this.bankService = bankService;
        this.scanner = scanner;
        this.accountDAO = accountDAO;
        this.transactionDAO = transactionDAO;
    }

    public boolean login() {

        System.out.print("Enter Account Number : ");
        int loginAccountNumber = scanner.nextInt();

        System.out.print("Enter Password : ");
        String loginPassword = scanner.next();

        if (bankService.login(loginAccountNumber, loginPassword)) {

            this.account = accountDAO.findAccountByNumber(loginAccountNumber);

            if (this.account == null) {
                System.out.println("Account details could not be loaded.");
                return false;
            }

            return true;
        }

        return false;
    }

    public boolean createAccount() {

        System.out.println("\n========================================");
        System.out.println("          CREATE NEW ACCOUNT");
        System.out.println("========================================");

        scanner.nextLine();

        System.out.print("Enter Account Holder Name : ");
        String createAccountHolderName = scanner.nextLine();

        System.out.print("Enter Email : ");
        String createEmail = scanner.nextLine();

        if (EmailVerify.Email_Verify(createEmail)) {

            System.out.print("Create Password : ");
            String createPassword = scanner.nextLine();

            System.out.println("========================================");

            return bankService.registerAccount(
                createAccountHolderName,
                createEmail,
                createPassword
            );

        } else {

            System.out.println("Invalid email entered");
            return false;
        }
    }

    public void withdraw() {

        System.out.println("\n========================================");
        System.out.println("          WITHDRAW");
        System.out.println("========================================");

        System.out.print("Enter amount: ");
        double amount = scanner.nextDouble();

        if (amount > 0) {

            try {

                if (bankService.withdraw(account, amount, account.getPassword())) {
                    System.out.println("Withdraw " + amount + " successfully");
                } else {
                    System.out.println("Withdraw failed");
                }

            } catch (Exception e) {
                System.out.println("Withdrawal error:");
                e.printStackTrace();
            }

        } else {
            System.out.println("Enter a valid amount");
        }
    }

    public void deposit() {

        System.out.println("\n========================================");
        System.out.println("          DEPOSIT");
        System.out.println("========================================");

        System.out.print("Enter amount: ");
        double amount = scanner.nextDouble();

        if (amount > 0) {

            try {

                if (bankService.deposit(account, amount, account.getPassword())) {
                    System.out.println("Deposit " + amount + " successfully");
                } else {
                    System.out.println("Deposit failed");
                }

            } catch (Exception e) {
                System.out.println("Deposit error:");
                e.printStackTrace();
            }

        } else {
            System.out.println("Enter a valid amount");
        }
    }

    // CHECK BALANCE
    public void showBalance() {

        System.out.println("\nCHECK BALANCE METHOD CALLED");

        try {

            if (account == null) {
                System.out.println("Account is not loaded.");
                return;
            }

            System.out.println("\n========================================");
            System.out.println("          BALANCE");
            System.out.println("========================================");

            System.out.println("Account Number: " + account.getAccountNumber());

            double balance = bankService.getBalance(
                account.getAccountNumber()
            );

            System.out.println("Available Balance: Rs. " + balance);

            System.out.println("BALANCE METHOD COMPLETED");

        } catch (Exception e) {

            System.out.println("Error while checking balance:");
            e.printStackTrace();
        }
    }

    // CLOSE ACCOUNT
    public void closeAccount() {

        System.out.println("\n========================================");
        System.out.println("          CLOSE ACCOUNT");
        System.out.println("========================================");

        System.out.print("Verified Account Number: ");
        int accountNo = scanner.nextInt();

        System.out.print("Verified Password: ");
        String passwd = scanner.next();

        if (accountNo != account.getAccountNumber()) {
            System.out.println("Account number does not match.");
            return;
        }

        if (bankService.closeAccount(accountNo, passwd)) {

            System.out.println("Account Closed Successfully");
            account = null;

        } else {

            System.out.println("Account could not be closed.");
        }
    }

    // CHANGE PASSWORD
    public void changePassword() {

        System.out.println("\n========================================");
        System.out.println("          CHANGE PASSWORD");
        System.out.println("========================================");

        System.out.print("Enter Old Password: ");
        String oldPassword = scanner.next();

        if (!PasswordUtil.checkPassword(oldPassword, account.getPassword())) {

            System.out.println("Incorrect Old Password");
            return;
        }

        System.out.print("Enter New Password: ");
        String newPassword = scanner.next();

        System.out.print("Enter Confirm Password: ");
        String confirmPassword = scanner.next();

        if (!newPassword.equals(confirmPassword)) {

            System.out.println("Passwords do not match.");
            return;
        }

        String setPasswd = PasswordUtil.hashPassword(newPassword);

        if (bankService.reSetPassword(
                account.getAccountNumber(),
                oldPassword,
                setPasswd)) {

            account.setPassword(setPasswd);
            System.out.println("Password Changed Successfully");

        } else {

            System.out.println("Password Not Changed");
        }
    }

    // TRANSFER MONEY
    public void transferMoney() {

        System.out.println("\n========================================");
        System.out.println("          TRANSFER MONEY");
        System.out.println("========================================");

        System.out.print("Receiver Account Number: ");
        int receiverAccountNo = scanner.nextInt();

        Account receiverAccount =
            accountDAO.findAccountByNumber(receiverAccountNo);

        if (receiverAccount == null) {

            System.out.println("Account not found");
            return;
        }

        System.out.println("\n====================================");
        System.out.println("          ACCOUNT DETAILS");
        System.out.println("====================================");

        System.out.println("Account ID      : " + receiverAccount.getId());
        System.out.println("Account Number  : " + receiverAccount.getAccountNumber());
        System.out.println("Holder Name     : " + receiverAccount.getAccountHolderName());

        System.out.println("====================================");

        System.out.print("Confirm Account (Y/N): ");

        if (scanner.next().equalsIgnoreCase("Y")) {

            System.out.print("Enter amount: ");
            double amount = scanner.nextDouble();

            if (bankService.transferMoney(
                    account.getAccountNumber(),
                    receiverAccountNo,
                    amount)) {

                account.setBalance(account.getBalance() - amount);
            }
        }
    }

    // ACCOUNT DETAILS
    public void accountDetails() {

        System.out.println("\nACCOUNT DETAILS METHOD CALLED");

        if (bankService.getAccountDetails(account.getAccountNumber())) {
            System.out.println();
        } else {
            System.out.println("Details not fetched");
        }
    }

    // TRANSACTION HISTORY
    public void transactionHistory() {

        try {

            if (bankService.displayTransaction(account.getAccountNumber())) {
                System.out.println("Transactions fetched till today's date");
            } else {
                System.out.println("Cannot fetch Transaction details");
            }

        } catch (SQLException e) {

            System.out.println("Transaction history error:");
            e.printStackTrace();
        }
    }

    // MAIN DASHBOARD MENU
    public void showMenu() {

        if (account == null) {
            System.out.println("No account is currently logged in.");
            return;
        }

        while (true) {

            System.out.println("\n========================================");
            System.out.println("          BANK MANAGEMENT");
            System.out.println("========================================");

            System.out.println("Welcome, " + account.getAccountHolderName());
            System.out.println("Account No: " + account.getAccountNumber());

            System.out.println("----------------------------------------");

            System.out.println("1. Check Balance");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Close Account");
            System.out.println("5. Transaction History");
            System.out.println("6. Account Details");
            System.out.println("7. Change Password");
            System.out.println("8. Transfer Money");
            System.out.println("9. Logout");

            System.out.println("========================================");

            System.out.print("Enter your choice: ");

            int choice;

            try {
                choice = scanner.nextInt();
            } catch (Exception e) {
                System.out.println("Please enter a valid numeric choice.");
                scanner.nextLine();
                continue;
            }

            // DEBUG MESSAGE
            System.out.println("DEBUG: You entered option = " + choice);

            switch (choice) {

                case 1:
                        System.out.println("Opening Check Balance...");
                        showBalance();
                        break;

                case 2:
                    deposit();
                    break;

                case 3:
                    withdraw();
                    break;

                case 4:
                    closeAccount();

                    if (account == null) {
                        return;
                    }
                    break;

                case 5:
                    System.out.println("TRANSACTION HISTORY SELECTED");
                    transactionHistory();
                    break;

                case 6:  System.out.println("ACCOUNT DETAILS SELECTED");
                    accountDetails();
                    break;

                case 7:
                    changePassword();
                    break;

                case 8:
                    transferMoney();
                    break;

                case 9:
                    System.out.println("Logged out successfully.");
                    return;

                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }
}
