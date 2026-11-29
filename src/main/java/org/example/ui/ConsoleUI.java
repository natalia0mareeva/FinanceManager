package org.example.ui;

import org.example.core.model.Transaction;
import org.example.core.model.User;
import org.example.core.model.Wallet;
import org.example.core.service.FinanceService;
import org.example.core.service.UserService;
import org.example.infra.storage.FileStorage;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConsoleUI {
    private final UserService userService = new UserService();
    private final FinanceService financeService = new FinanceService();
    private final Scanner scanner = new Scanner(System.in);
    private User currentUser = null;

    public void start() {
        System.out.println("Добро пожаловать в Finance Manager");
        while (true) {
            if (currentUser == null) {
                showAuthMenu();
            } else {
                showMainMenu();
            }
        }
    }

    private void showAuthMenu() {
        System.out.println("\n1. Войти");
        System.out.println("2. Зарегистрироваться");
        System.out.println("0. Выход");
        System.out.print("Выбор: ");
        String choice = scanner.nextLine();

        switch (choice) {
            case "1" -> login();
            case "2" -> register();
            case "0" -> {
                System.out.println("Выход из программы...");
                System.exit(0);
            }
            default -> System.out.println("Неверная команда.");
        }
    }

    private void login() {
        System.out.print("Логин: ");
        String login = scanner.nextLine();
        System.out.print("Пароль: ");
        String pass = scanner.nextLine();
        currentUser = userService.login(login, pass);
        if (currentUser != null) {
            System.out.println("Успешный вход. Загружаем данные...");
            Wallet loadedWallet = FileStorage.loadWallet(login);
            System.out.println("Баланс загружен: Доходы = " + loadedWallet.getTotalIncome() + ", Расходы = " + loadedWallet.getTotalExpense());
        } else {
            System.out.println("Неверный логин или пароль.");
        }
    }

    private void register() {
        System.out.print("Придумайте логин: ");
        String login = scanner.nextLine();
        System.out.print("Придумайте пароль: ");
        String pass = scanner.nextLine();
        if (userService.register(login, pass)) {
            System.out.println("Регистрация успешна.");
        } else {
            System.out.println("Пользователь с таким логином уже существует.");
        }
    }

    private void showMainMenu() {
        System.out.println("\n Меню (" + currentUser.getUsername() + ") ");
        System.out.println("1. Добавить доход");
        System.out.println("2. Добавить расход");
        System.out.println("3. Установить бюджет на категорию");
        System.out.println("4. Показать статистику");
        System.out.println("5. Экспорт отчета в CSV");
        System.out.println("6. Выйти из аккаунта");
        System.out.println("0. Завершить программу");
        System.out.print("Выбор: ");
        String choice = scanner.nextLine();

        try {
            switch (choice) {
                case "1" -> addIncome();
                case "2" -> addExpense();
                case "3" -> setBudget();
                case "4" -> showStats();
                case "5" -> FileStorage.exportToCsv(currentUser.getUsername(), currentUser.getWallet());
                case "6" -> {
                    FileStorage.saveWallet(currentUser.getUsername(), currentUser.getWallet());
                    System.out.println("Данные сохранены. До свидания!");
                    currentUser = null;
                }
                case "0" -> {
                    FileStorage.saveWallet(currentUser.getUsername(), currentUser.getWallet());
                    System.out.println("Данные сохранены. Завершение работы.");
                    System.exit(0);
                }
                default -> System.out.println("Неверная команда.");
            }
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void addIncome() {
        System.out.print("Категория дохода (например, Зарплата): ");
        String cat = scanner.nextLine();
        System.out.print("Сумма: ");
        double amount = Double.parseDouble(scanner.nextLine());
        financeService.addIncome(currentUser, cat, amount);
    }

    private void addExpense() {
        System.out.print("Категория расхода (например, Еда): ");
        String cat = scanner.nextLine();
        System.out.print("Сумма: ");
        double amount = Double.parseDouble(scanner.nextLine());
        financeService.addExpense(currentUser, cat, amount);
    }

    private void setBudget() {
        System.out.print("Категория: ");
        String cat = scanner.nextLine();
        System.out.print("Лимит бюджета: ");
        double amount = Double.parseDouble(scanner.nextLine());
        financeService.setBudget(currentUser, cat, amount);
    }

    private void showStats() {
        Wallet w = currentUser.getWallet();
        System.out.println("\n СТАТИСТИКА ");
        System.out.printf("Общий доход: %.2f%n", w.getTotalIncome());
        System.out.printf("Общие расходы: %.2f%n", w.getTotalExpense());

        System.out.println("\nРасходы по категориям:");
        Map<String, Double> budgets = w.getBudgets();
        for (Map.Entry<String, Double> entry : budgets.entrySet()) {
            String cat = entry.getKey();
            double limit = entry.getValue();
            double spent = w.getCategoryExpense(cat);
            double remaining = limit - spent;
            System.out.printf("- %s: Бюджет %.2f, Потрачено %.2f, Осталось: %.2f%n", cat, limit, spent, remaining);
        }
    }
}