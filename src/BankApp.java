import java.util.Scanner;

public class BankApp {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        BankService service = new BankService();
        User loggedInUser = null;

        while (true) {
            if (loggedInUser == null) {
                System.out.println("\n1. Register\n2. Login\n3. Exit");
                System.out.print("Choice: ");
                int choice = sc.nextInt();
                sc.nextLine();

                if (choice == 1) {
                    System.out.print("Username: ");
                    String u = sc.nextLine();
                    System.out.print("Password: ");
                    String p = sc.nextLine();
                    if (service.register(u, p)) {
                        System.out.println("✅ Registration successful!");
                    }
                } else if (choice == 2) {
                    System.out.print("Username: ");
                    String u = sc.nextLine();
                    System.out.print("Password: ");
                    String p = sc.nextLine();
                    loggedInUser = service.login(u, p);
                    if (loggedInUser == null) {
                        System.out.println("❌ Invalid login!");
                    } else {
                        System.out.println("✅ Welcome, " + loggedInUser.getUsername());
                    }
                } else {
                    break;
                }
            } else {
                System.out.println("\n1. Deposit\n2. Withdraw\n3. Check Balance\n4. View Transactions\n5. Logout");
                System.out.print("Choice: ");
                int choice = sc.nextInt();
                if (choice == 1) {
                    System.out.print("Amount: ");
                    double amt = sc.nextDouble();
                    service.deposit(loggedInUser, amt);
                } else if (choice == 2) {
                    System.out.print("Amount: ");
                    double amt = sc.nextDouble();
                    service.withdraw(loggedInUser, amt);
                } else if (choice == 3) {
                    service.checkBalance(loggedInUser);
                } else if (choice == 4) {
                    service.viewTransactions(loggedInUser);
                } else {
                    loggedInUser = null;
                }
            }
        }
        sc.close();
    }
}
