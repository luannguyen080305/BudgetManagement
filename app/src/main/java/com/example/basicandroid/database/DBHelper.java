package com.example.basicandroid.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.basicandroid.model.Category;
import com.example.basicandroid.model.CategoryWithBudget;
import com.example.basicandroid.model.Expense;
import com.example.basicandroid.model.MonthlyCategoryReport;
import com.example.basicandroid.model.Notification;
import com.example.basicandroid.model.ProfileAccount;
import com.example.basicandroid.model.User;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "CampusExpenseManager.db";
    // 1. TĂNG PHIÊN BẢN LÊN 19 ĐỂ BUỘC NÂNG CẤP
    private static final int DATABASE_VERSION = 32;

    // Table Names
    public static final String TABLE_USER = "User";
    public static final String TABLE_CATEGORY = "Category";
    public static final String TABLE_EXPENSE = "Expense";
    public static final String TABLE_NOTIFICATION = "Notification";
    public static final String TABLE_PROFILE_ACCOUNT = "ProfileAccount";
    public static final String TABLE_BUDGET = "Budget";
    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create User table
        String createUser = "CREATE TABLE " + TABLE_USER + " (" +
                "userId INTEGER PRIMARY KEY AUTOINCREMENT," +
                "username TEXT NOT NULL," +
                "password TEXT NOT NULL," +
                "email TEXT UNIQUE," +
                "role TEXT NOT NULL" +
                ");";
        db.execSQL(createUser);

        // Create ProfileAccount table
        String createProfileAccount = "CREATE TABLE " + TABLE_PROFILE_ACCOUNT + " (" +
                "profileId INTEGER PRIMARY KEY AUTOINCREMENT," +
                "userId INTEGER NOT NULL UNIQUE," +
                "fullName TEXT," +
                "gender TEXT," +
                "age INTEGER," +
                "FOREIGN KEY (userId) REFERENCES " + TABLE_USER + "(userId) ON DELETE CASCADE" +
                ");";
        db.execSQL(createProfileAccount);

        // Create Category table
        String createCategory = "CREATE TABLE " + TABLE_CATEGORY + " (" +
                "categoryId INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL UNIQUE" +
                ");";
        db.execSQL(createCategory);

        // Create Budget table
        String createBudget = "CREATE TABLE " + TABLE_BUDGET + " (" +
                "budgetId INTEGER PRIMARY KEY AUTOINCREMENT," +
                "userId INTEGER NOT NULL," +
                "categoryId INTEGER NOT NULL," +
                "budgetMonth TEXT NOT NULL," + // <-- THÊM CỘT NÀY
                "monthlyBudget REAL DEFAULT 0," +
                "remainingBudget REAL DEFAULT 0," +
                "FOREIGN KEY(userId) REFERENCES " + TABLE_USER + "(userId) ON DELETE CASCADE," +
                "FOREIGN KEY(categoryId) REFERENCES " + TABLE_CATEGORY + "(categoryId) ON DELETE CASCADE," +
                "UNIQUE (userId, categoryId, budgetMonth)" + // <-- SỬA UNIQUE CONSTRAINT
                ");";
        db.execSQL(createBudget);

        // Create Expense table
        String createExpense = "CREATE TABLE " + TABLE_EXPENSE + " (" +
                "expenseId INTEGER PRIMARY KEY AUTOINCREMENT," +
                "description TEXT," +
                "amount REAL NOT NULL," +
                "date TEXT," +
                "startDate TEXT," +
                "endDate TEXT," +
                "categoryId INTEGER," +
                "userId INTEGER NOT NULL," +
                "isRecurring INTEGER DEFAULT 0," +
                "FOREIGN KEY(userId) REFERENCES " + TABLE_USER + "(userId) ON DELETE CASCADE," +
                "FOREIGN KEY(categoryId) REFERENCES " + TABLE_CATEGORY + "(categoryId) ON DELETE SET NULL" +
                ");";
        db.execSQL(createExpense);


        // Create Notification table
        String createNotification = "CREATE TABLE " + TABLE_NOTIFICATION + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "userId INTEGER," +
                "categoryId INTEGER," +
                "budgetMonth TEXT," + // <-- THÊM CỘT NÀY
                "message TEXT NOT NULL," +
                "date TEXT NOT NULL," +
                "is_read INTEGER DEFAULT 0," +
                "FOREIGN KEY (userId) REFERENCES " + TABLE_USER + "(userId) ON DELETE CASCADE," +
                "FOREIGN KEY (categoryId) REFERENCES " + TABLE_CATEGORY + "(categoryId) ON DELETE SET NULL" +
                ");";
        db.execSQL(createNotification);

        // Insert sample data
        insertSampleData(db);
    }

    private void insertSampleData(SQLiteDatabase db) {
        // User mẫu
        db.execSQL("INSERT INTO User (username, password, email, role) VALUES " +
                "('student1', '123123', 'student@gmail.com', 'STUDENT')," +
                "('student2', '123123', 'student2@university.edu', 'STUDENT')," +
                "('student3', '123123', 'student3@university.edu', 'STUDENT')," +
                "('admin', '123123', 'admin@gmail.com', 'ADMIN')," +
                "('admin2', '123123', 'admin2@university.edu', 'ADMIN');");

        // ProfileAccount mẫu
        db.execSQL("INSERT INTO ProfileAccount (userId, fullName, gender, age) VALUES " +
                "(4, 'Pham Hoang', 'Male', 23)," +
                "(1, 'Hoang Luan', 'Male', 21)," +
                "(2, 'Huynh Thi', 'Female', 21)," +
                "(3, 'Dinh Hoa', 'Female', 25);");

        // 1. Thêm 10 DANH MỤC GỐC (cho Chi Tiêu)
        db.execSQL("INSERT INTO Category (name) VALUES " +
                "('Food')," +             // ID 1
                "('Transportation')," +   // ID 2
                "('Education')," +        // ID 3
                "('Entertainment')," +    // ID 4
                "('Electricity')," +      // ID 5
                "('Water')," +            // ID 6
                "('Rent')," +             // ID 7
                "('Shopping')," +         // ID 8
                "('Internet')," +         // ID 9
                "('Savings');");          // ID 10

        // (Bạn cũng nên thêm các danh mục Thu Nhập)
        // db.execSQL("INSERT INTO Category (name) VALUES ('Lương'), ('Thưởng'), ('Đầu tư'), ('Bán hàng'), ('Quà tặng');");

        // ----------------------------------------------------
        // 📍 PHẦN MỚI: NGÂN SÁCH ĐẦY ĐỦ 10 MỤC CHO USERID=1
        // ----------------------------------------------------

//        // 3. Budget mẫu cho Tháng 10 (UserId=1)
//        db.execSQL("INSERT INTO Budget (userId, categoryId, budgetMonth, monthlyBudget, remainingBudget) VALUES " +
//                "(1, 1, '2025-10', 1500000, 1500000)," + // Food
//                "(1, 2, '2025-10', 500000, 500000)," +   // Transportation
//                "(1, 3, '2025-10', 1000000, 1000000)," + // Education
//                "(1, 4, '2025-10', 300000, 300000)," +   // Entertainment
//                "(1, 5, '2025-10', 300000, 300000)," +   // Electricity
//                "(1, 6, '2025-10', 100000, 100000)," +   // Water
//                "(1, 7, '2025-10', 2000000, 2000000)," + // Rent
//                "(1, 8, '2025-10', 500000, 500000)," +   // Shopping
//                "(1, 9, '2025-10', 200000, 200000)," +   // Internet
//                "(1, 10, '2025-10', 500000, 500000);");  // Savings
//
//        // 3. Budget mẫu cho Tháng 11 (UserId=1)
//        db.execSQL("INSERT INTO Budget (userId, categoryId, budgetMonth, monthlyBudget, remainingBudget) VALUES " +
//                "(1, 1, '2025-11', 1500000, 1500000)," + // Food
//                "(1, 2, '2025-11', 500000, 500000)," +   // Transportation
//                "(1, 3, '2025-11', 1000000, 1000000)," + // Education
//                "(1, 4, '2025-11', 300000, 300000)," +   // Entertainment
//                "(1, 5, '2025-11', 300000, 300000)," +   // Electricity
//                "(1, 6, '2025-11', 100000, 100000)," +   // Water
//                "(1, 7, '2025-11', 2000000, 2000000)," + // Rent
//                "(1, 8, '2025-11', 500000, 500000)," +   // Shopping
//                "(1, 9, '2025-11', 200000, 200000)," +   // Internet
//                "(1, 10, '2025-11', 500000, 500000);");  // Savings
//
//        // (Nếu bạn vẫn muốn tạo budget cho user 2, 3 thì lặp lại 2 khối trên với userId=2 và 3)
//
//        // ----------------------------------------------------
//        // CHI TIÊU MẪU (CHỈ CHO USERID=1)
//        // ----------------------------------------------------
//
//        // 4. Thêm chi tiêu mẫu cho student1 (userId=1) - THÁNG 10
//        db.execSQL("INSERT INTO Expense (description, amount, date, categoryId, userId) VALUES " +
//                "('Lunch at canteen', 50000, '2025-10-11', 1, 1)," + // 50k cho Food
//                "('Bus fare', 20000, '2025-10-12', 2, 1);"); // 20k cho Transportation
//
//        // 5. Cập nhật lại ngân sách (CHO ĐÚNG THÁNG '2025-10')
//        db.execSQL("UPDATE Budget SET remainingBudget = remainingBudget - 50000 WHERE userId=1 AND categoryId=1 AND budgetMonth='2025-10'");
//        db.execSQL("UPDATE Budget SET remainingBudget = remainingBudget - 20000 WHERE userId=1 AND categoryId=2 AND budgetMonth='2025-10'");
//
//        // ----------------------------------------------------
//        // 📍 PHẦN MỚI: 5 CHI TIÊU CHO THÁNG 11 (ÍT TIỀN)
//        // ----------------------------------------------------
//
//        // 4. Thêm chi tiêu mẫu cho student1 (userId=1) - THÁNG 11
//        db.execSQL("INSERT INTO Expense (description, amount, date, categoryId, userId) VALUES " +
//                "('Snack', 30000, '2025-11-01', 1, 1)," +           // 30k Food (CatId 1)
//                "('Movie ticket', 100000, '2025-11-02', 4, 1)," + // 100k Entertainment (CatId 4)
//                "('Parking fee', 10000, '2025-11-03', 2, 1)," +    // 10k Transportation (CatId 2)
//                "('Coffee', 45000, '2025-11-04', 1, 1)," +         // 45k Food (CatId 1)
//                "('New T-shirt', 150000, '2025-11-05', 8, 1);");  // 150k Shopping (CatId 8)
//
//        // 5. Cập nhật lại ngân sách (CHO ĐÚNG THÁNG '2025-11')
//        db.execSQL("UPDATE Budget SET remainingBudget = remainingBudget - 30000 WHERE userId=1 AND categoryId=1 AND budgetMonth='2025-11'");
//        db.execSQL("UPDATE Budget SET remainingBudget = remainingBudget - 100000 WHERE userId=1 AND categoryId=4 AND budgetMonth='2025-11'");
//        db.execSQL("UPDATE Budget SET remainingBudget = remainingBudget - 10000 WHERE userId=1 AND categoryId=2 AND budgetMonth='2025-11'");
//        db.execSQL("UPDATE Budget SET remainingBudget = remainingBudget - 45000 WHERE userId=1 AND categoryId=1 AND budgetMonth='2025-11'");
//        db.execSQL("UPDATE Budget SET remainingBudget = remainingBudget - 150000 WHERE userId=1 AND categoryId=8 AND budgetMonth='2025-11'");
//        // --- DỮ LIỆU THÊM CHO THÁNG 10 (cho userId=1) ---
//
//        db.execSQL("INSERT INTO Expense (description, amount, date, categoryId, userId) VALUES " +
//                "('Pay apartment rent', 2000000, '2025-10-05 08:00:00', 7, 1)," + // Rent (ID 7)
//                "('Internet bill', 250000, '2025-10-07 09:00:00', 9, 1)," + // Internet (ID 9)
//                "('Buy new textbook', 300000, '2025-10-15 14:00:00', 3, 1)," + // Education (ID 3)
//                "('Movie night', 150000, '2025-10-18 20:00:00', 4, 1)," + // Entertainment (ID 4)
//                "('Go shopping (new shoes)', 800000, '2025-10-22 17:00:00', 8, 1)," + // Shopping (ID 8)
//                "('Dinner with friends', 250000, '2025-10-28 19:30:00', 1, 1);"); // Food (ID 1)
//
//        // Cập nhật Budget cho Tháng 10 (budgetMonth='2025-10')
//        db.execSQL("UPDATE Budget SET remainingBudget = remainingBudget - 2000000 WHERE userId=1 AND categoryId=7 AND budgetMonth='2025-10'");
//        db.execSQL("UPDATE Budget SET remainingBudget = remainingBudget - 250000 WHERE userId=1 AND categoryId=9 AND budgetMonth='2025-10'");
//        db.execSQL("UPDATE Budget SET remainingBudget = remainingBudget - 300000 WHERE userId=1 AND categoryId=3 AND budgetMonth='2025-10'");
//        db.execSQL("UPDATE Budget SET remainingBudget = remainingBudget - 150000 WHERE userId=1 AND categoryId=4 AND budgetMonth='2025-10'");
//        db.execSQL("UPDATE Budget SET remainingBudget = remainingBudget - 800000 WHERE userId=1 AND categoryId=8 AND budgetMonth='2025-10'");
//        db.execSQL("UPDATE Budget SET remainingBudget = remainingBudget - 250000 WHERE userId=1 AND categoryId=1 AND budgetMonth='2025-10'");


        // --- DỮ LIỆU THÊM CHO THÁNG 11 (Từ đầu tháng đến 06/11) (cho userId=1) ---

        db.execSQL("INSERT INTO Expense (description, amount, date, categoryId, userId) VALUES " +
                "('Morning coffee', 25000, '2025-11-01 07:30:00', 1, 1)," + // Food (ID 1)
                "('Electricity bill', 350000, '2025-11-02 10:00:00', 5, 1)," + // Electricity (ID 5)
                "('Grab bike to school', 30000, '2025-11-03 12:00:00', 2, 1)," + // Transportation (ID 2)
                "('Water bill', 120000, '2025-11-05 11:00:00', 6, 1)," + // Water (ID 6)
                "('Lunch', 45000, '2025-11-06 12:30:00', 1, 1);"); // Food (ID 1)

        // Cập nhật Budget cho Tháng 11 (budgetMonth='2025-11')
        db.execSQL("UPDATE Budget SET remainingBudget = remainingBudget - 25000 WHERE userId=1 AND categoryId=1 AND budgetMonth='2025-11'");
        db.execSQL("UPDATE Budget SET remainingBudget = remainingBudget - 350000 WHERE userId=1 AND categoryId=5 AND budgetMonth='2025-11'");
        db.execSQL("UPDATE Budget SET remainingBudget = remainingBudget - 30000 WHERE userId=1 AND categoryId=2 AND budgetMonth='2025-11'");
        db.execSQL("UPDATE Budget SET remainingBudget = remainingBudget - 120000 WHERE userId=1 AND categoryId=6 AND budgetMonth='2025-11'");
        db.execSQL("UPDATE Budget SET remainingBudget = remainingBudget - 45000 WHERE userId=1 AND categoryId=1 AND budgetMonth='2025-11'");

    }

    // --- USER METHODS (Giữ nguyên, không sửa) ---
    public long addUser( String username, String email, String password, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("email", email);
        values.put("password", password);
        values.put("role", role);
        long id = db.insert(TABLE_USER, null, values);
        db.close();
        return id;
    }

    public User getUserById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USER + " WHERE userId = ?", new String[]{String.valueOf(userId)});
        User user = null;
        if (cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("userId"));
            String username = cursor.getString(cursor.getColumnIndexOrThrow("username"));
            String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
            String password = cursor.getString(cursor.getColumnIndexOrThrow("password"));
            String role = cursor.getString(cursor.getColumnIndexOrThrow("role"));
            user = new User(id, username, email, password, role);
        }
        cursor.close();
        db.close(); // <-- Sửa: Đóng DB
        return user;
    }

    public boolean checkEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT userId FROM " + TABLE_USER + " WHERE email = ?", new String[]{email});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close(); // <-- Sửa: Đóng DB
        return exists;
    }

    public List<User> getAllUsers() {
        List<User> userList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USER, null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("userId"));
                String username = cursor.getString(cursor.getColumnIndexOrThrow("username"));
                String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
                String password = cursor.getString(cursor.getColumnIndexOrThrow("password"));
                String role = cursor.getString(cursor.getColumnIndexOrThrow("role"));
                userList.add(new User(id, username, email, password, role));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close(); // <-- Sửa: Đóng DB
        return userList;
    }

    public List<User> searchUsersByUsername(String usernameQuery) {
        List<User> userList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USER + " WHERE username LIKE ?", new String[]{"%" + usernameQuery + "%"});
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("userId"));
                String username = cursor.getString(cursor.getColumnIndexOrThrow("username"));
                String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
                String password = cursor.getString(cursor.getColumnIndexOrThrow("password"));
                String role = cursor.getString(cursor.getColumnIndexOrThrow("role"));
                userList.add(new User(id, username, email, password, role));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close(); // <-- Sửa: Đóng DB
        return userList;
    }

    public void updateUser(int userId, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("role", role);
        db.update(TABLE_USER, values, "userId = ?", new String[]{String.valueOf(userId)});
        db.close(); // <-- Sửa: Đóng DB
    }

    public void deleteUser(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_USER, "userId = ?", new String[]{String.valueOf(userId)});
        db.close(); // <-- Sửa: Đóng DB
    }

    public User login(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USER + " WHERE email = ? AND password = ? LIMIT 1", new String[]{email, password});
        User user = null;
        if (cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("userId"));
            String username = cursor.getString(cursor.getColumnIndexOrThrow("username"));
            String role = cursor.getString(cursor.getColumnIndexOrThrow("role"));
            user = new User(id, username, email, password, role);
        }
        cursor.close();
        db.close(); // <-- Sửa: Đóng DB
        return user;
    }

    // --- PROFILE METHODS (Giữ nguyên, chỉ thêm db.close()) ---
    public ProfileAccount getProfileAccount(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT profileId, userId, fullName, gender, age " +
                "FROM " + TABLE_PROFILE_ACCOUNT +
                " WHERE userId = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        ProfileAccount profile = null;
        if (cursor.moveToFirst()) {
            int profileId = cursor.getInt(cursor.getColumnIndexOrThrow("profileId"));
            String fullName = cursor.getString(cursor.getColumnIndexOrThrow("fullName"));
            String gender = cursor.getString(cursor.getColumnIndexOrThrow("gender"));
            int age = cursor.getInt(cursor.getColumnIndexOrThrow("age"));
            profile = new ProfileAccount(profileId, userId, fullName, gender, age);
        }
        cursor.close();
        db.close(); // <-- Sửa: Đóng DB
        return profile;
    }

    public boolean updateUserProfile(int userId, String fullName, String gender, int age) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("fullName", fullName);
        values.put("gender", gender);
        values.put("age", age);
        int rowsAffected = db.update(TABLE_PROFILE_ACCOUNT, values, "userId = ?", new String[]{String.valueOf(userId)});
        if (rowsAffected == 0) {
            values.put("userId", userId);
            long result = db.insert(TABLE_PROFILE_ACCOUNT, null, values);
            db.close(); // <-- Sửa: Đóng DB
            return result != -1;
        }
        db.close(); // <-- Sửa: Đóng DB
        return true;
    }

    // --- CATEGORY METHODS (Giữ nguyên) ---
    // (Lưu ý: Tôi đã thêm db.close() vào TẤT CẢ các hàm)
    public boolean addCategory(String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("name", name);
            long id = db.insertWithOnConflict(TABLE_CATEGORY, null, values, SQLiteDatabase.CONFLICT_IGNORE);
            return id != -1;
        } catch (Exception e) {
            Log.e("DBHelper_Admin", e.getMessage());
            return false;
        } finally {
            db.close(); // Đóng DB
        }
    }

    public boolean updateCategory(int categoryId, String newName) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("name", newName);
            int rows = db.update(TABLE_CATEGORY, values, "categoryId = ?", new String[]{String.valueOf(categoryId)});
            return rows > 0;
        } catch (Exception e) {
            Log.e("DBHelper_Admin", e.getMessage());
            return false;
        } finally {
            db.close(); // Đóng DB
        }
    }

    public boolean deleteCategory(int categoryId) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            int rows = db.delete(TABLE_CATEGORY, "categoryId = ?", new String[]{String.valueOf(categoryId)});
            return rows > 0;
        } catch (Exception e) {
            Log.e("DBHelper_Admin", e.getMessage());
            return false;
        } finally {
            db.close(); // Đóng DB
        }
    }

    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CATEGORY, null);
        try {
            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("categoryId"));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                    list.add(new Category(id, name));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DBHelper_Admin", e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
            db.close(); // Đóng DB
        }
        return list;
    }

    public Category getCategoryById(int categoryId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CATEGORY + " WHERE categoryId = ?", new String[]{String.valueOf(categoryId)});
        Category category = null;
        if (cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("categoryId"));
            String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            category = new Category(id, name);
        }
        cursor.close();
        db.close(); // Đóng DB
        return category;
    }

    public List<Category> searchCategories(String query) {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT * FROM " + TABLE_CATEGORY + " WHERE name LIKE ?";
        String[] selectionArgs = new String[]{"%" + query + "%"};
        Cursor cursor = db.rawQuery(sql, selectionArgs);
        try {
            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("categoryId"));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                    list.add(new Category(id, name));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DBHelper_Admin", e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
            db.close(); // Đóng DB
        }
        return list;
    }

    // --- BUDGET METHODS (Giữ nguyên) ---
    /**
     * Lấy TOÀN BỘ danh sách ngân sách (kèm tên danh mục) của user trong tháng.
     * Dùng cho việc hiển thị danh sách Budget.
     *
     * @param userId      ID người dùng
     * @param budgetMonth Tháng cần xem (định dạng "YYYY-MM")
     * @return Danh sách CategoryWithBudget (đã có categoryId, name, monthlyBudget, remainingBudget)
     */
    public List<CategoryWithBudget> getCategoriesAndBudgets(int userId, String budgetMonth) {
        List<CategoryWithBudget> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String sql = "SELECT C.categoryId, C.name, " +
                "       IFNULL(B.monthlyBudget, 0) as monthlyBudget, " +
                "       IFNULL(B.remainingBudget, 0) as remainingBudget " +
                "FROM " + TABLE_CATEGORY + " C " +
                "LEFT JOIN " + TABLE_BUDGET + " B " +
                "  ON C.categoryId = B.categoryId AND B.userId = ? AND B.budgetMonth = ?";

        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(userId), budgetMonth});
        try {
            if (cursor.moveToFirst()) {
                do {
                    // SỬA LỖI Ở 4 DÒNG DƯỚI ĐÂY
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("categoryId"));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                    double monthly = cursor.getDouble(cursor.getColumnIndexOrThrow("monthlyBudget"));
                    double remaining = cursor.getDouble(cursor.getColumnIndexOrThrow("remainingBudget"));
                    list.add(new CategoryWithBudget(id, name, monthly, remaining));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DBHelper_Student", "Error getCategoriesAndBudgets: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return list;
    }
    /**
     * Lấy danh sách CÁC KHOẢN ĐÃ CHI TIÊU cho một danh mục cụ thể trong tháng.
     * Dùng cho màn hình "Xem Chi Tiết" ngân sách HOẶC "Xem Chi Tiết Cảnh Báo".
     *
     * @param userId      ID người dùng
     * @param categoryId  ID danh mục
     * @param budgetMonth Tháng cần xem (lấy từ Notification)
     * @return Danh sách các Expense
     */
    public List<Expense> getExpensesForBudget(int userId, int categoryId, String budgetMonth) {
        List<Expense> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String sql = "SELECT * FROM " + TABLE_EXPENSE +
                " WHERE userId = ? AND categoryId = ? AND date LIKE ? " +
                " ORDER BY date DESC";

        String[] selectionArgs = {String.valueOf(userId), String.valueOf(categoryId), budgetMonth + "%"};

        Cursor cursor = db.rawQuery(sql, selectionArgs);
        try {
            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("expenseId"));
                    String description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
                    double amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"));
                    String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                    String startDate = cursor.getString(cursor.getColumnIndexOrThrow("startDate"));
                    String endDate = cursor.getString(cursor.getColumnIndexOrThrow("endDate"));
                    boolean isRecurring = cursor.getInt(cursor.getColumnIndexOrThrow("isRecurring")) == 1;
                    int expenseUserId = cursor.getInt(cursor.getColumnIndexOrThrow("userId"));

                    list.add(new Expense(id, description, amount, date, startDate, endDate,
                            categoryId, isRecurring, expenseUserId));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DBHelper_getExpenses", e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
        return list;
    }


    /**
     * Lấy MonthlyBudget (số tiền gốc) của một ngân sách
     */
    public double getMonthlyBudget(int userId, int categoryId, String budgetMonth) {
        SQLiteDatabase db = this.getReadableDatabase();
        double monthlyBudget = 0;
        Cursor c = db.rawQuery(
                "SELECT monthlyBudget FROM " + TABLE_BUDGET +
                        " WHERE userId = ? AND categoryId = ? AND budgetMonth = ?",
                new String[]{String.valueOf(userId), String.valueOf(categoryId), budgetMonth}
        );
        if (c.moveToFirst()) {
            monthlyBudget = c.getDouble(0);
        }
        c.close();
        db.close();
        return monthlyBudget;
    }

    // Dán 2 hàm này vào DBHelper.java

    /**
     * Lấy TỔNG SỐ TIỀN đã chi cho một ngân sách trong tháng
     * (Giống logic trong setBudget, nhưng chỉ để đọc)
     */
    public double getTotalSpentForBudget(int userId, int categoryId, String budgetMonth) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT IFNULL(SUM(amount), 0) FROM " + TABLE_EXPENSE +
                        " WHERE categoryId = ? AND userId = ? AND date LIKE ?",
                new String[]{String.valueOf(categoryId), String.valueOf(userId), budgetMonth + "%"}
        );
        double totalSpent = 0;
        if (c.moveToFirst()) {
            totalSpent = c.getDouble(0);
        }
        c.close();
        db.close();
        return totalSpent;
    }

    /**
     * Lấy SỐ LƯỢNG giao dịch đã chi cho một ngân sách trong tháng
     */
    public int getTransactionCountForBudget(int userId, int categoryId, String budgetMonth) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT COUNT(expenseId) FROM " + TABLE_EXPENSE +
                        " WHERE categoryId = ? AND userId = ? AND date LIKE ?",
                new String[]{String.valueOf(categoryId), String.valueOf(userId), budgetMonth + "%"}
        );
        int count = 0;
        if (c.moveToFirst()) {
            count = c.getInt(0);
        }
        c.close();
        db.close();
        return count;
    }


    /**
     * Đặt (thêm mới hoặc SỬA) ngân sách.
     * Hàm này tự động TÍNH TOÁN LẠI số tiền còn lại (remaining)
     * dựa trên TỔNG CÁC KHOẢN ĐÃ CHI (totalSpent).
     *
     * @param userId           Người dùng
     * @param categoryId       Danh mục
     * @param newMonthlyBudget Số tiền ngân sách MỚI
     * @param budgetMonth      Tháng áp dụng (định dạng "YYYY-MM")
     * @return true nếu thành công
     */
//    public boolean setBudget(int userId, int categoryId, double newMonthlyBudget, String budgetMonth) {
//        SQLiteDatabase db = this.getWritableDatabase();
//        db.beginTransaction();
//        try {
//            // 1. TÍNH TỔNG CÁC KHOẢN ĐÃ CHI cho danh mục này, trong tháng này
//            Cursor c = db.rawQuery(
//                    "SELECT IFNULL(SUM(amount), 0) FROM " + TABLE_EXPENSE +
//                            " WHERE categoryId = ? AND userId = ? AND date LIKE ?",
//                    new String[]{String.valueOf(categoryId), String.valueOf(userId), budgetMonth + "%"}
//            );
//
//            double totalSpent = 0;
//            if (c.moveToFirst()) {
//                totalSpent = c.getDouble(0);
//            }
//            c.close();
//
//            // 2. TÍNH LẠI NGÂN SÁCH CÒN LẠI
//            // (Đây chính là logic "tính các khoản đã chi và trừ")
//            double newRemainingBudget = newMonthlyBudget - totalSpent;
//
//            // 3. Chuẩn bị dữ liệu
//            ContentValues values = new ContentValues();
//            values.put("userId", userId);
//            values.put("categoryId", categoryId);
//            values.put("budgetMonth", budgetMonth);
//            values.put("monthlyBudget", newMonthlyBudget);
//            values.put("remainingBudget", newRemainingBudget); // Lưu số đã được trừ
//
//            // 4. Dùng CONFLICT_REPLACE để "Sửa" hoặc "Thêm"
//            long id = db.insertWithOnConflict(TABLE_BUDGET, null, values,
//                    SQLiteDatabase.CONFLICT_REPLACE);
//
//            if (id == -1) {
//                return false;
//            }
//
//            db.setTransactionSuccessful();
//            return true;
//        } catch (Exception e) {
//            Log.e("DBHelper_setBudget", "Error setBudget: " + e.getMessage());
//            return false;
//        } finally {
//            db.endTransaction();
//            db.close();
//        }
//    }
// Import thư viện List nếu chưa có

    /**
     * Đặt/Cập nhật ngân sách cho MỘT DANH SÁCH các tháng được chọn.
     * Hàm này sẽ tính toán lại số tiền còn lại (remainingBudget)
     * cho từng tháng một cách độc lập.
     */
    public boolean setBudgetForMultipleMonths(int userId, int categoryId, double newMonthlyBudget, List<String> budgetMonths) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction(); // Bắt đầu 1 transaction LỚN
        try {
            // LẶP QUA TỪNG THÁNG MÀ NGƯỜI DÙNG ĐÃ CHỌN
            for (String budgetMonth : budgetMonths) {

                // --- Toàn bộ logic cũ của bạn được đặt bên trong vòng lặp ---

                // 1. TÍNH TỔNG CHI CỦA THÁNG ĐÓ
                Cursor c = db.rawQuery(
                        "SELECT IFNULL(SUM(amount), 0) FROM " + TABLE_EXPENSE +
                                " WHERE categoryId = ? AND userId = ? AND date LIKE ?",
                        new String[]{String.valueOf(categoryId), String.valueOf(userId), budgetMonth + "%"}
                );

                double totalSpent = 0;
                if (c.moveToFirst()) {
                    totalSpent = c.getDouble(0);
                }
                c.close();

                // 2. TÍNH LẠI NGÂN SÁCH CÒN LẠI (cho tháng đó)
                double newRemainingBudget = newMonthlyBudget - totalSpent;

                // 3. Chuẩn bị dữ liệu
                ContentValues values = new ContentValues();
                values.put("userId", userId);
                values.put("categoryId", categoryId);
                values.put("budgetMonth", budgetMonth); // <-- Dùng tháng từ vòng lặp
                values.put("monthlyBudget", newMonthlyBudget);
                values.put("remainingBudget", newRemainingBudget);

                // 4. Dùng CONFLICT_REPLACE
                long id = db.insertWithOnConflict(TABLE_BUDGET, null, values,
                        SQLiteDatabase.CONFLICT_REPLACE);

                if (id == -1) {
                    // Nếu 1 tháng bị lỗi -> Hủy bỏ tất cả
                    return false;
                }
                // --- Hết logic cũ ---
            }

            // Nếu tất cả các tháng đều thành công
            db.setTransactionSuccessful();
            return true;

        } catch (Exception e) {
            Log.e("DBHelper_setBudget", "Error setBudgetForMultipleMonths: " + e.getMessage());
            return false;
        } finally {
            db.endTransaction();
            db.close();
        }
    }
    // --- EXPENSE METHODS ---
    // Sửa lại: Thêm tham số budgetMonth
    private void insertNotification(SQLiteDatabase db, String message, int userId, int categoryId, String budgetMonth) {
        try {
            ContentValues values = new ContentValues();
            values.put("userId", userId);
            values.put("categoryId", categoryId);
            values.put("budgetMonth", budgetMonth); // <-- THÊM
            values.put("message", message);
            values.put("date", String.valueOf(System.currentTimeMillis()));
            values.put("is_read", 0);
            db.insert(TABLE_NOTIFICATION, null, values);
        } catch (Exception e) {
            Log.e("DBHelper", "Failed to insert notification: " + e.getMessage());
        }
    }
    /**
     * TÌM KIẾM danh sách ngân sách (kèm tên danh mục) của user trong tháng.
     * Dùng cho thanh tìm kiếm ở màn hình Budget.
     *
     * @param userId      ID người dùng
     * @param budgetMonth Tháng cần xem (định dạng "YYYY-MM")
     * @param query       Từ khóa tìm kiếm (sẽ khớp với tên danh mục)
     * @return Danh sách CategoryWithBudget đã được lọc
     */
    public List<CategoryWithBudget> searchCategoriesAndBudgets(int userId, String budgetMonth, String query) {
        List<CategoryWithBudget> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Thêm mệnh đề WHERE để lọc theo C.name
        String sql = "SELECT C.categoryId, C.name, " +
                "       IFNULL(B.monthlyBudget, 0) as monthlyBudget, " +
                "       IFNULL(B.remainingBudget, 0) as remainingBudget " +
                "FROM " + TABLE_CATEGORY + " C " +
                "LEFT JOIN " + TABLE_BUDGET + " B " +
                "  ON C.categoryId = B.categoryId AND B.userId = ? AND B.budgetMonth = ? " +
                "WHERE C.name LIKE ?"; // <-- DÒNG MỚI ĐỂ TÌM KIẾM

        // Thêm 'query' vào tham số
        String[] selectionArgs = new String[]{
                String.valueOf(userId),
                budgetMonth,
                "%" + query + "%" // Dùng % để tìm kiếm (ví dụ: "foo" -> "%foo%")
        };

        Cursor cursor = db.rawQuery(sql, selectionArgs);
        try {
            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("categoryId"));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                    double monthly = cursor.getDouble(cursor.getColumnIndexOrThrow("monthlyBudget"));
                    double remaining = cursor.getDouble(cursor.getColumnIndexOrThrow("remainingBudget"));
                    list.add(new CategoryWithBudget(id, name, monthly, remaining));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DBHelper_Student", "Error searchCategoriesAndBudgets: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return list;
    }

   // EXPENSE METHODS


    public int addExpense(String description, double amount, String date,
                          String startDate, String endDate,
                          int categoryId, boolean isRecurring, int userId, Object o) {
        SQLiteDatabase db = this.getWritableDatabase();

        String budgetMonth = "";
        if (date != null && date.length() >= 7) {
            budgetMonth = date.substring(0, 7);
        } else {
            Log.e("DBHelper_addExpense", "Invalid date format, cannot determine budgetMonth");
            return 0;
        }

        int statusCode = 1; // 1 = Thành công
        db.beginTransaction();
        try {
            // 1. Thêm chi tiêu
            ContentValues values = new ContentValues();
            values.put("description", description);
            values.put("amount", amount);
            values.put("date", date);
            values.put("startDate", startDate);
            values.put("endDate", endDate);
            values.put("categoryId", categoryId);
            values.put("userId", userId);
            values.put("isRecurring", isRecurring ? 1 : 0);
            long expenseId = db.insert(TABLE_EXPENSE, null, values);
            if (expenseId == -1) {
                return 0;
            }

            // 2. Cập nhật ngân sách
            db.execSQL("UPDATE " + TABLE_BUDGET +
                            " SET remainingBudget = remainingBudget - ? " +
                            "WHERE userId = ? AND categoryId = ? AND budgetMonth = ?",
                    new Object[]{amount, userId, categoryId, budgetMonth});

            // 3. KIỂM TRA VÀ TẠO THÔNG BÁO (LOGIC CHỈ > 80%)
            Cursor c = db.rawQuery(
                    "SELECT T1.name, T2.monthlyBudget, T2.remainingBudget " +
                            "FROM " + TABLE_CATEGORY + " T1 " +
                            "JOIN " + TABLE_BUDGET + " T2 ON T1.categoryId = T2.categoryId " +
                            "WHERE T2.userId = ? AND T2.categoryId = ? AND T2.budgetMonth = ?",
                    new String[]{String.valueOf(userId), String.valueOf(categoryId), budgetMonth}
            );

            if (c.moveToFirst()) {
                String categoryName = c.getString(0);
                double monthlyBudget = c.getDouble(1);
                double remainingBudget = c.getDouble(2); // Số dư đã bị trừ

                // Chỉ tính toán nếu có ngân sách (budget > 0)
                if (monthlyBudget > 0) {
                    double percent = ((monthlyBudget - remainingBudget) / monthlyBudget) * 100.0;

                    // A. VƯỢT NGÂN SÁCH (remaining < 0)
                    if (remainingBudget < 0) {
                        statusCode = 2; // 2 = Thành công NHƯNG Vượt ngân sách
                        String msg = String.format("Warning! You have exceeded your limit by %.0f for %s.",
                                Math.abs(remainingBudget), categoryName);
                        insertNotification(db, msg, userId, categoryId, budgetMonth);
                    }
                    // B. CẢNH BÁO 80% (chưa vượt)
                    else if (percent >= 80) {
                        statusCode = 1; // Vẫn là thành công
                        String msg = String.format("Warning! You have used %.0f%% of your budget for %s.",
                                percent, categoryName);
                        insertNotification(db, msg, userId, categoryId, budgetMonth);
                    }

                    // --- ĐÃ XÓA KHỐI ELSE (TRƯỜNG HỢP C) ---
                    // (Sẽ không gửi thông báo nếu dưới 80%)
                }
            }
            c.close();

            db.setTransactionSuccessful();
            return statusCode;
        } catch (Exception e) {
            Log.e("DBHelper_addExpense", e.getMessage());
            return 0;
        } finally {
            db.endTransaction();
            db.close();
        }
    }



    /**
     * Lấy thông tin ngân sách: [0] = MonthlyLimit, [1] = TotalSpent
     * Trả về null nếu không có ngân sách nào được thiết lập.
     */
    public double[] getBudgetInfo(int userId, int categoryId, String monthYear) {
        SQLiteDatabase db = this.getReadableDatabase();
        double[] result = null;

        // 1. Lấy Ngân sách giới hạn (Limit)
        Cursor cursorBudget = db.rawQuery(
                "SELECT monthlyBudget FROM " + TABLE_BUDGET +
                        " WHERE userId = ? AND categoryId = ? AND budgetMonth = ?",
                new String[]{String.valueOf(userId), String.valueOf(categoryId), monthYear});

        if (cursorBudget.moveToFirst()) {
            result = new double[2];
            result[0] = cursorBudget.getDouble(0); // Monthly Limit

            // 2. Lấy Tổng đã chi (Spent)
            Cursor cursorExpense = db.rawQuery(
                    "SELECT IFNULL(SUM(amount), 0) FROM " + TABLE_EXPENSE +
                            " WHERE userId = ? AND categoryId = ? AND date LIKE ?",
                    new String[]{String.valueOf(userId), String.valueOf(categoryId), monthYear + "%"});

            if (cursorExpense.moveToFirst()) {
                result[1] = cursorExpense.getDouble(0); // Total Spent
            }
            cursorExpense.close();
        }

        cursorBudget.close();
        db.close();
        return result; // Trả về null nếu chưa set budget, hoặc mảng double[2] nếu có.
    }
    /**
     * SỬA: Cập nhật một chi tiêu (Giờ trả về INT thay vì BOOLEAN)
     * (Đã thêm logic kiểm tra vượt ngân sách)
     */
    public int updateExpense(int expenseId, String description, double newAmount, String date,
                             String startDate, String endDate,
                             int newCategoryId, boolean isRecurring, int userId, Object o) {

        SQLiteDatabase db = this.getWritableDatabase();

        // 1. Lấy tháng mới (ví dụ: "2025-11")
        String newBudgetMonth = "";
        if (date != null && date.length() >= 7) {
            newBudgetMonth = date.substring(0, 7);
        } else {
            Log.e("DBHelper_updateExpense", "Invalid new date format");
            return 0; // 0 = Lỗi
        }

        // 2. Khai báo mã trạng thái
        int statusCode = 1; // 1 = Thành công (mặc định)

        db.beginTransaction();
        try {
            // --- Bước 1: Lấy thông tin CŨ (để hoàn tiền) ---
            Cursor oldCursor = db.rawQuery(
                    "SELECT amount, categoryId, date FROM " + TABLE_EXPENSE +
                            " WHERE expenseId = ? AND userId = ?",
                    new String[]{String.valueOf(expenseId), String.valueOf(userId)}
            );

            if (!oldCursor.moveToFirst()) {
                oldCursor.close();
                return 0; // 0 = Lỗi: Không tìm thấy chi tiêu
            }
            double oldAmount = oldCursor.getDouble(0);
            int oldCategoryId = oldCursor.getInt(1);
            String oldDate = oldCursor.getString(2);
            String oldBudgetMonth = oldDate.substring(0, 7); // <-- Tháng cũ
            oldCursor.close();

            // --- Bước 2: HOÀN TIỀN CŨ vào Budget CŨ ---
            db.execSQL("UPDATE " + TABLE_BUDGET +
                            " SET remainingBudget = remainingBudget + ? " +
                            "WHERE userId = ? AND categoryId = ? AND budgetMonth = ?",
                    new Object[]{oldAmount, userId, oldCategoryId, oldBudgetMonth});

            // --- Bước 3: Cập nhật chi tiêu MỚI ---
            ContentValues values = new ContentValues();
            values.put("description", description);
            values.put("amount", newAmount);
            values.put("date", date);
            values.put("startDate", startDate);
            values.put("endDate", endDate);
            values.put("categoryId", newCategoryId);
            values.put("isRecurring", isRecurring ? 1 : 0);
            values.put("userId", userId);
            // (Không có imageUri trong CSDL v21 của bạn)

            int rows = db.update(TABLE_EXPENSE, values,
                    "expenseId = ? AND userId = ?",
                    new String[]{String.valueOf(expenseId), String.valueOf(userId)});

            if (rows <= 0) {
                return 0; // 0 = Lỗi: Update thất bại
            }

            // --- Bước 4: TRỪ TIỀN MỚI vào Budget MỚI ---
            db.execSQL("UPDATE " + TABLE_BUDGET +
                            " SET remainingBudget = remainingBudget - ? " +
                            "WHERE userId = ? AND categoryId = ? AND budgetMonth = ?",
                    new Object[]{newAmount, userId, newCategoryId, newBudgetMonth});

            // --- 5. THÊM LOGIC KIỂM TRA NGÂN SÁCH MỚI (Copy từ addExpense) ---
            Cursor c = db.rawQuery(
                    "SELECT T1.name, T2.monthlyBudget, T2.remainingBudget " +
                            "FROM " + TABLE_CATEGORY + " T1 " +
                            "JOIN " + TABLE_BUDGET + " T2 ON T1.categoryId = T2.categoryId " +
                            "WHERE T2.userId = ? AND T2.categoryId = ? AND T2.budgetMonth = ?",
                    new String[]{String.valueOf(userId), String.valueOf(newCategoryId), newBudgetMonth} // Dùng ID/tháng MỚI
            );

            if (c.moveToFirst()) {
                String categoryName = c.getString(0);
                double monthlyBudget = c.getDouble(1);
                double remainingBudget = c.getDouble(2); // Số dư đã bị trừ

                if (remainingBudget < 0 && monthlyBudget > 0) {
                    // Vượt hạn mức
                    statusCode = 2; // 2 = Vượt
                    String msg = String.format("Warning! You have exceeded your limit. %.0f for %s.",
                            Math.abs(remainingBudget), categoryName);
                    insertNotification(db, msg, userId, newCategoryId, newBudgetMonth);
                }
                // (Không cần gửi thông báo "thành công" khi chỉnh sửa)
            }
            c.close();

            db.setTransactionSuccessful();
            return statusCode; // <-- Trả về 1 (Thành công) hoặc 2 (Vượt)

        } catch (Exception e) {
            Log.e("DBHelper_updateExpense", e.getMessage());
            return 0; // 0 = Lỗi
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    //



    public boolean deleteExpense(int expenseId, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            // 1. Lấy thông tin CŨ (amount, categoryId, và date)
            Cursor cursor = db.rawQuery(
                    "SELECT amount, categoryId, date FROM " + TABLE_EXPENSE +
                            " WHERE expenseId = ? AND userId = ?",
                    new String[]{String.valueOf(expenseId), String.valueOf(userId)}
            );
            if (!cursor.moveToFirst()) {
                cursor.close();
                return false;
            }
            double oldAmount = cursor.getDouble(0);
            int oldCategoryId = cursor.getInt(1);
            String oldDate = cursor.getString(2);
            String oldBudgetMonth = oldDate.substring(0, 7); // <-- Tháng của chi tiêu
            cursor.close();

            // 2. Hoàn tiền vào ngân sách của tháng đó
            db.execSQL("UPDATE " + TABLE_BUDGET +
                            " SET remainingBudget = remainingBudget + ? " +
                            "WHERE userId = ? AND categoryId = ? AND budgetMonth = ?", // <-- SỬA ĐÚNG
                    new Object[]{oldAmount, userId, oldCategoryId, oldBudgetMonth}); // <-- SỬA ĐÚNG

            // 3. Xóa chi tiêu
            int rows = db.delete(TABLE_EXPENSE,
                    "expenseId = ? AND userId = ?",
                    new String[]{String.valueOf(expenseId), String.valueOf(userId)});
            if (rows <= 0) {
                return false;
            }

            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            Log.e("DBHelper_deleteExpense", e.getMessage());
            return false;
        } finally {
            db.endTransaction();
            db.close();
        }
    }



    /**
     * DÁN HÀM MỚI NÀY VÀO DBHelper.java
     * Xóa TOÀN BỘ một nhóm chi tiêu định kì VÀ hoàn tiền cho ngân sách.
     */
    public boolean deleteRecurringExpenseGroup(int userId, int categoryId, String startDate) {
        SQLiteDatabase db = this.getWritableDatabase();

        // 1. Lấy danh sách tất cả chi tiêu sẽ bị xóa (để hoàn tiền)
        String sql = "SELECT * FROM " + TABLE_EXPENSE +
                " WHERE userId = ? AND categoryId = ? AND startDate = ?";
        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(userId), String.valueOf(categoryId), startDate});

        db.beginTransaction();
        try {
            if (cursor.moveToFirst()) {
                do {
                    // Lấy thông tin để hoàn tiền
                    double oldAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"));
                    int oldCategoryId = cursor.getInt(cursor.getColumnIndexOrThrow("categoryId")); // Lấy CategoryId từ cursor
                    String oldDate = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                    String oldBudgetMonth = oldDate.substring(0, 7);

                    // Hoàn tiền (Giống logic trong deleteExpense)
                    db.execSQL("UPDATE " + TABLE_BUDGET +
                                    " SET remainingBudget = remainingBudget + ? " +
                                    "WHERE userId = ? AND categoryId = ? AND budgetMonth = ?",
                            new Object[]{oldAmount, userId, oldCategoryId, oldBudgetMonth});

                } while (cursor.moveToNext());
            }

            // 2. Bây giờ mới xóa chúng
            db.delete(TABLE_EXPENSE,
                    "userId = ? AND categoryId = ? AND startDate = ?",
                    new String[]{String.valueOf(userId), String.valueOf(categoryId), startDate});

            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            Log.e("DBHelper_deleteRecurring", e.getMessage());
            return false;
        } finally {
            db.endTransaction();
            if (cursor != null) cursor.close();
            db.close();
        }
    }


    /**
     * Lấy danh sách chi tiết các khoản chi tiêu cho một ngày, tháng hoặc năm.
     *
     * @param userId Người dùng
     * @param datePattern Mẫu ngày ("YYYY-MM-DD", "YYYY-MM%", "YYYY%")
     * @return Danh sách các Expense
     */
    public List<Expense> getExpensesForPeriod(int userId, String datePattern) {
        List<Expense> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String sql = "SELECT * FROM " + TABLE_EXPENSE +
                " WHERE userId = ? AND date LIKE ? " +
                " ORDER BY date DESC";

        String[] selectionArgs = {String.valueOf(userId), datePattern};

        Cursor cursor = db.rawQuery(sql, selectionArgs);
        try {
            if (cursor.moveToFirst()) {
                do {
                    // SỬA LỖI Ở CÁC DÒNG DƯỚI ĐÂY
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("expenseId"));
                    String description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
                    double amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"));
                    String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                    String startDate = cursor.getString(cursor.getColumnIndexOrThrow("startDate"));
                    String endDate = cursor.getString(cursor.getColumnIndexOrThrow("endDate"));
                    int categoryId = cursor.getInt(cursor.getColumnIndexOrThrow("categoryId"));
                    boolean isRecurring = cursor.getInt(cursor.getColumnIndexOrThrow("isRecurring")) == 1;
                    int expenseUserId = cursor.getInt(cursor.getColumnIndexOrThrow("userId"));

                    list.add(new Expense(id, description, amount, date, startDate, endDate,
                            categoryId, isRecurring, expenseUserId));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DBHelper_getExpenses", e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
        return list;
    }
    /**
     * Lấy danh sách các khoản định kỳ ĐÃ HẾT HẠN so với tháng hiện tại.
     * Logic: Lấy các khoản có isRecurring=1 VÀ endDate nhỏ hơn tháng đang chọn.
     * Group By: Chỉ lấy 1 đại diện cho mỗi nhóm (để tránh hiện trùng lặp).
     */
    /**
     * Lấy danh sách các khoản định kỳ ĐÃ HẾT HẠN so với tháng hiện tại.
     * Logic: Lấy các khoản có isRecurring=1 VÀ endDate < [Ngày đầu tháng đang chọn]
     * Group By: Chỉ lấy 1 đại diện cho mỗi nhóm (để tránh hiện trùng lặp).
     */
    public List<Expense> getExpiredRecurringExpenses(int userId, String currentMonthPrefix) {
        List<Expense> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // So sánh với ngày đầu tháng đang chọn (VD: "2025-11-01")
        String compareDate = currentMonthPrefix + "-01";

        // Query: Lấy các khoản định kỳ (isRecurring=1) mà ngày kết thúc (endDate) NHỎ HƠN tháng hiện tại
        // Group By để gom nhóm các khoản giống nhau (cùng mô tả, cùng số tiền, cùng loại)
        // để tránh việc hiện ra 10 dòng "Tiền nhà" đã hết hạn.
        String sql = "SELECT * FROM " + TABLE_EXPENSE +
                " WHERE userId = ? AND isRecurring = 1 AND endDate < ?" +
                " GROUP BY description, categoryId, amount " +
                " ORDER BY endDate DESC";

        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(userId), compareDate});
        try {
            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("expenseId"));
                    String description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
                    double amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"));
                    String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                    String startDate = cursor.getString(cursor.getColumnIndexOrThrow("startDate"));
                    String endDate = cursor.getString(cursor.getColumnIndexOrThrow("endDate"));
                    int categoryId = cursor.getInt(cursor.getColumnIndexOrThrow("categoryId"));

                    // Lưu ý: isRecurring luôn là true (vì query đã lọc)
                    list.add(new Expense(id, description, amount, date, startDate, endDate, categoryId, true, userId));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DBHelper", "Error getting expired expenses: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return list;
    }

    // --- NOTIFICATIONS METHOD (Giữ nguyên) ---
    public List<Notification> getAllNotifications(int userId) {
        List<Notification> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT * FROM " + TABLE_NOTIFICATION +
                " WHERE userId = ? ORDER BY date DESC";
        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(userId)});
        try {
            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                    String message = cursor.getString(cursor.getColumnIndexOrThrow("message"));
                    String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                    int categoryId = cursor.getInt(cursor.getColumnIndexOrThrow("categoryId"));
                    int notificationUserId = cursor.getInt(cursor.getColumnIndexOrThrow("userId"));
                    boolean isRead = cursor.getInt(cursor.getColumnIndexOrThrow("is_read")) == 1;

                    // LẤY DỮ LIỆU MỚI
                    String budgetMonth = cursor.getString(cursor.getColumnIndexOrThrow("budgetMonth"));

                    // TẠO OBJECT MỚI
                    list.add(new Notification(id, message, date, isRead, notificationUserId, categoryId, budgetMonth));

                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DBHelper_Notifications", "Error getAllNotifications: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return list;
    }
    

    // --- METHOD REPORTS (Giữ nguyên) ---
    public boolean markNotificationAsRead(int notificationId, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("is_read", 1);

            int rows = db.update(TABLE_NOTIFICATION, values,
                    "id = ? AND userId = ?",
                    new String[]{String.valueOf(notificationId), String.valueOf(userId)});

            return rows > 0; // true nếu update thành công
        } catch (Exception e) {
            Log.e("DBHelper_Notifications", "Error markAsRead: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    /**
     * Lấy Top 5 danh mục có SỐ LƯỢNG GIAO DỊCH nhiều nhất
     * TÍNH THEO TỪNG THÁNG, chỉ cho role 'STUDENT'.
     *
     * @return Danh sách MonthlyCategoryReport
     */
    public List<MonthlyCategoryReport> getTop5StudentCategoriesByMonth() {
        List<MonthlyCategoryReport> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Đã sửa COUNT(E.expenseId) -> SUM(E.amount)
        // Đã sửa transactionCount -> totalAmount
        String sql = "WITH RankedExpenses AS (" +
                "    SELECT " +
                "        strftime('%Y-%m', E.date) AS budgetMonth, " +
                "        C.categoryId, " +
                "        C.name, " +
                "        SUM(E.amount) AS totalAmount, " + // <-- SỬA DÒNG NÀY
                "        ROW_NUMBER() OVER (" +
                "            PARTITION BY strftime('%Y-%m', E.date) " +
                "            ORDER BY SUM(E.amount) DESC " +       // <-- SỬA DÒNG NÀY
                "        ) AS rn " +
                "    FROM " + TABLE_EXPENSE + " E " +
                "    JOIN " + TABLE_CATEGORY + " C ON E.categoryId = C.categoryId " +
                "    JOIN " + TABLE_USER + " U ON E.userId = U.userId " +
                "    WHERE " +
                "        U.role = ? " +
                "    GROUP BY " +
                "        budgetMonth, C.categoryId, C.name " +
                ") " +
                "SELECT " +
                "    budgetMonth, " +
                "    categoryId, " +
                "    name, " +
                "    totalAmount " + // <-- SỬA DÒNG NÀY
                "FROM RankedExpenses " +
                "WHERE " +
                "    rn <= 5 " +
                "ORDER BY " +
                "    budgetMonth DESC, totalAmount DESC"; // <-- SỬA DÒNG NÀY

        Cursor cursor = db.rawQuery(sql, new String[]{"STUDENT"});
        try {
            if (cursor.moveToFirst()) {
                do {
                    String month = cursor.getString(cursor.getColumnIndexOrThrow("budgetMonth"));
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("categoryId"));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                    // Sửa để lấy 'totalAmount' (kiểu double)
                    double amount = cursor.getDouble(cursor.getColumnIndexOrThrow("totalAmount"));

                    // Gọi constructor mới
                    list.add(new MonthlyCategoryReport(month, id, name, amount));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DBHelper_Report", "Error getTop5StudentCategoriesByMonth: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return list;
    }    /**
     * Lấy TẤT CẢ chi tiết chi tiêu cho một danh mục (categoryId) CỤ THỂ
     * TRONG MỘT THÁNG (budgetMonth) CỤ THỂ
     * VÀ chỉ của các user có role 'STUDENT'.
     * Dùng để "Xem chi tiết" (drill-down) từ báo cáo getTop5StudentCategoriesByMonth.
     *
     * @param categoryId ID của danh mục cần xem
     * @param budgetMonth Tháng cần xem (ví dụ: "2025-11")
     * @return Danh sách các Expense
     */
    public List<Expense> getStudentExpensesForCategoryByMonth(int categoryId, String budgetMonth) {
        List<Expense> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Tương tự, JOIN 2 bảng Expense và User
        // THÊM: Lọc theo tháng (dùng strftime('%Y-%m', E.date))
        String sql = "SELECT E.* FROM " + TABLE_EXPENSE + " E " +
                "JOIN " + TABLE_USER + " U ON E.userId = U.userId " +
                "WHERE E.categoryId = ? " +
                "  AND U.role = ? " +
                "  AND strftime('%Y-%m', E.date) = ? " + // <-- Lọc theo tháng
                "ORDER BY E.date DESC";

        String[] selectionArgs = {String.valueOf(categoryId), "STUDENT", budgetMonth};

        Cursor cursor = db.rawQuery(sql, selectionArgs);
        try {
            if (cursor.moveToFirst()) {
                do {
                    // Copy logic parsing từ các hàm getExpenses... khác
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("expenseId"));
                    String description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
                    double amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"));
                    String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                    String startDate = cursor.getString(cursor.getColumnIndexOrThrow("startDate"));
                    String endDate = cursor.getString(cursor.getColumnIndexOrThrow("endDate"));
                    int catId = cursor.getInt(cursor.getColumnIndexOrThrow("categoryId"));
                    boolean isRecurring = cursor.getInt(cursor.getColumnIndexOrThrow("isRecurring")) == 1;
                    int expenseUserId = cursor.getInt(cursor.getColumnIndexOrThrow("userId"));

                    list.add(new Expense(id, description, amount, date, startDate, endDate,
                            catId, isRecurring, expenseUserId));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DBHelper_Report", "Error getStudentExpensesForCategoryByMonth: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
        return list;
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROFILE_ACCOUNT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTIFICATION);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BUDGET);

        onCreate(db);
    }
}
