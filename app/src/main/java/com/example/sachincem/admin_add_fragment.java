package com.example.sachincem;

import android.Manifest;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.Locale;

public class admin_add_fragment extends Fragment {
    private EditText eventId, eventName, eventDate, eventTime, eventVenue, eventAmount, eventDescription;
    private Button btnAddEvent, btnDeleteEvent, btnUpdateEvent, btnUploadImage;
    private ImageView eventImageView;
    private DatabaseReference databaseReference;

    private static final int IMAGE_REQUEST_CODE = 100;
    private static final int REQUEST_CODE_STORAGE_PERMISSION = 101;
    private String cloudinaryImageUrl = null;

    public admin_add_fragment() {}

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initializeCloudinary();
    }

    private void initializeCloudinary() {
        try {
            Map<String, String> config = new HashMap<>();
            config.put("cloud_name", "darofs0d2");
            config.put("api_key", "669616626184638");
            config.put("api_secret", "WJ8D4i02apAyxnAGoY1GhAxcEc4");
            MediaManager.init(requireContext(), config);
        } catch (Exception e) {
            Toast.makeText(getActivity(), "Cloudinary initialization failed", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_admin_add, container, false);

        initializeViews(rootView);
        setupPermissions();
        setupButtonListeners();

        return rootView;
    }

    private void initializeViews(View rootView) {
        eventId = rootView.findViewById(R.id.eventId);
        eventName = rootView.findViewById(R.id.eventName);
        eventDate = rootView.findViewById(R.id.eventDate);
        eventTime = rootView.findViewById(R.id.eventTime);
        eventVenue = rootView.findViewById(R.id.eventVenue);
        eventAmount = rootView.findViewById(R.id.eventAmount);
        eventDescription = rootView.findViewById(R.id.eventDescription);
        btnAddEvent = rootView.findViewById(R.id.btnAddEvent);
        btnDeleteEvent = rootView.findViewById(R.id.btnDeleteEvent);
        btnUpdateEvent = rootView.findViewById(R.id.btnUpdateEvent);
        btnUploadImage = rootView.findViewById(R.id.btnUploadImage);
        eventImageView = rootView.findViewById(R.id.imgEventImage);

        databaseReference = FirebaseDatabase.getInstance().getReference("events");
    }

    private void setupPermissions() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(),
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                    REQUEST_CODE_STORAGE_PERMISSION);
        }
    }

    private void setupButtonListeners() {
        btnAddEvent.setOnClickListener(v -> addEvent());
        btnDeleteEvent.setOnClickListener(v -> deleteEvent());
        btnUpdateEvent.setOnClickListener(v -> updateEvent());
        btnUploadImage.setOnClickListener(v -> openImageChooser());

        eventId.setOnClickListener(v -> copyEventId());
        eventId.setOnLongClickListener(v -> {
            copyEventId();
            return true;
        });
    }

    private void openImageChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, IMAGE_REQUEST_CODE);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == getActivity().RESULT_OK && requestCode == IMAGE_REQUEST_CODE && data != null) {
            Uri selectedImageUri = data.getData();
            uploadImageToCloudinary(selectedImageUri);
        }
    }

    private void uploadImageToCloudinary(Uri imageUri) {
        try {
            ContentResolver contentResolver = requireActivity().getContentResolver();
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(contentResolver, imageUri);
            eventImageView.setImageBitmap(bitmap);

            MediaManager.get().upload(imageUri)
                    .unsigned("event_app_upload")
                    .option("folder", "event_Img")
                    .callback(new UploadCallback() {
                        @Override
                        public void onStart(String requestId) {
                            showToast("Upload started...");
                        }

                        @Override
                        public void onProgress(String requestId, long bytes, long totalBytes) {}

                        @Override
                        public void onSuccess(String requestId, Map resultData) {
                            cloudinaryImageUrl = (String) resultData.get("url");
                            Log.d("Cloudinary", "Upload success. Secure URL: " + cloudinaryImageUrl);

                            if (cloudinaryImageUrl != null && !cloudinaryImageUrl.startsWith("http")) {
                                cloudinaryImageUrl = "https://" + cloudinaryImageUrl;
                            }

                            showToast("Image uploaded successfully");
                        }

                        @Override
                        public void onError(String requestId, ErrorInfo error) {
                            showToast("Upload failed: " + error.getDescription());
                            Log.e("Cloudinary", "Upload error: " + error.getDescription());
                        }

                        @Override
                        public void onReschedule(String requestId, ErrorInfo error) {
                            showToast("Upload rescheduled");
                        }
                    })
                    .dispatch();
        } catch (IOException e) {
            showToast("Error processing image");
            Log.e("Cloudinary", "Image processing error", e);
        }
    }

    private void deleteImageFromCloudinary(String imageUrl) {
        if (imageUrl != null && !imageUrl.isEmpty()) {
            try {
                String publicId = imageUrl.substring(imageUrl.lastIndexOf("/") + 1, imageUrl.lastIndexOf("."));
                MediaManager.get().getCloudinary().uploader().destroy(publicId, null);
                Log.d("Cloudinary", "Image deleted: " + publicId);
            } catch (Exception e) {
                Log.e("Cloudinary", "Error deleting image", e);
            }
        }
    }

    private void showToast(String message) {
        requireActivity().runOnUiThread(() ->
                Toast.makeText(getActivity(), message, Toast.LENGTH_SHORT).show());
    }

    private void copyEventId() {
        String id = eventId.getText().toString().trim();
        if (!id.isEmpty()) {
            ClipboardManager clipboard = (ClipboardManager) requireActivity().getSystemService(Context.CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(ClipData.newPlainText("Event ID", id));
            showToast("Event ID Copied!");
        } else {
            showToast("No Event ID to copy!");
        }
    }

    private String generateRandomEventId() {
        Random random = new Random();
        int newEventId;
        do {
            newEventId = random.nextInt(9000) + 1000;
        } while (isEventIdExists(String.valueOf(newEventId)));
        return String.valueOf(newEventId);
    }

    private boolean isEventIdExists(String eventId) {
        final boolean[] exists = {false};
        databaseReference.child(eventId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                exists[0] = snapshot.exists();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                exists[0] = false;
            }
        });
        try {
            Thread.sleep(200); // Note: This is not ideal; consider using a callback instead
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return exists[0];
    }

    private void addEvent() {
        String name = eventName.getText().toString().trim();
        String date = eventDate.getText().toString().trim();
        String time = eventTime.getText().toString().trim();
        String venue = eventVenue.getText().toString().trim();
        String amount = eventAmount.getText().toString().trim();
        String description = eventDescription.getText().toString().trim();

        if (name.isEmpty() || date.isEmpty() || time.isEmpty() || venue.isEmpty() || amount.isEmpty() || description.isEmpty()) {
            showToast("All fields are required");
            return;
        }

        if (!isValidTimeFormat(time) || !isValidDateFormat(date) || !isValidAmount(amount)) {
            return;
        }

        if (cloudinaryImageUrl == null) {
            showToast("Please upload an image first");
            return;
        }

        String newEventId = generateRandomEventId();
        eventId.setText(newEventId);

        Event event = new Event(newEventId, name, date, time, venue, description, cloudinaryImageUrl, amount);

        databaseReference.child(newEventId).setValue(event)
                .addOnSuccessListener(aVoid -> {
                    showToast("Event Added with ID: " + newEventId);
                    Log.d("Firebase", "Event added with image URL: " + cloudinaryImageUrl);
                    clearFields();
                    notifyParent();
                })
                .addOnFailureListener(e -> {
                    showToast("Failed to add event: " + e.getMessage());
                    Log.e("Firebase", "Add event failed", e);
                });
    }

    private boolean isValidTimeFormat(String time) {
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        timeFormat.setLenient(false);
        try {
            timeFormat.parse(time);
            return true;
        } catch (ParseException e) {
            showToast("Invalid time format. Use HH:MM AM/PM (e.g., 02:00 PM)");
            return false;
        }
    }

    private boolean isValidDateFormat(String date) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        dateFormat.setLenient(false);
        try {
            dateFormat.parse(date);
            return true;
        } catch (ParseException e) {
            showToast("Invalid date format. Use YYYY-MM-DD (e.g., 2025-03-29)");
            return false;
        }
    }

    private boolean isValidAmount(String amount) {
        try {
            double value = Double.parseDouble(amount);
            if (value < 0) {
                showToast("Amount cannot be negative");
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            showToast("Invalid amount format. Use numbers only (e.g., 10.99)");
            return false;
        }
    }

    private void deleteEvent() {
        String id = eventId.getText().toString().trim();
        if (id.isEmpty()) {
            showToast("Please enter Event ID to delete");
            return;
        }

        databaseReference.child(id).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().exists()) {
                new AlertDialog.Builder(requireActivity())
                        .setTitle("Delete Event")
                        .setMessage("Are you sure you want to delete this event?")
                        .setPositiveButton("Yes", (dialog, which) -> performDelete(id))
                        .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                        .show();
            } else {
                showToast("Event not found");
            }
        });
    }

    private void performDelete(String id) {
        databaseReference.child(id).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().exists()) {
                Event event = task.getResult().getValue(Event.class);
                if (event != null && event.imageUrl != null) {
                    deleteImageFromCloudinary(event.imageUrl);
                }

                databaseReference.child(id).removeValue()
                        .addOnSuccessListener(aVoid -> {
                            showToast("Event Deleted");
                            clearFields();
                            notifyParent();
                        })
                        .addOnFailureListener(e -> showToast("Delete failed"));
            }
        });
    }

    private void updateEvent() {
        String id = eventId.getText().toString().trim();
        if (id.isEmpty()) {
            showToast("Please enter Event ID to update");
            return;
        }

        String name = eventName.getText().toString().trim();
        String date = eventDate.getText().toString().trim();
        String time = eventTime.getText().toString().trim();
        String venue = eventVenue.getText().toString().trim();
        String amount = eventAmount.getText().toString().trim();
        String description = eventDescription.getText().toString().trim();

        if (!time.isEmpty() && !isValidTimeFormat(time)) return;
        if (!date.isEmpty() && !isValidDateFormat(date)) return;
        if (!amount.isEmpty() && !isValidAmount(amount)) return;

        databaseReference.child(id).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().exists()) {
                Map<String, Object> updates = new HashMap<>();
                if (!name.isEmpty()) updates.put("name", name);
                if (!date.isEmpty()) updates.put("date", date);
                if (!time.isEmpty()) updates.put("time", time);
                if (!venue.isEmpty()) updates.put("venue", venue);
                if (!amount.isEmpty()) updates.put("amount", amount);
                if (!description.isEmpty()) updates.put("description", description);
                if (cloudinaryImageUrl != null) updates.put("imageUrl", cloudinaryImageUrl);

                if (updates.isEmpty()) {
                    showToast("No changes to update");
                    return;
                }

                databaseReference.child(id).updateChildren(updates)
                        .addOnSuccessListener(aVoid -> {
                            showToast("Event Updated");
                            clearFields();
                            notifyParent();
                        })
                        .addOnFailureListener(e -> showToast("Update failed"));
            } else {
                showToast("Event not found");
            }
        });
    }

    private void notifyParent() {
        if (getActivity() instanceof RefreshListener) {
            ((RefreshListener) getActivity()).onEventListUpdated();
        }
    }

    private void clearFields() {
        eventId.setText("");
        eventName.setText("");
        eventDate.setText("");
        eventTime.setText("");
        eventVenue.setText("");
        eventAmount.setText("");
        eventDescription.setText("");
        cloudinaryImageUrl = null;
        eventImageView.setImageDrawable(null);
    }

    public interface RefreshListener {
        void onEventListUpdated();
    }
}