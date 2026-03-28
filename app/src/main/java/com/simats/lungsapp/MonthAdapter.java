package com.simats.lungsapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MonthAdapter extends RecyclerView.Adapter<MonthAdapter.ViewHolder> {

    private List<MonthItem> months;
    private OnMonthClickListener listener;

    public interface OnMonthClickListener {
        void onMonthClick(MonthItem month);
    }

    public static class MonthItem {
        public String monthYearStr;    // e.g. "October 2023"
        public int sessionCount;
        public int averageScore;       // 0-100 score based on completion rate
        public long sortTimestamp;     // Used for sorting backwards
        
        public MonthItem(String monthYearStr, int sessionCount, int averageScore, long sortTimestamp) {
            this.monthYearStr = monthYearStr;
            this.sessionCount = sessionCount;
            this.averageScore = averageScore;
            this.sortTimestamp = sortTimestamp;
        }
    }

    public MonthAdapter(List<MonthItem> months, OnMonthClickListener listener) {
        this.months = months;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Reuse the card logic from the old XML
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_month_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MonthItem item = months.get(position);

        holder.tvTitle.setText(item.monthYearStr);
        holder.tvSessionCount.setText(item.sessionCount + " sessions");
        holder.tvScore.setText(String.valueOf(item.averageScore));

        // Click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onMonthClick(item);
        });
    }

    @Override
    public int getItemCount() {
        return months.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSessionCount, tvScore;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.title);
            tvSessionCount = itemView.findViewById(R.id.session_count);
            tvScore = itemView.findViewById(R.id.average_score);
        }
    }
}
