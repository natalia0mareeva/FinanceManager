package org.example.infra.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.example.core.model.Transaction;
import org.example.core.model.Wallet;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

public class FileStorage {
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public static void saveWallet(String username, Wallet wallet) {
        try {
            String json = gson.toJson(wallet);
            Files.writeString(Paths.get(username + "_wallet.json"), json);
        } catch (IOException e) {
            System.out.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    public static Wallet loadWallet(String username) {
        File file = new File(username + "_wallet.json");
        if (!file.exists()) return new Wallet();

        try {
            String content = Files.readString(file.toPath());
            return gson.fromJson(content, Wallet.class);
        } catch (Exception e) {
            System.out.println("Ошибка загрузки: " + e.getMessage());
            return new Wallet();
        }
    }

    public static void exportToCsv(String username, Wallet wallet) {
        try (PrintWriter writer = new PrintWriter(username + "_report.csv")) {
            writer.println("Type,Category,Amount,Date");
            for (Transaction t : wallet.getTransactions()) {
                writer.printf("%s,%s,%.2f,%s%n", t.getType(), t.getCategory(), t.getAmount(), t.getDate());
            }
            System.out.println("Отчет экспортирован в " + username + "_report.csv");
        } catch (FileNotFoundException e) {
            System.out.println("Ошибка экспорта: " + e.getMessage());
        }
    }
}