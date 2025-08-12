package com.example.sachincem;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.bumptech.glide.Glide;

public class StdDetailsView extends DialogFragment {

    private static final String ARG_EVENT = "event";

    // UI components
    private TextView eventId, eventName, eventDate, eventTime, eventDescription, eventVenue;
    private ImageView eventImage;
    private Button btnClose;

    // Factory method to create a new instance with event data
    public static StdDetailsView newInstance(Event event) {
        StdDetailsView fragment = new StdDetailsView();
        Bundle args = new Bundle();
        args.putSerializable(ARG_EVENT, event);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.std_details_view, container, false);

        // Initialize UI components
        eventId = view.findViewById(R.id.eventId);
        eventName = view.findViewById(R.id.eventName);
        eventDate = view.findViewById(R.id.eventDate);
        eventTime = view.findViewById(R.id.eventTime);
        eventDescription = view.findViewById(R.id.eventDescription);
        eventVenue = view.findViewById(R.id.eventVenue);
        eventImage = view.findViewById(R.id.eventImage);
        btnClose = view.findViewById(R.id.btnClose);

        // Get event data from arguments
        if (getArguments() != null) {
            Event event = (Event) getArguments().getSerializable(ARG_EVENT);
            if (event != null) {
                eventId.setText("Event ID: " + (event.eventId != null ? event.eventId : "N/A"));
                eventName.setText(event.name != null ? event.name : "N/A");
                eventDate.setText(event.date != null ? event.date : "N/A");
                eventTime.setText(event.time != null ? event.time : "N/A");
                eventDescription.setText(event.description != null ? event.description : "N/A");
                eventVenue.setText(event.venue != null ? event.venue : "N/A");

                // Load image with Glide
                if (event.imageUrl != null && !event.imageUrl.isEmpty()) {
                    Glide.with(this)
                            .load(event.imageUrl)
                            .placeholder(R.drawable.ic_profile_placehold)
                            .into(eventImage);
                } else {
                    eventImage.setImageResource(R.drawable.ic_profile_placehold);
                }
            }
        }

        // Close button listener
        btnClose.setOnClickListener(v -> dismiss());

        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }
}