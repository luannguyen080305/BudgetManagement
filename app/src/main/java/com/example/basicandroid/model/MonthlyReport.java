package com.example.basicandroid.model;

public class MonthlyReport {
    private int reportId;
    private int categoryId;
    private String period;
    private double budget;
    private double totalExpense;

    // --- SỬA ĐỔI BẮT ĐẦU TỪ ĐÂY ---

    private int userId; // <-- Thêm userId

    // Constructor đã được cập nhật
    public MonthlyReport(int reportId, int categoryId, String period,
                         double budget, double totalExpense, int userId) { // <-- Sửa tham số
        this.reportId = reportId;
        this.categoryId = categoryId;
        this.period = period;
        this.budget = budget;
        this.totalExpense = totalExpense;
        this.userId = userId; // <-- Đã thêm
    }

    // --- Getters and Setters ---

    public int getReportId() {
        return reportId;
    }

    public void setReportId(int reportId) {
        this.reportId = reportId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public double getBudget() {
        return budget;
    }

    public void setBudget(double budget) {
        this.budget = budget;
    }

    public double getTotalExpense() {
        return totalExpense;
    }

    public void setTotalExpense(double totalExpense) {
        this.totalExpense = totalExpense;
    }

    // Getter/Setter cho userId (mới)
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}