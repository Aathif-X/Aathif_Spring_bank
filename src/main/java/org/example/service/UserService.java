package org.example.service;

import org.example.entity.Account;
import org.example.entity.User;
import org.example.enums.AccountType;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Scanner;

@Service
@Transactional
public class UserService {

    private final EntityManagerFactory emf;
    private Scanner sc = new Scanner(System.in);

    public UserService(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public User login() {
        System.out.print("Enter email: ");
        String email = sc.next();
        System.out.print("Enter password: ");
        String password = sc.next();

        EntityManager em = emf.createEntityManager();
        List<User> users = em.createQuery("SELECT u FROM User u WHERE u.email = :email AND u.password = :password", User.class)
                .setParameter("email", email)
                .setParameter("password", password)
                .getResultList();
        em.close();

        if (users.size() > 0) {
            System.out.println("Login successful!");
            return users.get(0);
        } else {
            System.out.println("Invalid credentials!");
            return null;
        }
    }

    public User signUp() {
        System.out.print("Enter name: ");
        String name = sc.next();
        System.out.print("Enter email: ");
        String email = sc.next();
        System.out.print("Enter password: ");
        String password = sc.next();

        User u = new User(name, email, password);

        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        em.persist(u);
        em.getTransaction().commit();
        em.close();

        System.out.println("User registered successfully!");
        return u;
    }

    public void afterSignup(User user) {
        System.out.println("Create an account:");
        System.out.println("1. Savings");
        System.out.println("2. Current");
        System.out.println("3. Loan");
        System.out.print("Choose account type: ");
        int choice = sc.nextInt();
        AccountType type = null;
        switch (choice) {
            case 1:
                type = AccountType.Savings;
                break;
            case 2:
                type = AccountType.Current;
                break;
            case 3:
                type = AccountType.Loan;
                break;
            default:
                type = AccountType.Savings;
                break;
        }

        Account acc = new Account(user, type);
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        em.persist(acc);
        em.getTransaction().commit();
        em.close();

        System.out.println("Account created successfully! Account number: " + acc.getAccountNumber());
    }

    public Account selectAccount(User user) {
        EntityManager em = emf.createEntityManager();
        List<Account> accounts = em.createQuery("SELECT a FROM Account a WHERE a.user = :user", Account.class)
                .setParameter("user", user)
                .getResultList();
        em.close();

        if (accounts.size() == 0) {
            System.out.println("No account found for this user!");
            return null;
        } else if (accounts.size() == 1) {
            return accounts.get(0);
        } else {
            System.out.println("Select account by number:");
            for (int i = 0; i < accounts.size(); i++) {
                System.out.println((i + 1) + ". " + accounts.get(i).getType() + " - " + accounts.get(i).getAccountNumber());
            }
            int sel = sc.nextInt();
            return accounts.get(sel - 1);
        }
    }

    public void forgetPassword() {
        System.out.print("Enter email: ");
        String email = sc.next();

        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        List<User> users = em.createQuery("SELECT u FROM User u WHERE u.email = :email", User.class)
                .setParameter("email", email)
                .getResultList();

        if (users.size() > 0) {
            User u = users.get(0);
            System.out.print("Enter new password: ");
            String pwd = sc.next();
            u.setPassword(pwd);
            em.getTransaction().commit();
            System.out.println("Password updated successfully!");
        } else {
            System.out.println("Email not found!");
            em.getTransaction().rollback();
        }
        em.close();
    }
}
