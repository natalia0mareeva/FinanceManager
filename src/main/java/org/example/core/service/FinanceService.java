package org.example.core.service;

import org.example.core.model.Transaction;
import org.example.core.model.User;
import java.util.List;

public class FinanceService {

    public void addIncome(User user, String category, double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Сумма должна быть больше 0");
        user.getWallet().addTransaction(new Transaction("INCOME", category, amount));
        System.out.println("Доход добавлен.");
    }

    public void addExpense(User user, String category, double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Сумма должна быть больше 0");
        user.getWallet().addTransaction(new Transaction("EXPENSE", category, amount));
        System.out.println("Расход добавлен.");

        Double budget = user.getWallet().getBudgets().get(category);
        if (budget != null) {
            double spent = user.getWallet().getCategoryExpense(category);
            if (spent > budget) {
                System.out.println("ВНИМАНИЕ: Вы превысили бюджет по категории '" + category + "'!");
            } else if (spent >= budget * 0.8) {
                System.out.println("ВНИМАНИЕ: Вы израсходовали 80% бюджета по категории '" + category + "'.");
            }
        }

        if (user.getWallet().getTotalExpense() > user.getWallet().getTotalIncome()) {
            System.out.println("КРИТИЧЕСКОЕ ОПОВЕЩЕНИЕ: Ваши расходы превысили доходы!");
        }
    }

    public void setBudget(User user, String category, double amount) {
        if (amount < 0) throw new IllegalArgumentException("Бюджет не может быть отрицательным");
        user.getWallet().setBudget(category, amount);
        System.out.println("Бюджет установлен.");
    }
}