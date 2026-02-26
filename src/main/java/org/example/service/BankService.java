package org.example.service;

import org.example.entity.Account;
import org.example.entity.Transaction;
import org.example.enums.TransactionType;
import org.example.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.transaction.Transactional;
import java.util.List;

@Service
@Transactional
public class BankService {

    private final EntityManagerFactory emf;

    public BankService(EntityManagerFactory emf, TransactionRepository tr) {
        this.emf = emf;
        this.tr = tr;
    }

        TransactionRepository  tr  ;

    public void deposit(Long accountNumber, double amount) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();

        Account acc = em.find(Account.class, accountNumber);
        if (acc != null) {
            try {
                acc.setBalance(acc.getBalance() + amount);
            }catch (IllegalArgumentException e){
                System.out.println("deposit failed:"+e.getMessage());
                throw e;
            }

            Transaction transaction = new Transaction(amount, acc, TransactionType.DEPOSIT);
//            em.persist(tr);
            tr.save(transaction);
//            em.getTransaction().commit();
            System.out.println("Deposit successful!");
        } else {
            System.out.println("Account not found!");
            em.getTransaction().rollback();
        }

        em.close();
    }


    public void withDraw(Long accountNumber, double amount) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();

        Account acc = em.find(Account.class, accountNumber);
        if (acc != null) {
            if (acc.getBalance() >= amount) {
                acc.setBalance(acc.getBalance() - amount);


                Transaction tr = new Transaction(amount, acc, TransactionType.WITHDRAW);
                em.persist(tr);

                em.getTransaction().commit();
                System.out.println("Withdrawal successful!");
            } else {
                System.out.println("Insufficient balance!");
                em.getTransaction().rollback();
            }
        } else {
            System.out.println("Account not found!");
            em.getTransaction().rollback();
        }

        em.close();
    }

    public void transfer(Long fromAccNum, Long toAccNum, double amount) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();

        Account fromAcc = em.find(Account.class, fromAccNum);
        Account toAcc = em.find(Account.class, toAccNum);

        if (fromAcc != null && toAcc != null) {
            if (fromAcc.getBalance() >= amount) {
                fromAcc.setBalance(fromAcc.getBalance() - amount);
                toAcc.setBalance(toAcc.getBalance() + amount);


                Transaction tr1 = new Transaction(TransactionType.TRANSFERRED, fromAcc, fromAccNum, toAccNum, amount);
                em.persist(tr1);

                Transaction tr2 = new Transaction(TransactionType.RECEIVED, toAcc, fromAccNum, toAccNum, amount);
                em.persist(tr2);

                em.getTransaction().commit();
                System.out.println("Transfer successful!");
            } else {
                System.out.println("Insufficient balance!");
                em.getTransaction().rollback();
            }
        } else {
            System.out.println("One or both accounts not found!");
            em.getTransaction().rollback();
        }

        em.close();
    }


    public double balance(Long accountNumber) {
        EntityManager em = emf.createEntityManager();
        Account acc = em.find(Account.class, accountNumber);
        em.close();

        if (acc != null) {
            return acc.getBalance();
        } else {
            System.out.println("Account not found!");
            return 0;
        }
    }


    public List<Transaction> transactions(Account account) {
        EntityManager em = emf.createEntityManager();
        Account acc = em.find(Account.class, account.getAccountNumber());
        List<Transaction> transactions = null;

        if (acc != null) {
            transactions = acc.getTransactions();
        } else {
            System.out.println("Account not found!");
        }

        em.close();
        return transactions;
    }
}
