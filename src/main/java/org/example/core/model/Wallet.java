package org.example.core.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Wallet {
    private final List<Transaction> transactions = new ArrayList<>();
    private final Map<String, Double> budgets = new HashMap<>();

    public void addTransaction(Transaction t) {
        transactions.add(t);
    }

    public void setBudget(String category, double amount) {
        budgets.put(category, amount);
    }

    public List<Transaction> getTransactions() { return transactions; }
    public Map<String, Double> getBudgets() { return budgets; }

    public double getTotalIncome() {
        return transactions.stream().filter(t -> t.getType().equals("INCOME")).mapToDouble(Transaction::getAmount).sum();
    }

    public double getTotalExpense() {
        return transactions.stream().filter(t -> t.getType().equals("EXPENSE")).mapToDouble(Transaction::getAmount).sum();
    }

    public double getCategoryExpense(String category) {
        return transactions.stream()
                .filter(t -> t.getType().equals("EXPENSE") && t.getCategory().equalsIgnoreCase(category))
                .mapToDouble(Transaction::getAmount).sum();
    }
}