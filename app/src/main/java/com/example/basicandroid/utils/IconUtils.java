package com.example.basicandroid.utils; // Đặt package cho phù hợp

import com.example.basicandroid.R;

public class IconUtils {

    /**
     * Trả về ID tài nguyên (resource ID) của icon dựa trên tên danh mục.
     * @param categoryName Tên của danh mục (ví dụ: "Food", "Shopping")
     * @return ID của drawable (ví dụ: R.drawable.food)
     */
    public static int getIconResourceId(String categoryName) {
        if (categoryName == null) {
            return R.drawable.categorymanagement; // Icon mặc định
        }

        if (categoryName.equals("Food")) {
            return R.drawable.food;
        } else if (categoryName.equals("Transportation")) {
            return R.drawable.transportation;
        } else if (categoryName.equals("Education")) {
            return R.drawable.education1;
        } else if (categoryName.equals("Water")) {
            return R.drawable.drop;
        } else if (categoryName.equals("Entertainment")) {
            return R.drawable.cinema;
        } else if (categoryName.equals("Electricity")) {
            return R.drawable.elec_home;
        } else if (categoryName.equals("Rent")) {
            return R.drawable.rent;
        } else if (categoryName.equals("Shopping")) {
            return R.drawable.shopping;
        } else if (categoryName.equals("Internet")) {
            return R.drawable.internet;
        } else if (categoryName.equals("Saving")) {
            return R.drawable.savings;
        } else {
            // Icon mặc định nếu không khớp
            return R.drawable.categorymanagement;
        }
    }
}