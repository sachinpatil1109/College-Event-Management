package com.example.sachincem;

import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EventAdaptersilder extends FirebaseRecyclerAdapter<Event, EventAdaptersilder.EventViewHolder> {

    public EventAdaptersilder(@NonNull FirebaseRecyclerOptions<Event> options) {
        super(options);
    }

    @Override
    protected void onBindViewHolder(@NonNull EventViewHolder holder, int position, @NonNull Event model) {
        // Bind event details to the UI components
        holder.eventName.setText(model.name != null ? model.name : "N/A");
//        holder.eventDate.setText(model.date != null ? model.date : "N/A");
//        holder.eventTime.setText(model.time != null ? model.time : "N/A");
        holder.eventVenue.setText(model.venue != null ? model.venue : "N/A");

        holder.btnExplore.setOnClickListener(v -> {
            // 1. Get the fragment's activity
            FragmentActivity activity = (FragmentActivity) holder.itemView.getContext();

            // 2. Create the new fragment
            std_event_fragment detailsFragment = new std_event_fragment();

            // 3. Replace the current fragment
            activity.getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, detailsFragment)
                    .addToBackStack(null) // Optional: allows back navigation
                    .commit();
        });

        // Calculate and display countdown
        long timeRemainingMillis = getTimeRemainingMillis(model.date, model.time);
        if (timeRemainingMillis > 0) {
            new CountDownTimer(timeRemainingMillis, 1000) {
                @Override
                public void onTick(long millisUntilFinished) {
                    holder.eventCountdown.setText("Starts in: " + formatTimeRemaining(millisUntilFinished));
                }

                @Override
                public void onFinish() {
                    holder.eventCountdown.setText("Event Started");
                }
            }.start();
        } else {
            holder.eventCountdown.setText("Event Started");
        }

        // Load event image
        if (model.imageUrl != null && !model.imageUrl.isEmpty()) {
            Glide.with(holder.eventImage.getContext())
                    .load(model.imageUrl)
                    .placeholder(R.drawable.ic_profile_placehold)
                    .into(holder.eventImage);
        } else {
            holder.eventImage.setImageResource(R.drawable.ic_profile_placehold);
        }
    }

    // Helper method to calculate remaining time
    private long getTimeRemainingMillis(String date, String time) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault());
            String dateTimeString = date + " " + time;
            Date eventDateTime = sdf.parse(dateTimeString);
            Date currentDateTime = new Date();
            if (eventDateTime != null && eventDateTime.after(currentDateTime)) {
                return eventDateTime.getTime() - currentDateTime.getTime();
            }
            return 0;
        } catch (ParseException e) {
            e.printStackTrace();
            return 0;
        }
    }

    // Helper method to format remaining time
    private String formatTimeRemaining(long millis) {
        long seconds = millis / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        seconds %= 60;
        minutes %= 60;
        hours %= 24;

        StringBuilder timeRemaining = new StringBuilder();
        if (days > 0) timeRemaining.append(days).append("d ");
        if (hours > 0 || days > 0) timeRemaining.append(hours).append("h ");
        if (minutes > 0 || hours > 0 || days > 0) timeRemaining.append(minutes).append("m ");
        timeRemaining.append(seconds).append("s");

        return timeRemaining.toString();
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event_slider, parent, false);
        return new EventViewHolder(view);
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {
        public View btnExplore;
        TextView eventName, eventVenue, eventCountdown;
        ImageView eventImage;

        public EventViewHolder(View itemView) {
            super(itemView);
            eventName = itemView.findViewById(R.id.eventName);
//            eventDate = itemView.findViewById(R.id.eventDate);
//            eventTime = itemView.findViewById(R.id.eventTime);
            btnExplore = itemView.findViewById(R.id.btnExplore);
            eventVenue = itemView.findViewById(R.id.eventVenue);
            eventImage = itemView.findViewById(R.id.eventImage);
            eventCountdown = itemView.findViewById(R.id.eventCountdown);
        }
    }
}