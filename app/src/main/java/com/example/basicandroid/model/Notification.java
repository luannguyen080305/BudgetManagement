package com.example.basicandroid.model;

public class Notification {
    private int id;
    private String message;
    private String date;
    private boolean isRead;
    private int userId;
    private int categoryId;
    private String budgetMonth; // <-- THÊM TRƯỜNG MỚI

    // Constructor đã cập nhật
    public Notification(int id, String message, String date, boolean isRead, int userId, int categoryId, String budgetMonth) {
        this.id = id;
        this.message = message;
        this.date = date;
        this.isRead = isRead;
        this.userId = userId;
        this.categoryId = categoryId;
        this.budgetMonth = budgetMonth; // <-- THÊM
    }

    // Getters và Setters...
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    // Getter/Setter cho trường mới
    public String getBudgetMonth() { return budgetMonth; }
    public void setBudgetMonth(String budgetMonth) { this.budgetMonth = budgetMonth; }
}