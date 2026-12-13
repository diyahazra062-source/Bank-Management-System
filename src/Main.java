
import java.util.Scanner;
import DAO.AccountDAO;
import DAO.TransactionDAO;
import Dashboard.Dashboard;
import Service.BankService;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        TransactionDAO transactionDAO = new TransactionDAO();
        AccountDAO accountDAO = new AccountDAO();

        BankService bankService = new BankService(
            scanner, accountDAO, transactionDAO
        );

        Dashboard dashboard = new Dashboard(
            bankService, scanner, accountDAO, transactionDAO
        );

        try {
            while (true) {
                System.out.println(
                    "Press 1 : Login\n" +
                    "Press 2 : Create Account\n" +
                    "Press 3 : Logout"
                );

                int choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice) {
                    case 1:
                        if (dashboard.login()) {
                            dashboard.showMenu();
                        }
                        break;

                    case 2:
                        if (!dashboard.createAccount()) {
                            System.out.println("Invalid email entered");
                        }
                        break;

                    case 3:
                        System.out.println("Exiting...");
                        scanner.close();
                        return;

                    default:
                        System.out.println("Enter valid choice");
                }
            }
        } catch (Exception e) {
            System.out.println("Oops! Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
