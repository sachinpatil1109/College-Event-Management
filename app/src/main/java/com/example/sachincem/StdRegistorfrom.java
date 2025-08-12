package com.example.sachincem;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.GeneralSecurityException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StdRegistorfrom extends DialogFragment {

    private TextView eventNameTextView, studentEmailTextView;
    private EditText studentNameEditText, phoneNumberEditText;
    private RadioGroup paymentModeGroup, classRadioGroup; // Added classRadioGroup
    private RadioButton radioCash, radioOnline, radioFE, radioSE, radioTE, radioBE; // Added class radio buttons
    private Button btnSubmit, btnCancel;
    private Spinner branchSpinner; // Added branchSpinner
    private String eventId, eventName, studentEmail;
    private DatabaseReference eventsRef, registrationsRef;
    private boolean hasPaymentAttempted = false;

    private static final String SPREADSHEET_ID = "1e1n9extK8szHA_ZI_Bjba0joUsjPPuMQq1IuICdjXCI";
    private static final String TAG = "StdRegistorfrom";
    private static final String UPI_ID = "8855011823@ybl"; // Replace with your valid UPI ID

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.std_registration_from, container, false);

        eventNameTextView = view.findViewById(R.id.eventName);
        studentEmailTextView = view.findViewById(R.id.studentEmail);
        studentNameEditText = view.findViewById(R.id.studentName);
        phoneNumberEditText = view.findViewById(R.id.phoneNumber);
        branchSpinner = view.findViewById(R.id.branchSpinner); // Initialized Spinner
        classRadioGroup = view.findViewById(R.id.classRadioGroup); // Initialized RadioGroup for class
        paymentModeGroup = view.findViewById(R.id.paymentModeGroup);
        radioCash = view.findViewById(R.id.radioCash);
        radioOnline = view.findViewById(R.id.radioOnline);
        radioFE = view.findViewById(R.id.radioFE);
        radioSE = view.findViewById(R.id.radioSE);
        radioTE = view.findViewById(R.id.radioTE);
        radioBE = view.findViewById(R.id.radioBE);
        btnSubmit = view.findViewById(R.id.btnSubmit);
        btnCancel = view.findViewById(R.id.btnCancel);

        if (getArguments() != null) {
            eventId = getArguments().getString("eventId");
            eventName = getArguments().getString("eventName");
            eventNameTextView.setText(eventName);
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            studentEmail = user.getEmail();
            Log.d(TAG, "Logged-in student UID: " + user.getUid() + ", Email: " + studentEmail);
            studentEmailTextView.setText(studentEmail);
            eventsRef = FirebaseDatabase.getInstance().getReference("events").child(eventId);
            registrationsRef = FirebaseDatabase.getInstance().getReference("registrations").child(user.getUid());
        } else {
            Log.e(TAG, "No user is logged in");
            studentEmailTextView.setText("Not logged in");
            Toast.makeText(getContext(), "Please log in to register for an event", Toast.LENGTH_LONG).show();
            dismiss();
            return view;
        }

        // Setup Spinner for Branch
        String[] branchOptions = {"Computer", "E&TC", "Mechanical", "Electrical", "Civil"};
        ArrayAdapter<String> branchAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, branchOptions);
        branchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        branchSpinner.setAdapter(branchAdapter);
        branchSpinner.setSelection(0); // Default to "Computer"

        paymentModeGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioOnline) {
                if (areFieldsFilled()) {
                    showPaymentDialog();
                } else {
                    Toast.makeText(getContext(), "Please fill all details", Toast.LENGTH_SHORT).show();
                    paymentModeGroup.clearCheck();
                }
            } else if (checkedId == R.id.radioCash) {
                if (!areFieldsFilled()) {
                    Toast.makeText(getContext(), "Please fill all details", Toast.LENGTH_SHORT).show();
                    paymentModeGroup.clearCheck();
                }
            }
        });

        btnSubmit.setOnClickListener(v -> checkAndSubmitRegistration(false));
        btnCancel.setOnClickListener(v -> dismiss());

        return view;
    }

    private boolean areFieldsFilled() {
        String studentName = studentNameEditText.getText().toString().trim();
        String phoneNumber = phoneNumberEditText.getText().toString().trim();
        String branch = branchSpinner.getSelectedItem().toString().trim();
        int selectedClassId = classRadioGroup.getCheckedRadioButtonId();
        boolean classSelected = selectedClassId != -1;

        return !studentName.isEmpty() && !phoneNumber.isEmpty() && !branch.isEmpty() && classSelected;
    }

    private void showPaymentDialog() {
        eventsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String amount = snapshot.child("amount").getValue(String.class);
                String eventEndTime = snapshot.child("eventEndTime").getValue(String.class);
                if (amount == null) amount = "0.00";
                if (eventEndTime == null) eventEndTime = "N/A";

                View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_payment, null);
                TextView amountTextView = dialogView.findViewById(R.id.paymentAmount);
                ImageView qrCodeImageView = dialogView.findViewById(R.id.qrCodeImage);
                TextView instructionText = dialogView.findViewById(R.id.instructionText);
                Button saveQrButton = dialogView.findViewById(R.id.btnSaveQr);
                Button refreshButton = dialogView.findViewById(R.id.btnRefresh);
                Button iHavePaidButton = dialogView.findViewById(R.id.btnIHavePaid);

                amountTextView.setText("Amount: ₹" + amount);

                String upiUri = generateUpiUri(amount);
                Log.d(TAG, "UPI URI: " + upiUri);

                Bitmap qrCodeBitmap = generateQRCode(upiUri, 200, 200);
                if (qrCodeBitmap != null) {
                    qrCodeImageView.setImageBitmap(qrCodeBitmap);
                } else {
                    Toast.makeText(getContext(), "Failed to generate QR code", Toast.LENGTH_SHORT).show();
                }

                if (hasPaymentAttempted) {
                    iHavePaidButton.setVisibility(View.VISIBLE);
                    instructionText.setText("Payment detected. Click 'I Have Paid' to complete registration.");
                } else {
                    iHavePaidButton.setVisibility(View.GONE);
                    instructionText.setText("Scan the QR code to pay. After successful payment, return to the app, click 'Refresh,' then click 'I Have Paid' to complete registration.");
                }

                MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(getContext())
                        .setTitle("Payment for " + eventName)
                        .setView(dialogView)
                        .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

                saveQrButton.setOnClickListener(v -> saveQrCodeToGallery(qrCodeBitmap));
                refreshButton.setOnClickListener(v -> {
                    if (!hasPaymentAttempted) {
                        Toast.makeText(getContext(), "Please make the payment first", Toast.LENGTH_SHORT).show();
                    } else {
                        builder.create().dismiss();
                        showPaymentDialog();
                    }
                });
                iHavePaidButton.setOnClickListener(v -> {
                    checkAndSubmitRegistration(true);
                    builder.create().dismiss();
                });

                builder.show();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to fetch event details: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveQrCodeToGallery(Bitmap bitmap) {
        ContentResolver resolver = getContext().getContentResolver();
        ContentValues contentValues = new ContentValues();
        String sanitizedEventName = eventName.replaceAll("[^a-zA-Z0-9]", "_");
        contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, "UPI_QR_" + sanitizedEventName + "_" + System.currentTimeMillis() + ".jpg");
        contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
        contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/EventRegistration");

        try {
            Uri uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);
            if (uri != null) {
                try (OutputStream outputStream = resolver.openOutputStream(uri)) {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream);
                }
                Toast.makeText(getContext(), "QR Code saved to gallery for " + eventName, Toast.LENGTH_SHORT).show();
                hasPaymentAttempted = true;
            } else {
                Toast.makeText(getContext(), "Failed to save QR Code", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            Log.e(TAG, "Error saving QR code: " + e.getMessage());
            Toast.makeText(getContext(), "Error saving QR Code", Toast.LENGTH_SHORT).show();
        }
    }

    private String generateUpiUri(String amount) {
        try {
            double amountValue = Double.parseDouble(amount);
            if (amountValue <= 0) {
                Toast.makeText(getContext(), "Amount must be greater than 0", Toast.LENGTH_SHORT).show();
                return "";
            }
            amount = String.format("%.2f", amountValue);
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Invalid amount format", Toast.LENGTH_SHORT).show();
            return "";
        }

        String name = "Event Registration";
        String note = "Payment for " + eventName;
        String transactionId = "TXN" + System.currentTimeMillis();

        return new StringBuilder()
                .append("upi://pay")
                .append("?pa=").append(UPI_ID)
                .append("&pn=").append(name)
                .append("&tn=").append(note)
                .append("&am=").append(amount)
                .append("&cu=").append("INR")
                .append("&tr=").append(transactionId)
                .toString();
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

    private void checkAndSubmitRegistration(boolean isPaymentSuccess) {
        String studentName = studentNameEditText.getText().toString().trim();
        String phoneNumber = phoneNumberEditText.getText().toString().trim();
        String branch = branchSpinner.getSelectedItem().toString().trim();
        int selectedClassId = classRadioGroup.getCheckedRadioButtonId();
        String studentClass = "";
        if (selectedClassId == R.id.radioFE) studentClass = "FE";
        else if (selectedClassId == R.id.radioSE) studentClass = "SE";
        else if (selectedClassId == R.id.radioTE) studentClass = "TE";
        else if (selectedClassId == R.id.radioBE) studentClass = "BE";

        String paymentMode = radioCash.isChecked() ? "Cash" : (radioOnline.isChecked() ? "Online" : "");

        if (!areFieldsFilled() || paymentMode.isEmpty()) {
            Toast.makeText(getContext(), "Please fill all details and select a payment mode", Toast.LENGTH_SHORT).show();
            return;
        }

        if (paymentMode.equals("Online") && !isPaymentSuccess) {
            Toast.makeText(getContext(), "Please complete the payment first", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(getContext(), "User not authenticated", Toast.LENGTH_SHORT).show();
            return;
        }

        String finalStudentClass = studentClass;
        eventsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String eventEndTime = snapshot.child("eventEndTime").getValue(String.class);
                String imageUrl = snapshot.child("imageUrl").getValue(String.class);
                if (eventEndTime == null) eventEndTime = "N/A";
                if (imageUrl == null) {
                    Log.w(TAG, "No imageUrl found for event: " + eventId);
                    imageUrl = "";
                }

                String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
                StudentRegistration reg = new StudentRegistration(
                        eventId, eventName, studentName, studentEmail, phoneNumber, branch, finalStudentClass,
                        paymentMode, imageUrl, timestamp, paymentMode.equals("Cash") ? "Pending" : "Active", eventEndTime
                );

                String key = registrationsRef.push().getKey();
                if (key == null) {
                    Toast.makeText(getContext(), "Failed to generate registration key", Toast.LENGTH_SHORT).show();
                    return;
                }

                reg.setKey(key);
                String finalImageUrl = imageUrl;
                registrationsRef.child(key).setValue(reg)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Log.d(TAG, "Firebase registration successful for: " + studentEmail + " with imageUrl: " + finalImageUrl);
                                Toast.makeText(getContext(), "Registration successful for " + eventName, Toast.LENGTH_SHORT).show();

                                new Thread(() -> {
                                    try {
                                        saveToGoogleSheets(studentName, studentEmail, phoneNumber, branch, finalStudentClass, paymentMode, timestamp);
                                        Log.d(TAG, "Google Sheets updated successfully");
                                    } catch (Exception e) {
                                        Log.e(TAG, "Error saving to Google Sheets: " + e.getMessage());
                                    }
                                }).start();

                                dismiss();
                            } else {
                                Exception e = task.getException();
                                Log.e(TAG, "Firebase registration failed: " + (e != null ? e.getMessage() : "Unknown error"));
                                Toast.makeText(getContext(), "Registration failed: " + (e != null ? e.getMessage() : "Unknown error"), Toast.LENGTH_LONG).show();
                            }
                        });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to fetch event details: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveToGoogleSheets(String studentName, String studentEmail, String phoneNumber, String branch,
                                    String studentClass, String paymentMode, String timestamp) throws IOException, GeneralSecurityException {
        InputStream credentialsStream = getContext().getAssets().open("credentials.json");
        GoogleCredentials credentials = GoogleCredentials.fromStream(credentialsStream)
                .createScoped(Arrays.asList("https://www.googleapis.com/auth/spreadsheets"));

        Sheets sheetsService = new Sheets.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                new HttpCredentialsAdapter(credentials))
                .setApplicationName("Event Registration App")
                .build();

        List<Object> rowData = Arrays.asList(
                eventId, eventName, studentName, studentEmail, phoneNumber, branch, studentClass,
                paymentMode, "N/A", timestamp
        );

        ValueRange body = new ValueRange().setValues(Arrays.asList(rowData));
        sheetsService.spreadsheets().values()
                .append(SPREADSHEET_ID, "Sheet1!A1", body)
                .setValueInputOption("RAW")
                .execute();
    }

    private List<Registration> fetchRegistrationsFromSheets() throws IOException, GeneralSecurityException {
        InputStream credentialsStream = getContext().getAssets().open("credentials.json");
        GoogleCredentials credentials = GoogleCredentials.fromStream(credentialsStream)
                .createScoped(Arrays.asList("https://www.googleapis.com/auth/spreadsheets"));

        Sheets sheetsService = new Sheets.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                new HttpCredentialsAdapter(credentials))
                .setApplicationName("Event Registration App")
                .build();

        ValueRange response = sheetsService.spreadsheets().values()
                .get(SPREADSHEET_ID, "Sheet1!A:J")
                .execute();

        List<List<Object>> values = response.getValues();
        List<Registration> registrations = new ArrayList<>();
        if (values != null && !values.isEmpty()) {
            for (int i = 1; i < values.size(); i++) {
                List<Object> row = values.get(i);
                if (row.size() >= 8) {
                    registrations.add(new Registration(
                            row.get(0).toString(), row.get(1).toString(), row.get(2).toString(),
                            row.get(3).toString(), row.get(4).toString(), row.get(5).toString(),
                            row.get(6).toString(), row.get(7).toString()
                    ));
                }
            }
        }
        return registrations;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    class Registration {
        String eventId, eventName, studentName, email, phone, branch, studentClass, paymentMode;

        Registration(String eventId, String eventName, String studentName, String email, String phone, String branch, String studentClass, String paymentMode) {
            this.eventId = eventId;
            this.eventName = eventName;
            this.studentName = studentName;
            this.email = email;
            this.phone = phone;
            this.branch = branch;
            this.studentClass = studentClass;
            this.paymentMode = paymentMode;
        }
    }
}