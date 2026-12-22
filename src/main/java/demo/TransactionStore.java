package demo;

import java.util.ArrayList;
import java.util.List;

public class TransactionStore {
    public record Transaction(int id, String description, double amount) {}

    private final List<Transaction> items = new ArrayList<>();

    public TransactionStore() {
        add("Coffee", 3.50);
        add("Salary", 2500);
    }

    public synchronized Transaction add(String description, double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        Transaction t = new Transaction(items.size() + 1, description, amount);
        items.add(t);
        return t;
    }

    public synchronized List<Transaction> all() {
        return List.copyOf(items);
    }
}