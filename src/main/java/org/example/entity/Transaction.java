package org.example.entity;

import org.example.enums.TransactionType;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double amount;

    @Enumerated(EnumType.STRING)
    private TransactionType type;

    private LocalDateTime time;

    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;

    private Long fromAccount;
    private Long toAccount;

    public Transaction() {
        this.time = LocalDateTime.now();
    }


    public Transaction(double amount, Account account, TransactionType type) {
        this.amount = amount;
        this.account = account;
        this.type = type;
        this.time = LocalDateTime.now();
    }

    public Transaction(TransactionType type, Account account, Long fromAccount, Long toAccount, double amount) {
        this.type = type;
        this.account = account;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.time = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }
    public LocalDateTime getTime() { return time; }
    public void setTime(LocalDateTime time) { this.time = time; }
    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }
    public Long getFromAccount() { return fromAccount; }
    public void setFromAccount(Long fromAccount) { this.fromAccount = fromAccount; }
    public Long getToAccount() { return toAccount; }
    public void setToAccount(Long toAccount) { this.toAccount = toAccount; }

    @Override
    public String toString() {
        return "Transaction{" +
                "amount=" + amount +
                ", type=" + type +
                ", time=" + time +
                ", account=" + account +
                ", fromAccount=" + fromAccount +
                ", toAccount=" + toAccount +
                '}';
    }
}
