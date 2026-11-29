package org.example.core.model;

public class User {
    private final String username;
    private final String password;
    private final Wallet wallet;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.wallet = new Wallet();
    }

    public String getUsername() { return username; }
    public boolean checkPassword(String pass) { return this.password.equals(pass); }
    public Wallet getWallet() { return wallet; }
}