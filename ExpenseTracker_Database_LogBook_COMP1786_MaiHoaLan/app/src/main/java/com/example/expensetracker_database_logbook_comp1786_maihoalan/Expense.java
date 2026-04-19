package com.example.expensetracker_database_logbook_comp1786_maihoalan;

import java.util.UUID;

public class Expense {
    private String id;
    private String name;
    private double amount;
    private String date;
    private String category; // Add CATEGORY

    public Expense(String name, double amount, String date, String category) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.amount = amount;
        this.date = date;
        this.category = category;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}