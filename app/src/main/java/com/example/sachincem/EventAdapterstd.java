package com.example.sachincem;

import android.content.Context;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EventAdapterstd extends FirebaseRecyclerAdapter<Event, EventAdapterstd.EventViewHolder> {

    private static final String TAG = "EventAdapterstd";

    public EventAdapterstd(@NonNull FirebaseRecyclerOptions<Event> options) {
        super(options);
    }

    @Override
    protected void onBindViewHolder(@NonNull EventViewHolder holder, int position, @NonNull Event model) {
        String eventId = model.eventId != null ? model.eventId : getRef(position).getKey();
        long timeRemainingMillis = getTimeRemainingMillis(model.date, model.time);

        holder.eventName.setText(model.name != null ? model.name : "N/A");
        holder.eventDate.setText(model.date != null ? model.date : "N/A");
        holder.eventTime.setText(model.time != null ? model.time : "N/A");
        holder.eventVenue.setText(model.venue != null ? model.venue : "N/A");
        holder.eventId.setText("ID: " + (eventId != null ? eventId : "N/A"));
        holder.eventAmount.setText("Amount: ₹" + (model.amount != null ? model.amount : "0.00"));

        if (timeRemainingMillis > 0) {
            new CountDownTimer(timeRemainingMillis, 1000) {
                @Override
                public void onTick(long millisUntilFinished) {
                    holder.eventCountdown.setText("Ends in: " + formatTimeRemaining(millisUntilFinished));
                    if (millisUntilFinished <= 24 * 60 * 60 * 1000) { // 24 hours
                        autoDownloadPass(eventId, model.name);
                    }
                }

                @Override
                public void onFinish() {
                    holder.eventCountdown.setText("Event Ended");
                    holder.btnRegister.setEnabled(false);
                }
            }.start();
        } else {
            holder.eventCountdown.setText("Event Ended");
            holder.btnRegister.setEnabled(false);
        }

        if (model.imageUrl != null && !model.imageUrl.isEmpty()) {
            Glide.with(holder.eventImage.getContext())
                    .load(model.imageUrl)
                    .placeholder(R.drawable.ic_profile_placehold)
                    .into(holder.eventImage);
        } else {
            holder.eventImage.setImageResource(R.drawable.ic_profile_placehold);
        }

        holder.eventId.setOnLongClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) v.getContext().getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Event ID", eventId);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(v.getContext(), "Event ID copied to clipboard", Toast.LENGTH_SHORT).show();
            return true;
        });

        holder.btnRegister.setOnClickListener(v -> {
            if (holder.itemView.getContext() instanceof FragmentActivity) {
                FragmentActivity activity = (FragmentActivity) holder.itemView.getContext();
                StdRegistorfrom registrationFragment = new StdRegistorfrom();
                Bundle bundle = new Bundle();
                bundle.putString("eventId", eventId);
                bundle.putString("eventName", model.name);
                bundle.putString("eventAmount", model.amount != null ? model.amount : "0.00");
                registrationFragment.setArguments(bundle);
                registrationFragment.show(activity.getSupportFragmentManager(), "RegistrationDialog");
                Log.d(TAG, "Register button clicked for event: " + eventId);
            } else {
                Log.e(TAG, "Context is not a FragmentActivity for Register button");
            }
        });

        holder.btnDetails.setOnClickListener(v -> {
            Log.d(TAG, "Details button clicked for event: " + eventId);
            try {
                if (holder.itemView.getContext() instanceof FragmentActivity) {
                    FragmentActivity activity = (FragmentActivity) holder.itemView.getContext();
                    if (model != null) {
                        StdDetailsView dialog = StdDetailsView.newInstance(model);
                        dialog.show(activity.getSupportFragmentManager(), "EventDetailsDialog");
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Error in btnDetails click: " + e.getMessage(), e);
            }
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

    private void autoDownloadPass(String eventId, String eventName) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            DatabaseReference regRef = FirebaseDatabase.getInstance().getReference("registrations").child(user.getUid());
            regRef.orderByChild("eventId").equalTo(eventId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    for (DataSnapshot data : snapshot.getChildren()) {
                        StudentRegistration reg = data.getValue(StudentRegistration.class);
                        if (reg != null && "Active".equalsIgnoreCase(reg.getActivationStatus())) {
                            std_register_fragment fragment = new std_register_fragment();
                            fragment.downloadPassToGallery(reg);
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "Error fetching registration for auto-download: " + error.getMessage());
                }
            });
        }
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.event_item_std, parent, false);
        return new EventViewHolder(view);
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView eventName, eventDate, eventVenue, eventTime, eventId, eventAmount, eventCountdown;
        Button btnRegister, btnDetails;
        ImageView eventImage;

        public EventViewHolder(View itemView) {
            super(itemView);
            eventName = itemView.findViewById(R.id.eventName);
            eventDate = itemView.findViewById(R.id.eventDate);
            eventTime = itemView.findViewById(R.id.eventTime);
            eventVenue = itemView.findViewById(R.id.eventVenue);
            eventImage = itemView.findViewById(R.id.eventImage);
            btnRegister = itemView.findViewById(R.id.btnRegister);
            btnDetails = itemView.findViewById(R.id.btnDetails);
            eventId = itemView.findViewById(R.id.eventId);
            eventAmount = itemView.findViewById(R.id.eventAmount);
            eventCountdown = itemView.findViewById(R.id.eventCountdown);
        }
    }
}