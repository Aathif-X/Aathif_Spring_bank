package org.example.entity;

import org.example.enums.AccountType;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long accountNumber;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    private AccountType type;

    private double balance;

    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL,fetch = FetchType.EAGER)
    private List<Transaction> transactions;

    public Account() {}

    public Account(User user, AccountType type) {
        this.user = user;
        this.type = type;
        this.balance = 0.0;
    }


    public Long getAccountNumber() { return accountNumber; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public AccountType getType() { return type; }
    public void setType(AccountType type) { this.type = type; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) {
        if(balance<0){throw new IllegalArgumentException("balance cannot be -ve ");}
        this.balance = balance; }
    public List<Transaction> getTransactions() { return transactions; }
    public void setTransactions(List<Transaction> transactions) { this.transactions = transactions; }

    @Override
    public String toString() {
        return "Account{" +
                "accountNumber=" + accountNumber +
                '}';
    }
}
