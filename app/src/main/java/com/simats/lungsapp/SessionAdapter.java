package com.simats.lungsapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.simats.lungsapp.data.TrainingSessionEntity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SessionAdapter extends RecyclerView.Adapter<SessionAdapter.ViewHolder> {

    private List<TrainingSessionEntity> sessions;
    private OnSessionClickListener listener;

    public interface OnSessionClickListener {
        void onSessionClick(TrainingSessionEntity session);
    }

    public SessionAdapter(List<TrainingSessionEntity> sessions, OnSessionClickListener listener) {
        this.sessions = sessions;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_session, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TrainingSessionEntity session = sessions.get(position);

        // Format date
        String dateStr = formatDate(session.timestamp);
        holder.tvDate.setText(dateStr);

        // Cycles badge
        holder.tvCyclesBadge.setText(session.completedCycles + "/" + session.totalCycles);

        // Duration
        int min = session.sessionDurationSec / 60;
        int sec = session.sessionDurationSec % 60;
        if (min > 0) {
            holder.tvDuration.setText(min + " min " + sec + "s");
        } else {
            holder.tvDuration.setText(sec + " sec");
        }

        // Breaths
        holder.tvBreaths.setText(String.valueOf(session.breathCount));

        // Click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onSessionClick(session);
        });
    }

    @Override
    public int getItemCount() {
        return sessions.size();
    }

    private String formatDate(long timestamp) {
        // Display absolute real date time instead of relative "Today/Yesterday"
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvCyclesBadge, tvDuration, tvBreaths;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvCyclesBadge = itemView.findViewById(R.id.tv_cycles_badge);
            tvDuration = itemView.findViewById(R.id.tv_duration);
            tvBreaths = itemView.findViewById(R.id.tv_breaths);
        }
    }
}
