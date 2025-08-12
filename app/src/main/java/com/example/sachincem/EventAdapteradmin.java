package com.example.sachincem;

import android.content.Context;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EventAdapteradmin extends FirebaseRecyclerAdapter<Event, EventAdapteradmin.EventViewHolder> {

    private DatabaseReference databaseReference;

    public EventAdapteradmin(@NonNull FirebaseRecyclerOptions<Event> options) {
        super(options);
        databaseReference = FirebaseDatabase.getInstance().getReference("events");
    }

    @Override
    protected void onBindViewHolder(@NonNull EventViewHolder holder, int position, @NonNull Event model) {
        String eventId = getRef(position).getKey();

        // Calculate time remaining and start countdown
        long timeRemainingMillis = getTimeRemainingMillis(model.date, model.time);
        if (timeRemainingMillis <= 0) {
            databaseReference.child(eventId).removeValue()
                    .addOnSuccessListener(aVoid -> Toast.makeText(holder.itemView.getContext(), "Event " + eventId + " has ended and was removed", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(holder.itemView.getContext(), "Failed to remove ended event", Toast.LENGTH_SHORT).show());
            return;
        }

        // Bind event details
        holder.eventName.setText(model.name);
        holder.eventDate.setText(model.date);
        holder.eventTime.setText(model.time);
        holder.eventDescription.setText(model.description);
        holder.eventVenue.setText(model.venue);
        holder.eventId.setText("Event ID: " + eventId);
        holder.eventAmount.setText("Amount: ₹" + (model.amount != null ? model.amount : "0.00"));

        if (model.imageUrl != null && !model.imageUrl.isEmpty()) {
            Glide.with(holder.eventImage.getContext())
                    .load(model.imageUrl)
                    .placeholder(R.drawable.ic_profile_placehold)
                    .into(holder.eventImage);
        } else {
            holder.eventImage.setImageResource(R.drawable.ic_profile_placehold);
        }

        // Start countdown timer
        new CountDownTimer(timeRemainingMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                holder.eventCountdown.setText("Ends in: " + formatTimeRemaining(millisUntilFinished));
            }

            @Override
            public void onFinish() {
                holder.eventCountdown.setText("Event Ended");
                databaseReference.child(eventId).removeValue()
                        .addOnSuccessListener(aVoid -> Toast.makeText(holder.itemView.getContext(), "Event " + eventId + " has ended and was removed", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e -> Toast.makeText(holder.itemView.getContext(), "Failed to remove ended event", Toast.LENGTH_SHORT).show());
            }
        }.start();

        holder.eventId.setOnLongClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) v.getContext().getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Event ID", eventId);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(v.getContext(), "Event ID copied to clipboard", Toast.LENGTH_SHORT).show();
            return true;
        });
    }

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
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.event_item_admin, parent, false);
        return new EventViewHolder(view);
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView eventName, eventDate, eventVenue, eventTime, eventDescription, eventId, eventCountdown, eventAmount;
        ImageView eventImage;

        public EventViewHolder(View itemView) {
            super(itemView);
            eventName = itemView.findViewById(R.id.eventName);
            eventDate = itemView.findViewById(R.id.eventDate);
            eventTime = itemView.findViewById(R.id.eventTime);
            eventDescription = itemView.findViewById(R.id.eventDescription);
            eventVenue = itemView.findViewById(R.id.eventVenue);
            eventId = itemView.findViewById(R.id.eventId);
            eventImage = itemView.findViewById(R.id.eventImage);
            eventCountdown = itemView.findViewById(R.id.eventCountdown);
            eventAmount = itemView.findViewById(R.id.eventAmount);
        }
    }
}