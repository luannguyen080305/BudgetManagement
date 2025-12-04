package com.example.basicandroid.model;

public class MonthlyCategoryReport {
    private String budgetMonth;
    private int categoryId;
    private String categoryName;
    private double totalAmount; // <-- SỬA 1: Đổi tên và kiểu dữ liệu

    public MonthlyCategoryReport(String budgetMonth, int categoryId, String categoryName, double totalAmount) { // <-- SỬA 2: Đổi kiểu
        this.budgetMonth = budgetMonth;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.totalAmount = totalAmount; // <-- SỬA 3
    }

    // --- Getters ---

    public String getBudgetMonth() {
        return budgetMonth;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public double getTotalAmount() { // <-- SỬA 4: Đổi tên Getter
        return totalAmount;
    }
}