package com.example.basicandroid.model;

// Model để chứa kết quả JOIN (Tên Category + Ngân sách Cá nhân)
public class CategoryWithBudget {
    private int categoryId;
    private String name;
    private double monthlyBudget;
    private double remainingBudget;

    public CategoryWithBudget(int categoryId, String name, double monthlyBudget, double remainingBudget) {
        this.categoryId = categoryId;
        this.name = name;
        this.monthlyBudget = monthlyBudget;
        this.remainingBudget = remainingBudget;
    }

    // Getters
    public int getCategoryId() { return categoryId; }
    public String getName() { return name; }
    public double getMonthlyBudget() { return monthlyBudget; }
    public double getRemainingBudget() { return remainingBudget; }
}