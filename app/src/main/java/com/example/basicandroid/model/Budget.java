package com.example.basicandroid.model;

public class Budget {
    private int budgetId;
    private int userId;
    private int categoryId;
    private double monthlyBudget;
    private double remainingBudget;

    // Constructor
    public Budget(int budgetId, int userId, int categoryId, double monthlyBudget, double remainingBudget) {
        this.budgetId = budgetId;
        this.userId = userId;
        this.categoryId = categoryId;
        this.monthlyBudget = monthlyBudget;
        this.remainingBudget = remainingBudget;
    }

    // Getters and Setters
    public int getBudgetId() {
        return budgetId;
    }

    public void setBudgetId(int budgetId) {
        this.budgetId = budgetId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public double getMonthlyBudget() {
        return monthlyBudget;
    }

    public void setMonthlyBudget(double monthlyBudget) {
        this.monthlyBudget = monthlyBudget;
    }

    public double getRemainingBudget() {
        return remainingBudget;
    }

    public void setRemainingBudget(double remainingBudget) {
        this.remainingBudget = remainingBudget;
    }
}