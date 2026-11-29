package org.example;

import org.example.core.model.User;
import org.example.core.service.FinanceService;
import org.example.core.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FinanceTest {
    private UserService userService;
    private FinanceService financeService;
    private User testUser;

    @BeforeEach
    void setUp() {
        userService = new UserService();
        financeService = new FinanceService();
        userService.register("test", "123");
        testUser = userService.login("test", "123");
    }

    @Test
    void testRegistration() {
        assertTrue(userService.register("newuser", "pass"));
        assertFalse(userService.register("test", "pass")); // дубликат
    }

    @Test
    void testLoginSuccess() {
        assertNotNull(userService.login("test", "123"));
    }

    @Test
    void testLoginFail() {
        assertNull(userService.login("test", "wrong"));
        assertNull(userService.login("nonexistent", "123"));
    }

    @Test
    void testAddIncome() {
        financeService.addIncome(testUser, "Salary", 1000);
        assertEquals(1000, testUser.getWallet().getTotalIncome());
    }

    @Test
    void testAddExpense() {
        financeService.addExpense(testUser, "Food", 200);
        assertEquals(200, testUser.getWallet().getTotalExpense());
    }

    @Test
    void testMultipleTransactions() {
        financeService.addIncome(testUser, "Salary", 1000);
        financeService.addExpense(testUser, "Food", 300);
        financeService.addExpense(testUser, "Fun", 200);
        assertEquals(1000, testUser.getWallet().getTotalIncome());
        assertEquals(500, testUser.getWallet().getTotalExpense());
    }

    @Test
    void testCategoryExpense() {
        financeService.addExpense(testUser, "Food", 100);
        financeService.addExpense(testUser, "Food", 200);
        financeService.addExpense(testUser, "Fun", 50);
        assertEquals(300, testUser.getWallet().getCategoryExpense("Food"));
        assertEquals(50, testUser.getWallet().getCategoryExpense("Fun"));
        assertEquals(0, testUser.getWallet().getCategoryExpense("Unknown"));
    }

    @Test
    void testSetBudget() {
        financeService.setBudget(testUser, "Food", 1000);
        assertEquals(1000, testUser.getWallet().getBudgets().get("Food"));
    }

    @Test
    void testNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> financeService.addIncome(testUser, "Salary", -100));
        assertThrows(IllegalArgumentException.class, () -> financeService.addExpense(testUser, "Food", -50));
    }

    @Test
    void testWalletIndependence() {
        userService.register("user2", "pass");
        User user2 = userService.login("user2", "pass");
        financeService.addIncome(testUser, "Salary", 1000);
        financeService.addIncome(user2, "Salary", 2000);
        assertEquals(1000, testUser.getWallet().getTotalIncome());
        assertEquals(2000, user2.getWallet().getTotalIncome());
    }


    @Test
    void testZeroAmount() {
        assertThrows(IllegalArgumentException.class, () -> financeService.addIncome(testUser, "Salary", 0));
        assertThrows(IllegalArgumentException.class, () -> financeService.addExpense(testUser, "Food", 0));
    }

    @Test
    void testNegativeBudget() {
        assertThrows(IllegalArgumentException.class, () -> financeService.setBudget(testUser, "Food", -100));
    }

    @Test
    void testBudgetOverwrite() {
        financeService.setBudget(testUser, "Food", 1000);
        financeService.setBudget(testUser, "Food", 2000);
        assertEquals(2000, testUser.getWallet().getBudgets().get("Food"));
    }

    @Test
    void testEmptyWallet() {
        assertEquals(0, testUser.getWallet().getTotalIncome());
        assertEquals(0, testUser.getWallet().getTotalExpense());
        assertEquals(0, testUser.getWallet().getCategoryExpense("Food"));
    }

    @Test
    void testIncomeAndExpenseBalance() {
        financeService.addIncome(testUser, "Salary", 5000);
        financeService.addExpense(testUser, "Food", 2000);
        assertEquals(3000, testUser.getWallet().getTotalIncome() - testUser.getWallet().getTotalExpense());
    }

    @Test
    void testMultipleCategoriesBudget() {
        financeService.setBudget(testUser, "Food", 1000);
        financeService.setBudget(testUser, "Fun", 500);
        assertEquals(2, testUser.getWallet().getBudgets().size());
        assertEquals(1000, testUser.getWallet().getBudgets().get("Food"));
        assertEquals(500, testUser.getWallet().getBudgets().get("Fun"));
    }
}