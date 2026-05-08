package com.moroccanholidays.app.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.moroccanholidays.app.R;
import com.moroccanholidays.app.data.model.Holiday;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HolidayAdapter extends RecyclerView.Adapter<HolidayAdapter.HolidayViewHolder> {

    private List<Holiday> holidays = new ArrayList<>();
    private final OnHolidayClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM yyyy", new Locale("ar"));

    public interface OnHolidayClickListener {
        void onFavoriteClick(Holiday holiday);
    }

    public HolidayAdapter(OnHolidayClickListener listener) {
        this.listener = listener;
    }

    public void setHolidays(List<Holiday> newHolidays) {
        this.holidays = newHolidays;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HolidayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_holiday, parent, false);
        return new HolidayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HolidayViewHolder holder, int position) {
        Holiday holiday = holidays.get(position);
        holder.bind(holiday);
    }

    @Override
    public int getItemCount() {
        return holidays.size();
    }

    class HolidayViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName;
        private final TextView tvDate;
        private final TextView tvCountdown;
        private final ImageView ivFavorite;
        private final Context context;

        public HolidayViewHolder(@NonNull View itemView) {
            super(itemView);
            context = itemView.getContext();
            tvName = itemView.findViewById(R.id.tv_name);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvCountdown = itemView.findViewById(R.id.tv_countdown);
            ivFavorite = itemView.findViewById(R.id.iv_favorite);

            ivFavorite.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onFavoriteClick(holidays.get(pos));
                }
            });
        }

        public void bind(Holiday holiday) {
            tvName.setText(holiday.getName());
            tvDate.setText(dateFormat.format(new Date(holiday.getDateMillis())));
            
            if (holiday.isFavorite()) {
                ivFavorite.setImageResource(R.drawable.ic_favorite);
            } else {
                ivFavorite.setImageResource(R.drawable.ic_favorite_border);
            }

            long diffMillis = holiday.getDateMillis() - System.currentTimeMillis();
            long days = diffMillis / (1000 * 60 * 60 * 24);

            if (days < 0) {
                // If past this year, calculate for next year
                Calendar cal = Calendar.getInstance();
                cal.setTimeInMillis(holiday.getDateMillis());
                cal.add(Calendar.YEAR, 1);
                diffMillis = cal.getTimeInMillis() - System.currentTimeMillis();
                days = diffMillis / (1000 * 60 * 60 * 24);
            }

            if (days == 0) {
                tvCountdown.setText(context.getString(R.string.today));
            } else {
                tvCountdown.setText(days + " " + context.getString(R.string.days_left));
            }
        }
    }
}
