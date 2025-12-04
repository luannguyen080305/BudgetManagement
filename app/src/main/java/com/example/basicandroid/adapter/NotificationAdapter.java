package com.example.basicandroid.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.Category;
import com.example.basicandroid.model.Notification;
import com.example.basicandroid.view.ViewDetailsNotificationActivity;
// (Import các Activity khác nếu cần, ví dụ: ViewBudgetDetailsActivity)

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

    private List<Notification> notificationList;
    private DBHelper dbHelper;
    private Context context;

    public NotificationAdapter(Context context, List<Notification> notificationList, DBHelper dbHelper) {
        this.context = context;
        this.notificationList = notificationList;
        this.dbHelper = dbHelper;
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_item_notification, parent, false);
        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        Notification notification = notificationList.get(position);

        // Lấy thông tin từ CSDL
        Category category = dbHelper.getCategoryById(notification.getCategoryId());
        String categoryName = (category != null) ? category.getName() : "Unknown";

        // Định dạng ngày
        String formattedDate = "";
        try {
            long millis = Long.parseLong(notification.getDate());
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            formattedDate = sdf.format(new Date(millis));
        } catch (Exception e) {
            formattedDate = "Unknown date";
        }

        // Điền dữ liệu vào Views
        holder.tvNotificationId.setText("#" + notification.getId());
        holder.tvNotificationMessage.setText(notification.getMessage());
        holder.tvNotificationCategory.setText(categoryName);
        holder.tvNotificationDate.setText(formattedDate);

        // Ẩn/Hiện huy hiệu "NEW"
        if (notification.isRead()) {
            holder.badgeNew.setVisibility(View.GONE);
        } else {
            holder.badgeNew.setVisibility(View.VISIBLE);
        }

        // Xử lý click (Ví dụ: Mở màn hình chi tiết ngân sách)
        holder.btnViewDetails.setOnClickListener(v -> {
            // Đánh dấu là đã đọc
            dbHelper.markNotificationAsRead(notification.getId(), notification.getUserId());
            notification.setRead(true); // Cập nhật trạng thái trong bộ nhớ
            notifyItemChanged(position); // Vẽ lại item này (sẽ ẩn "NEW")

            // TODO: Mở Activity chi tiết ngân sách (nếu có)
             Intent intent = new Intent(context, ViewDetailsNotificationActivity.class);
             intent.putExtra("USER_ID", notification.getUserId());
             intent.putExtra("CATEGORY_ID", notification.getCategoryId());
             intent.putExtra("BUDGET_MONTH", notification.getBudgetMonth());
             context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    // ViewHolder
    public static class NotificationViewHolder extends RecyclerView.ViewHolder {
        TextView tvNotificationId, tvNotificationTitle, tvNotificationMessage, tvNotificationCategory, tvNotificationDate;
        LinearLayout badgeNew, btnViewDetails;

        public NotificationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNotificationId = itemView.findViewById(R.id.tvNotificationId);
            tvNotificationTitle = itemView.findViewById(R.id.tvNotificationTitle);
            tvNotificationMessage = itemView.findViewById(R.id.tvNotificationMessage);
            tvNotificationCategory = itemView.findViewById(R.id.tvNotificationCategory);
            tvNotificationDate = itemView.findViewById(R.id.tvNotificationDate);
            badgeNew = itemView.findViewById(R.id.badgeNew);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
        }
    }
}