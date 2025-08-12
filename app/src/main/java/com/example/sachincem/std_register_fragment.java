package com.example.sachincem;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.media.MediaScannerConnection;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.MultiFormatWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class std_register_fragment extends Fragment {

    private RecyclerView studentRecyclerView;
    private TextView emptyStateTextView;
    private LinearLayout loadingContainer;
    private TextView loadingText;
    private PassAdapter adapter;
    private String studentEmail;
    private DatabaseReference registrationsRef;
    private ActivityResultLauncher<String> requestPermissionLauncher;
    private static final String TAG = "std_register_fragment";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_std_register, container, false);

        studentRecyclerView = view.findViewById(R.id.studentRecyclerView);
        emptyStateTextView = view.findViewById(R.id.emptyStateTextView);
        loadingContainer = view.findViewById(R.id.loadingContainer);
        loadingText = view.findViewById(R.id.loadingText);

        if (studentRecyclerView == null) {
            Log.e(TAG, "studentRecyclerView is null");
            Toast.makeText(getContext(), "Error initializing UI", Toast.LENGTH_SHORT).show();
            return view;
        }

        studentRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PassAdapter(new ArrayList<>());
        studentRecyclerView.setAdapter(adapter);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Log.e(TAG, "No user is logged in");
            Toast.makeText(getContext(), "Please log in to view your passes", Toast.LENGTH_LONG).show();
            // Optionally navigate back or to login screen
            requireActivity().finish();
            return view;
        }

        studentEmail = user.getEmail();
        if (studentEmail == null || studentEmail.isEmpty()) {
            Log.e(TAG, "User email is null or empty");
            Toast.makeText(getContext(), "Invalid user email", Toast.LENGTH_LONG).show();
            return view;
        }

        registrationsRef = FirebaseDatabase.getInstance().getReference("registrations").child(user.getUid());
        Log.d(TAG, "Logged-in student email: " + studentEmail);

        requestPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (isGranted) {
                Toast.makeText(getContext(), "Storage permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Storage permission denied", Toast.LENGTH_SHORT).show();
            }
        });

        loadStudentRegistrations();
        return view;
    }

    private void loadStudentRegistrations() {
        if (getActivity() == null || loadingContainer == null) {
            Log.e(TAG, "Activity or loadingContainer is null");
            return;
        }

        getActivity().runOnUiThread(() -> {
            loadingText.setText("Loading your passes...");
            loadingContainer.setVisibility(View.VISIBLE);
            studentRecyclerView.setVisibility(View.GONE);
            emptyStateTextView.setVisibility(View.GONE);
        });

        if (registrationsRef == null) {
            Log.e(TAG, "registrationsRef is null");
            getActivity().runOnUiThread(() -> {
                loadingContainer.setVisibility(View.GONE);
                Toast.makeText(getContext(), "Error initializing database", Toast.LENGTH_LONG).show();
            });
            return;
        }

        registrationsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<StudentRegistration> studentRegistrations = new ArrayList<>();
                for (DataSnapshot data : snapshot.getChildren()) {
                    StudentRegistration reg = data.getValue(StudentRegistration.class);
                    if (reg != null) {
                        reg.setKey(data.getKey());
                        if (!"Cash".equalsIgnoreCase(reg.getPaymentMode()) || "Active".equalsIgnoreCase(reg.getActivationStatus())) {
                            studentRegistrations.add(reg);
                        }
                    }
                }
                Log.d(TAG, "Found " + studentRegistrations.size() + " registrations for " + studentEmail);
                updateUI(studentRegistrations);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error loading registrations: " + error.getMessage());
                getActivity().runOnUiThread(() -> {
                    if (loadingContainer != null) {
                        loadingContainer.setVisibility(View.GONE);
                    }
                    Toast.makeText(getContext(), "Error loading data: " + error.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void updateUI(List<StudentRegistration> studentRegistrations) {
        if (getActivity() == null || loadingContainer == null || adapter == null) {
            Log.e(TAG, "Activity, loadingContainer, or adapter is null");
            return;
        }

        getActivity().runOnUiThread(() -> {
            loadingContainer.setVisibility(View.GONE);
            adapter.updateData(studentRegistrations);
            if (studentRegistrations.isEmpty()) {
                emptyStateTextView.setText("No passes found");
                emptyStateTextView.setVisibility(View.VISIBLE);
                studentRecyclerView.setVisibility(View.GONE);
            } else {
                emptyStateTextView.setVisibility(View.GONE);
                studentRecyclerView.setVisibility(View.VISIBLE);
            }
        });
    }

    public void downloadPassToGallery(StudentRegistration reg) {
        if (getContext() == null) {
            Log.e(TAG, "Context is null");
            return;
        }

        if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            return;
        }

        if ("Cash".equalsIgnoreCase(reg.getPaymentMode()) && !"Active".equalsIgnoreCase(reg.getActivationStatus())) {
            Toast.makeText(getContext(), "Pass not generated. Await admin confirmation for cash payment.", Toast.LENGTH_LONG).show();
            return;
        }

        getActivity().runOnUiThread(() -> {
            View passView = LayoutInflater.from(getContext()).inflate(R.layout.layout_pass_card, null);
            bindPassView(passView, reg);

            int width = 1080; // Match passview.jpeg dimensions
            int height = 1920; // Match passview.jpeg dimensions
            passView.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
            passView.layout(0, 0, width, height);

            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            passView.draw(canvas);

            String fileName = "Pass_" + reg.getEventId() + "_" + System.currentTimeMillis() + ".png";
            File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), fileName);
            try (FileOutputStream out = new FileOutputStream(file)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
                MediaScannerConnection.scanFile(getContext(), new String[]{file.getAbsolutePath()}, null, null);
                Log.d(TAG, "Pass downloaded to: " + file.getAbsolutePath());
                Toast.makeText(getContext(), "Pass downloaded to gallery", Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                Log.e(TAG, "Error saving pass: " + e.getMessage());
                Toast.makeText(getContext(), "Error downloading pass: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private Bitmap generateQRCode(String text, int width, int height) {
        try {
            MultiFormatWriter writer = new MultiFormatWriter();
            BitMatrix bitMatrix = writer.encode(text, BarcodeFormat.QR_CODE, width, height);
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    bitmap.setPixel(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
                }
            }
            return bitmap;
        } catch (WriterException e) {
            Log.e(TAG, "Error generating QR code: " + e.getMessage());
            return null;
        }
    }

    private void bindPassView(View passView, StudentRegistration reg) {
        if (passView == null) {
            Log.e(TAG, "passView is null");
            return;
        }

        TextView eventName = passView.findViewById(R.id.passEventName);
        TextView studentName = passView.findViewById(R.id.passStudentName);
        TextView email = passView.findViewById(R.id.passEmail);
        TextView timestamp = passView.findViewById(R.id.passTimestamp);
        ImageView eventImage = passView.findViewById(R.id.passEventImage);
        TextView phoneNumber = passView.findViewById(R.id.phoneNumber);
        TextView studentClass = passView.findViewById(R.id.Class);
        TextView branch = passView.findViewById(R.id.Branch);
        TextView paymentMode = passView.findViewById(R.id.Pmode);
        TextView activationStatus = passView.findViewById(R.id.passActivationStatus);
        TextView eventStatus = passView.findViewById(R.id.passEventStatus);
        ImageView downloadIcon = passView.findViewById(R.id.downloadIcon);
        ImageView qrCodeImage = passView.findViewById(R.id.qrCodeImage);

        if (eventName == null || studentName == null || email == null || timestamp == null ||
                eventImage == null || phoneNumber == null || studentClass == null || branch == null ||
                paymentMode == null || activationStatus == null || eventStatus == null ||
                downloadIcon == null || qrCodeImage == null) {
            Log.e(TAG, "One or more views in passView are null");
            return;
        }

        eventName.setText(reg.getEventName());
        studentName.setText(reg.getStudentName());
        email.setText(reg.getEmail());
        timestamp.setText(reg.getTimestamp());
        phoneNumber.setText(reg.getPhone());
        studentClass.setText(reg.getStudentClass());
        branch.setText(reg.getBranch());
        paymentMode.setText(reg.getPaymentMode());
        activationStatus.setText(reg.getActivationStatus());
        eventStatus.setText((isEventClosed(reg.getEventEndTime()) ? "Closed" : "Active"));

        DatabaseReference eventsRef = FirebaseDatabase.getInstance().getReference("events").child(reg.getEventId());
        eventsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Event event = snapshot.getValue(Event.class);
                if (event != null && event.imageUrl != null && !event.imageUrl.isEmpty()) {
                    Glide.with(getContext())
                            .load(event.imageUrl)
                            .placeholder(R.drawable.ic_profile_placehold)
                            .error(R.drawable.ic_profile_placehold)
                            .into(eventImage);
                } else {
                    eventImage.setImageResource(R.drawable.ic_profile_placehold);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error fetching event details: " + error.getMessage());
                eventImage.setImageResource(R.drawable.ic_profile_placehold);
            }
        });

        String qrData = reg.getEventId() + "_" + reg.getEmail();
        Bitmap qrCodeBitmap = generateQRCode(qrData, 200, 200);
        if (qrCodeBitmap != null) {
            qrCodeImage.setImageBitmap(qrCodeBitmap);
        }

        downloadIcon.setOnClickListener(v -> downloadPassToGallery(reg));
    }

    private boolean isEventClosed(String eventEndTime) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            Date endTime = sdf.parse(eventEndTime);
            Date currentTime = new Date();
            return currentTime.after(endTime);
        } catch (Exception e) {
            Log.e(TAG, "Error parsing event end time: " + e.getMessage());
            return false;
        }
    }

    public void registerStudent(StudentRegistration reg) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Log.e(TAG, "User not authenticated");
            Toast.makeText(getContext(), "Please log in to register", Toast.LENGTH_LONG).show();
            return;
        }

        String key = registrationsRef.push().getKey();
        Log.d(TAG, "Generated key: " + key);
        if (key != null) {
            reg.setKey(key);
            registrationsRef.child(key).setValue(reg)
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "Registration successful for: " + reg.getEmail());
                        Toast.makeText(getContext(), "Registration successful! Await admin confirmation for cash payment.", Toast.LENGTH_SHORT).show();
                        loadStudentRegistrations();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error registering student: " + e.getMessage());
                        Toast.makeText(getContext(), "Registration failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        } else {
            Log.e(TAG, "Failed to generate key");
            Toast.makeText(getContext(), "Failed to generate key", Toast.LENGTH_LONG).show();
        }
    }

    class PassAdapter extends RecyclerView.Adapter<PassAdapter.PassViewHolder> {
        private List<StudentRegistration> registrations;

        PassAdapter(List<StudentRegistration> registrations) {
            this.registrations = registrations;
        }

        @NonNull
        @Override
        public PassViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_pass_card, parent, false);
            return new PassViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull PassViewHolder holder, int position) {
            StudentRegistration reg = registrations.get(position);
            holder.eventName.setText(reg.getEventName());
            holder.studentName.setText(reg.getStudentName());
            holder.email.setText(reg.getEmail());
            holder.timestamp.setText(reg.getTimestamp());
            holder.phonenumber.setText(reg.getPhone());
            holder.studentClass.setText(reg.getStudentClass());
            holder.branch.setText(reg.getBranch());
            holder.paymentMode.setText(reg.getPaymentMode());
            holder.activationStatus.setText(reg.getActivationStatus());
            holder.eventStatus.setText((isEventClosed(reg.getEventEndTime()) ? "Closed" : "Active"));

            if ("Active".equalsIgnoreCase(reg.getActivationStatus())) {
                holder.activationStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.holo_green_dark));
            } else if ("Pending".equalsIgnoreCase(reg.getActivationStatus())) {
                holder.activationStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.holo_orange_dark));
            } else {
                holder.activationStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.holo_red_dark));
            }

            DatabaseReference eventsRef = FirebaseDatabase.getInstance().getReference("events").child(reg.getEventId());
            eventsRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    Event event = snapshot.getValue(Event.class);
                    if (event != null && event.imageUrl != null && !event.imageUrl.isEmpty()) {
                        Glide.with(holder.eventImage.getContext())
                                .load(event.imageUrl)
                                .placeholder(R.drawable.ic_profile_placehold)
                                .error(R.drawable.ic_profile_placehold)
                                .into(holder.eventImage);
                    } else {
                        holder.eventImage.setImageResource(R.drawable.ic_profile_placehold);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "Error fetching event details: " + error.getMessage());
                    holder.eventImage.setImageResource(R.drawable.ic_profile_placehold);
                }
            });

            String qrData = reg.getEventId() + "_" + reg.getEmail();
            Bitmap qrCodeBitmap = generateQRCode(qrData, 200, 200);
            if (qrCodeBitmap != null) {
                holder.qrCodeImage.setImageBitmap(qrCodeBitmap);
            }

            holder.downloadIcon.setOnClickListener(v -> downloadPassToGallery(reg));
        }

        @Override
        public int getItemCount() {
            return registrations.size();
        }

        void updateData(List<StudentRegistration> newRegistrations) {
            this.registrations.clear();
            this.registrations.addAll(newRegistrations);
            notifyDataSetChanged();
        }

        class PassViewHolder extends RecyclerView.ViewHolder {
            TextView eventName, studentName, email, timestamp, phonenumber, studentClass, branch, paymentMode, activationStatus, eventStatus;
            ImageView eventImage, downloadIcon, qrCodeImage;

            PassViewHolder(View itemView) {
                super(itemView);
                eventName = itemView.findViewById(R.id.passEventName);
                studentName = itemView.findViewById(R.id.passStudentName);
                email = itemView.findViewById(R.id.passEmail);
                timestamp = itemView.findViewById(R.id.passTimestamp);
                eventImage = itemView.findViewById(R.id.passEventImage);
                phonenumber = itemView.findViewById(R.id.phoneNumber);
                studentClass = itemView.findViewById(R.id.Class);
                branch = itemView.findViewById(R.id.Branch);
                paymentMode = itemView.findViewById(R.id.Pmode);
                activationStatus = itemView.findViewById(R.id.passActivationStatus);
                eventStatus = itemView.findViewById(R.id.passEventStatus);
                downloadIcon = itemView.findViewById(R.id.downloadIcon);
                qrCodeImage = itemView.findViewById(R.id.qrCodeImage);
            }
        }
    }
}