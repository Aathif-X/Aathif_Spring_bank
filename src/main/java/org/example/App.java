package org.example;

import org.example.entity.Account;
import org.example.entity.User;
import org.example.service.BankService;
import org.example.service.UserService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.List;
import java.util.Scanner;

public class App {

    private static Scanner sc = new Scanner(System.in);
    private static BankService bankService;
    private static UserService userService;

    public static void main(String[] args) {


        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext("config", "org.example.service");

        bankService = context.getBean(BankService.class);
        userService = context.getBean(UserService.class);

        while (true) {
            System.out.println("Welcome to My_Bank");
            System.out.println("1. Login");
            System.out.println("2. SignUp / Register");
            System.out.println("3. Forget password");
            System.out.println("4. Exit");
            System.out.print("Choose any option: ");

            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    loginMenu();
                    break;
                case 2:
                    User u = userService.signUp();
                    userService.afterSignup(u);
                    break;
                case 3:
                    userService.forgetPassword();
                    break;
                case 4:
                    System.out.println("Thank you!");
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid choice");
            }
        }
    }

    private static void loginMenu() {
        User user = userService.login();
        if (user == null) {
            return;
        }
        Account account = userService.selectAccount(user);
        if (account == null) {
            return;
        }

        while (true) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Transfer");
            System.out.println("4. Balance");
            System.out.println("5. Transaction History");
            System.out.println("6. Logout");
            System.out.print("Choose an option: ");

            int sel = sc.nextInt();
            switch (sel) {
                case 1:
                    System.out.print("Enter amount: ");
                    double depAmount = sc.nextDouble();
                    bankService.deposit(account.getAccountNumber(), depAmount);
                    System.out.println("Successfully deposited!");
                    break;
                case 2:
                    System.out.print("Enter amount: ");
                    double witAmount = sc.nextDouble();
                    bankService.withDraw(account.getAccountNumber(), witAmount);
                    break;
                case 3:
                    System.out.print("Enter receiver account number: ");
                    long toAcc = sc.nextLong();
                    System.out.print("Enter amount: ");
                    double trAmount = sc.nextDouble();
                    bankService.transfer(account.getAccountNumber(), toAcc, trAmount);
                    break;
                case 4:
                    double balance = bankService.balance(account.getAccountNumber());
                    System.out.println("Balance: Rs." + balance);
                    break;
                case 5:
                    List transactions = bankService.transactions(account);
                    for (int i = 0; i < transactions.size(); i++) {
                        System.out.println(transactions.get(i));
                    }
                    break;
                case 6:
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid choice");
            }
        }
    }
}
