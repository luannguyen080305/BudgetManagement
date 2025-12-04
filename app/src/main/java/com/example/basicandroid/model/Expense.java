package com.example.basicandroid.model;

public class Expense {
    private int expenseId;
    private String description;
    private double amount;
    private String date;
    private String startDate;
    private String endDate;
    private int categoryId;

    // --- SỬA ĐỔI BẮT ĐẦU TỪ ĐÂY ---

    private boolean isRecurring; // <-- Đổi từ int sang boolean
    private int userId;          // <-- Thêm userId

    // Constructor đã được cập nhật
    public Expense(int expenseId, String description, double amount, String date,
                   String startDate, String endDate, int categoryId,
                   boolean isRecurring, int userId) { // <-- Sửa tham số
        this.expenseId = expenseId;
        this.description = description;
        this.amount = amount;
        this.date = date;
        this.startDate = startDate;
        this.endDate = endDate;
        this.categoryId = categoryId;
        this.isRecurring = isRecurring; // Giờ là boolean
        this.userId = userId;          // Đã thêm
    }

    // --- Getters and Setters ---

    public int getExpenseId() {
        return expenseId;
    }

    public void setExpenseId(int expenseId) {
        this.expenseId = expenseId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    // Getter/Setter cho isRecurring (đã sửa)
    public boolean isRecurring() {
        return isRecurring;
    }

    public void setRecurring(boolean recurring) {
        isRecurring = recurring;
    }

    // Getter/Setter cho userId (mới)
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}