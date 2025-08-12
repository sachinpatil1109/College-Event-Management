package com.example.sachincem;

import static android.view.View.TEXT_ALIGNMENT_CENTER;

import android.Manifest;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class admin_std_fragment extends Fragment {

    private TableLayout registrationTable;
    private Button btnDownloadData, btnOpenFilterDialog, btnDeleteAllData, btnDeleteSpecificData;
    private TextView emptyStateTextView;
    private LinearLayout loadingContainer;
    private TextView loadingText;
    private ImageView scanQrIcon;
    private DatabaseReference registrationsRef;
    private ActivityResultLauncher<String> requestPermissionLauncher;
    private List<StudentRegistration> registrationsList;
    private List<StudentRegistration> filteredRegistrationsList;
    private Map<String, Boolean> entryGranted = new HashMap<>();
    private Map<String, Boolean> paymentConfirmed = new HashMap<>();
    private Map<String, Boolean> lockedEntries = new HashMap<>();
    private Set<String> eventNames = new HashSet<>();
    private Set<String> branches = new HashSet<>();
    private Set<String> classes = new HashSet<>(); // New Set for class values
    private SharedPreferences prefs;
    private static final String PREFS_NAME = "AdminPrefs";
    private static final String PAYMENT_CONFIRMED_KEY = "paymentConfirmed";
    private static final String LOCKED_ENTRIES_KEY = "lockedEntries";
    private static final String ENTRY_GRANTED_KEY = "entryGranted";
    private static final String TAG = "admin_std_fragment";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_std, container, false);

        registrationTable = view.findViewById(R.id.registrationTable);
        btnDownloadData = view.findViewById(R.id.btnDownloadData);
        btnOpenFilterDialog = view.findViewById(R.id.btnOpenFilterDialog);
        btnDeleteAllData = view.findViewById(R.id.btnDeleteAllData);
        btnDeleteSpecificData = view.findViewById(R.id.btnDeleteSpecificData);
        emptyStateTextView = view.findViewById(R.id.emptyStateTextView);
        loadingContainer = view.findViewById(R.id.loadingContainer);
        loadingText = view.findViewById(R.id.loadingText);
        scanQrIcon = view.findViewById(R.id.scanQrIcon);

        registrationsRef = FirebaseDatabase.getInstance().getReference("registrations");
        registrationsList = new ArrayList<>();
        filteredRegistrationsList = new ArrayList<>();
        prefs = getContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        requestPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (isGranted) showDownloadDialog();
            else Toast.makeText(getContext(), "Storage permission denied", Toast.LENGTH_SHORT).show();
        });

        loadPersistedStates();
        setupListeners();
        loadRegistrations();
        return view;
    }

    private void setupListeners() {
        btnDownloadData.setOnClickListener(v -> checkStoragePermission());
        btnOpenFilterDialog.setOnClickListener(v -> showFilterDialog());
        btnDeleteAllData.setOnClickListener(v -> deleteAllRegistrations());
        btnDeleteSpecificData.setOnClickListener(v -> showDeleteSpecificDialog());
        scanQrIcon.setOnClickListener(v -> startQrScan());
    }

    private void loadRegistrations() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Log.e(TAG, "Admin not authenticated");
            Toast.makeText(getContext(), "Please log in as admin", Toast.LENGTH_LONG).show();
            return;
        }

        showLoading("Loading registrations...");
        registrationsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                registrationsList.clear();
                filteredRegistrationsList.clear();
                eventNames.clear();
                branches.clear();
                classes.clear(); // Clear classes set
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    for (DataSnapshot data : userSnapshot.getChildren()) {
                        StudentRegistration reg = data.getValue(StudentRegistration.class);
                        if (reg != null) {
                            reg.setKey(data.getKey());
                            reg.setUserId(userSnapshot.getKey());
                            registrationsList.add(reg);
                            filteredRegistrationsList.add(reg);
                            eventNames.add(reg.getEventName().toLowerCase());
                            branches.add(reg.getBranch().toLowerCase());
                            classes.add(reg.getStudentClass().toLowerCase()); // Add class to set
                        }
                    }
                }
                Collections.sort(filteredRegistrationsList, (a, b) -> a.getStudentName().toLowerCase().compareTo(b.getStudentName().toLowerCase()));
                Log.d(TAG, "Found " + registrationsList.size() + " total registrations");
                updateUI(snapshot);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error loading registrations: " + error.getMessage());
                hideLoading();
                Toast.makeText(getContext(), "Error loading data: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateUI(DataSnapshot snapshot) {
        List<StudentRegistration> displayList = filteredRegistrationsList.isEmpty() ? registrationsList : filteredRegistrationsList;
        Log.d(TAG, "Display List Size: " + displayList.size());
        getActivity().runOnUiThread(() -> {
            hideLoading();
            registrationTable.removeAllViews();

            if (displayList.isEmpty()) {
                showEmptyState("No registrations found");
            } else {
                emptyStateTextView.setVisibility(View.GONE);
                registrationTable.setVisibility(View.VISIBLE);

                TableRow header = createTableHeader();
                registrationTable.addView(header);

                int srNo = 1;
                for (StudentRegistration reg : displayList) {
                    TableRow row = createTableRow(reg, srNo++);
                    registrationTable.addView(row);
                }
            }
        });
    }

    private TableRow createTableHeader() {
        TableRow header = new TableRow(getContext());
        String[] headers = {"Sr No", "Grant", "Confirm", "Student Name", "Event", "Email", "Phone", "Branch", "Class", "Payment", "Timestamp", "Activation", "Status"};
        for (String headerText : headers) {
            TextView tv = new TextView(getContext());
            tv.setText(headerText);
            tv.setPadding(8, 8, 8, 8);
            tv.setTextColor(ContextCompat.getColor(getContext(), R.color.black));
            tv.setBackgroundColor(ContextCompat.getColor(getContext(), R.color.admin_std_20));
            tv.setBackgroundResource(R.drawable.header_cell_boder);
            tv.setTextAlignment(TEXT_ALIGNMENT_CENTER);
            tv.setTextSize(14);
            header.addView(tv);
        }
        return header;
    }

    private TableRow createTableRow(StudentRegistration reg, int srNo) {
        TableRow row = new TableRow(getContext());
        String key = reg.getEventId() + "_" + reg.getEmail();

        TextView srNoText = new TextView(getContext());
        srNoText = configureCell(srNoText);
        srNoText.setText(String.valueOf(srNo));

        CheckBox grantCheckBox = createGrantCheckBox(key, reg);
        CheckBox confirmCheckBox = createConfirmCheckBox(key, reg);

        TextView[] cells = new TextView[10];
        for (int i = 0; i < cells.length; i++) {
            cells[i] = new TextView(getContext());
            cells[i] = configureCell(cells[i]);
            cells[i].setOnLongClickListener(v -> {
                copyToClipboard(getRowText(row));
                return true;
            });
            row.addView(cells[i]);
        }

        row.addView(srNoText, 0);
        row.addView(grantCheckBox, 1);
        row.addView(confirmCheckBox, 2);
        cells[0].setText(reg.getStudentName());
        cells[1].setText(reg.getEventName());
        cells[2].setText(reg.getEmail());
        cells[3].setText(reg.getPhone());
        cells[4].setText(reg.getBranch());
        cells[5].setText(reg.getStudentClass());
        cells[6].setText(reg.getPaymentMode());
        cells[7].setText(reg.getTimestamp());
        cells[8].setText(reg.getActivationStatus());
        cells[9].setText(isEventClosed(reg.getEventEndTime()) ? "Closed" : "Active");

        return row;
    }

    private CheckBox createGrantCheckBox(String key, StudentRegistration reg) {
        CheckBox checkBox = new CheckBox(getContext());
        Boolean isGrantedObj = entryGranted.get(key);
        boolean isGranted = isGrantedObj != null ? isGrantedObj : false;
        Log.d(TAG, "Grant Checkbox for " + key + ": " + isGranted);
        checkBox.setChecked(isGranted);
        checkBox.setEnabled(true);
        checkBox.setButtonTintList(ContextCompat.getColorStateList(getContext(), isGranted ? R.color.green_500 : R.color.admin_profile));
        checkBox.setTag(key);
        if (isGranted) {
            checkBox.setOnClickListener(v -> {
                if (lockedEntries.get(key) != null && lockedEntries.get(key)) {
                    checkBox.setChecked(true);
                    Toast.makeText(getContext(), "Grant is locked. Long press to unlock.", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            checkBox.setOnClickListener(v -> {
                Toast.makeText(getContext(), "Grant can only be set via QR scan.", Toast.LENGTH_SHORT).show();
            });
        }
        checkBox.setOnLongClickListener(v -> {
            Boolean isLockedObj = lockedEntries.get(key);
            boolean isLocked = isLockedObj != null ? isLockedObj : false;
            if (isLocked) {
                new AlertDialog.Builder(getContext())
                        .setTitle("Unlock Grant")
                        .setMessage("Are you sure you want to unlock this grant?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            lockedEntries.put(key, false);
                            entryGranted.put(key, false);
                            savePersistedStates();
                            updateUI(null);
                            Toast.makeText(getContext(), "Grant Unlocked", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("No", null)
                        .show();
            }
            return true;
        });
        return checkBox;
    }

    private CheckBox createConfirmCheckBox(String key, StudentRegistration reg) {
        CheckBox checkBox = new CheckBox(getContext());
        Boolean isConfirmedObj = paymentConfirmed.get(key);
        boolean isConfirmed = isConfirmedObj != null ? isConfirmedObj : false;
        checkBox.setChecked(isConfirmed);
        checkBox.setButtonTintList(ContextCompat.getColorStateList(getContext(), isConfirmed ? R.color.green_500 : R.color.red_500));
        checkBox.setEnabled(true);
        checkBox.setOnClickListener(v -> {
            Boolean isLockedObj = lockedEntries.get(key);
            boolean isLocked = isLockedObj != null ? isLockedObj : false;
            if (!isLocked) {
                paymentConfirmed.put(key, checkBox.isChecked());
                lockedEntries.put(key, true);
                if (checkBox.isChecked() && ("Cash".equalsIgnoreCase(reg.getPaymentMode()) || "Online".equalsIgnoreCase(reg.getPaymentMode()))) {
                    reg.setActivationStatus("Active");
                    updateRegistrationStatus(reg, reg.getUserId());
                } else if (!checkBox.isChecked()) {
                    reg.setActivationStatus("Pending");
                    updateRegistrationStatus(reg, reg.getUserId());
                }
                savePersistedStates();
                updateUI(null);
                Toast.makeText(getContext(), checkBox.isChecked() ? "Payment Confirmed" : "Payment Unconfirmed", Toast.LENGTH_SHORT).show();
            } else {
                checkBox.setChecked(isConfirmed);
            }
        });
        checkBox.setOnLongClickListener(v -> {
            Boolean isLockedObj = lockedEntries.get(key);
            boolean isLocked = isLockedObj != null ? isLockedObj : false;
            if (isLocked) {
                new AlertDialog.Builder(getContext())
                        .setTitle("Unlock Confirmation")
                        .setMessage("Are you sure you want to unlock this confirmation?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            lockedEntries.put(key, false);
                            savePersistedStates();
                            updateUI(null);
                            Toast.makeText(getContext(), "Confirm Unlocked", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("No", null)
                        .show();
            }
            return true;
        });
        return checkBox;
    }

    private TextView configureCell(TextView tv) {
        tv.setPadding(8, 8, 8, 8);
        tv.setTextColor(0xFF000000);
        tv.setTextSize(14);
        tv.setBackgroundResource(R.drawable.cell_border);
        tv.setTextAlignment(TEXT_ALIGNMENT_CENTER);
        return tv;
    }

    private void updateRegistrationStatus(StudentRegistration reg, String userId) {
        if (reg.getKey() != null && userId != null) {
            registrationsRef.child(userId).child(reg.getKey()).child("activationStatus").setValue(reg.getActivationStatus());
        }
    }

    private void loadPersistedStates() {
        String paymentConfirmedString = prefs.getString(PAYMENT_CONFIRMED_KEY, null);
        if (paymentConfirmedString != null) {
            String[] pairs = paymentConfirmedString.split(";");
            for (String pair : pairs) {
                if (!pair.isEmpty()) {
                    String[] keyValue = pair.split(":");
                    if (keyValue.length == 2) {
                        paymentConfirmed.put(keyValue[0], Boolean.parseBoolean(keyValue[1]));
                    }
                }
            }
        }

        String lockedEntriesString = prefs.getString(LOCKED_ENTRIES_KEY, null);
        if (lockedEntriesString != null) {
            String[] pairs = lockedEntriesString.split(";");
            for (String pair : pairs) {
                if (!pair.isEmpty()) {
                    String[] keyValue = pair.split(":");
                    if (keyValue.length == 2) {
                        lockedEntries.put(keyValue[0], Boolean.parseBoolean(keyValue[1]));
                    }
                }
            }
        }

        String entryGrantedString = prefs.getString(ENTRY_GRANTED_KEY, null);
        if (entryGrantedString != null) {
            String[] pairs = entryGrantedString.split(";");
            for (String pair : pairs) {
                if (!pair.isEmpty()) {
                    String[] keyValue = pair.split(":");
                    if (keyValue.length == 2) {
                        entryGranted.put(keyValue[0], Boolean.parseBoolean(keyValue[1]));
                    }
                }
            }
        }
    }

    private void savePersistedStates() {
        SharedPreferences.Editor editor = prefs.edit();
        StringBuilder paymentConfirmedString = new StringBuilder();
        for (Map.Entry<String, Boolean> entry : paymentConfirmed.entrySet()) {
            paymentConfirmedString.append(entry.getKey()).append(":").append(entry.getValue()).append(";");
        }
        editor.putString(PAYMENT_CONFIRMED_KEY, paymentConfirmedString.toString());

        StringBuilder lockedEntriesString = new StringBuilder();
        for (Map.Entry<String, Boolean> entry : lockedEntries.entrySet()) {
            lockedEntriesString.append(entry.getKey()).append(":").append(entry.getValue()).append(";");
        }
        editor.putString(LOCKED_ENTRIES_KEY, lockedEntriesString.toString());

        StringBuilder entryGrantedString = new StringBuilder();
        for (Map.Entry<String, Boolean> entry : entryGranted.entrySet()) {
            entryGrantedString.append(entry.getKey()).append(":").append(entry.getValue()).append(";");
        }
        editor.putString(ENTRY_GRANTED_KEY, entryGrantedString.toString());

        editor.apply();
    }

    private void showFilterDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Filter Options");

        ScrollView scrollView = new ScrollView(getContext());
        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(16, 16, 16, 16);

        LinearLayout eventLayout = new LinearLayout(getContext());
        eventLayout.setOrientation(LinearLayout.HORIZONTAL);
        CheckBox eventCheck = new CheckBox(getContext());
        eventCheck.setText("Event Name");
        eventCheck.setTextColor(0xFF000000);
        eventLayout.addView(eventCheck);

        LinearLayout eventSubLayout = new LinearLayout(getContext());
        eventSubLayout.setOrientation(LinearLayout.VERTICAL);
        eventSubLayout.setVisibility(View.GONE);
        Map<String, CheckBox> eventFilters = new HashMap<>();
        for (String event : eventNames) {
            CheckBox cb = new CheckBox(getContext());
            cb.setText(event);
            cb.setTextColor(0xFF000000);
            cb.setTextSize(12);
            eventSubLayout.addView(cb);
            eventFilters.put(event, cb);
        }
        eventCheck.setOnCheckedChangeListener((buttonView, isChecked) -> eventSubLayout.setVisibility(isChecked ? View.VISIBLE : View.GONE));
        layout.addView(eventLayout);
        layout.addView(eventSubLayout);

        LinearLayout branchLayout = new LinearLayout(getContext());
        branchLayout.setOrientation(LinearLayout.HORIZONTAL);
        CheckBox branchCheck = new CheckBox(getContext());
        branchCheck.setText("Branch");
        branchCheck.setTextColor(0xFF000000);
        branchLayout.addView(branchCheck);

        LinearLayout branchSubLayout = new LinearLayout(getContext());
        branchSubLayout.setOrientation(LinearLayout.VERTICAL);
        branchSubLayout.setVisibility(View.GONE);
        Map<String, CheckBox> branchFilters = new HashMap<>();
        for (String branch : branches) {
            CheckBox cb = new CheckBox(getContext());
            cb.setText(branch);
            cb.setTextColor(0xFF000000);
            cb.setTextSize(12);
            branchSubLayout.addView(cb);
            branchFilters.put(branch, cb);
        }
        branchCheck.setOnCheckedChangeListener((buttonView, isChecked) -> branchSubLayout.setVisibility(isChecked ? View.VISIBLE : View.GONE));
        layout.addView(branchLayout);
        layout.addView(branchSubLayout);

        LinearLayout paymentLayout = new LinearLayout(getContext());
        paymentLayout.setOrientation(LinearLayout.HORIZONTAL);
        CheckBox paymentCheck = new CheckBox(getContext());
        paymentCheck.setText("Payment");
        paymentCheck.setTextColor(0xFF000000);
        paymentLayout.addView(paymentCheck);

        LinearLayout paymentSubLayout = new LinearLayout(getContext());
        paymentSubLayout.setOrientation(LinearLayout.VERTICAL);
        paymentSubLayout.setVisibility(View.GONE);
        CheckBox cashCheck = new CheckBox(getContext());
        cashCheck.setText("Cash");
        cashCheck.setTextColor(0xFF000000);
        cashCheck.setTextSize(12);
        CheckBox onlineCheck = new CheckBox(getContext());
        onlineCheck.setText("Online");
        onlineCheck.setTextColor(0xFF000000);
        onlineCheck.setTextSize(12);
        paymentSubLayout.addView(cashCheck);
        paymentSubLayout.addView(onlineCheck);
        paymentCheck.setOnCheckedChangeListener((buttonView, isChecked) -> paymentSubLayout.setVisibility(isChecked ? View.VISIBLE : View.GONE));
        layout.addView(paymentLayout);
        layout.addView(paymentSubLayout);

        // New Class Filter
        LinearLayout classLayout = new LinearLayout(getContext());
        classLayout.setOrientation(LinearLayout.HORIZONTAL);
        CheckBox classCheck = new CheckBox(getContext());
        classCheck.setText("Class");
        classCheck.setTextColor(0xFF000000);
        classLayout.addView(classCheck);

        LinearLayout classSubLayout = new LinearLayout(getContext());
        classSubLayout.setOrientation(LinearLayout.VERTICAL);
        classSubLayout.setVisibility(View.GONE);
        Map<String, CheckBox> classFilters = new HashMap<>();
        for (String classValue : classes) {
            CheckBox cb = new CheckBox(getContext());
            cb.setText(classValue);
            cb.setTextColor(0xFF000000);
            cb.setTextSize(12);
            classSubLayout.addView(cb);
            classFilters.put(classValue, cb);
        }
        classCheck.setOnCheckedChangeListener((buttonView, isChecked) -> classSubLayout.setVisibility(isChecked ? View.VISIBLE : View.GONE));
        layout.addView(classLayout);
        layout.addView(classSubLayout);

        scrollView.addView(layout);
        builder.setView(scrollView);

        builder.setPositiveButton("Apply", (dialog, which) -> applyFilter(eventFilters, branchFilters, cashCheck, onlineCheck, classFilters));
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void applyFilter(Map<String, CheckBox> eventFilters, Map<String, CheckBox> branchFilters, CheckBox cashCheck, CheckBox onlineCheck, Map<String, CheckBox> classFilters) {
        filteredRegistrationsList.clear();
        filteredRegistrationsList.addAll(registrationsList);

        List<String> selectedEvents = new ArrayList<>();
        for (String event : eventFilters.keySet()) {
            if (eventFilters.get(event).isChecked()) {
                selectedEvents.add(event.toLowerCase());
            }
        }
        if (!selectedEvents.isEmpty()) {
            List<StudentRegistration> temp = new ArrayList<>();
            for (StudentRegistration reg : filteredRegistrationsList) {
                if (selectedEvents.contains(reg.getEventName().toLowerCase())) {
                    temp.add(reg);
                }
            }
            filteredRegistrationsList = temp;
        }

        List<String> selectedBranches = new ArrayList<>();
        for (String branch : branchFilters.keySet()) {
            if (branchFilters.get(branch).isChecked()) {
                selectedBranches.add(branch.toLowerCase());
            }
        }
        if (!selectedBranches.isEmpty()) {
            List<StudentRegistration> temp = new ArrayList<>();
            for (StudentRegistration reg : filteredRegistrationsList) {
                if (selectedBranches.contains(reg.getBranch().toLowerCase())) {
                    temp.add(reg);
                }
            }
            filteredRegistrationsList = temp;
        }

        boolean filterCash = cashCheck.isChecked();
        boolean filterOnline = onlineCheck.isChecked();
        if (filterCash || filterOnline) {
            List<StudentRegistration> temp = new ArrayList<>();
            for (StudentRegistration reg : filteredRegistrationsList) {
                String paymentMode = reg.getPaymentMode().toLowerCase();
                if ((filterCash && "cash".equals(paymentMode)) || (filterOnline && "online".equals(paymentMode))) {
                    temp.add(reg);
                }
            }
            filteredRegistrationsList = temp;
        }

        // New Class Filter Application
        List<String> selectedClasses = new ArrayList<>();
        for (String classValue : classFilters.keySet()) {
            if (classFilters.get(classValue).isChecked()) {
                selectedClasses.add(classValue.toLowerCase());
            }
        }
        if (!selectedClasses.isEmpty()) {
            List<StudentRegistration> temp = new ArrayList<>();
            for (StudentRegistration reg : filteredRegistrationsList) {
                if (selectedClasses.contains(reg.getStudentClass().toLowerCase())) {
                    temp.add(reg);
                }
            }
            filteredRegistrationsList = temp;
        }

        // Sort table data according to class
        Collections.sort(filteredRegistrationsList, (a, b) -> {
            String classA = a.getStudentClass() != null ? a.getStudentClass().toLowerCase() : "";
            String classB = b.getStudentClass() != null ? b.getStudentClass().toLowerCase() : "";
            return classA.compareTo(classB);
        });

        updateUI(null);
    }

    private void deleteAllRegistrations() {
        new AlertDialog.Builder(getContext())
                .setTitle("Delete All Registrations")
                .setMessage("Are you sure you want to delete all registrations?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    for (StudentRegistration reg : new ArrayList<>(filteredRegistrationsList)) {
                        registrationsRef.child(reg.getUserId()).child(reg.getKey()).removeValue();
                    }
                    registrationsList.clear();
                    filteredRegistrationsList.clear();
                    paymentConfirmed.clear();
                    lockedEntries.clear();
                    entryGranted.clear();
                    savePersistedStates();
                    updateUI(null);
                    Toast.makeText(getContext(), "All data deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void showDeleteSpecificDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Delete Specific Registration");
        final EditText input = new EditText(getContext());
        input.setHint("Enter Student Email");
        builder.setView(input);
        builder.setPositiveButton("Delete", (dialog, which) -> {
            String email = input.getText().toString().trim();
            if (!email.isEmpty()) deleteSpecificRegistration(email);
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void deleteSpecificRegistration(String email) {
        for (StudentRegistration reg : new ArrayList<>(registrationsList)) {
            if (reg.getEmail().equalsIgnoreCase(email)) {
                registrationsRef.child(reg.getUserId()).child(reg.getKey()).removeValue();
                String key = reg.getEventId() + "_" + reg.getEmail();
                registrationsList.remove(reg);
                filteredRegistrationsList.remove(reg);
                paymentConfirmed.remove(key);
                lockedEntries.remove(key);
                entryGranted.remove(key);
                savePersistedStates();
                updateUI(null);
                Toast.makeText(getContext(), "Deleted: " + email, Toast.LENGTH_SHORT).show();
                return;
            }
        }
        Toast.makeText(getContext(), "No matching registration found", Toast.LENGTH_SHORT).show();
    }

    private void startQrScan() {
        IntentIntegrator integrator = IntentIntegrator.forSupportFragment(this);
        integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE);
        integrator.setCaptureActivity(PortraitCaptureActivity.class);
        integrator.setPrompt("Scan Event Pass QR Code");
        integrator.setOrientationLocked(true);
        integrator.setCameraId(0);
        integrator.setBeepEnabled(false);
        integrator.setBarcodeImageEnabled(true);
        integrator.initiateScan();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null && result.getContents() != null) {
            String qrData = result.getContents();
            Log.d(TAG, "Scanned QR Data: " + qrData);
            String[] parts = qrData.split("_");
            if (parts.length == 2) {
                Log.d(TAG, "EventID: " + parts[0] + ", Email: " + parts[1]);
                verifyRegistration(parts[0], parts[1]);
            } else {
                Log.e(TAG, "Invalid QR format: " + qrData);
                getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Invalid QR code format", Toast.LENGTH_SHORT).show());
            }
        } else {
            Log.d(TAG, "No QR scan result");
            getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Scan failed or canceled", Toast.LENGTH_SHORT).show());
        }
        getActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void verifyRegistration(String eventId, String email) {
        Log.d(TAG, "Verifying registration - EventID: " + eventId + ", Email: " + email);
        String key = eventId + "_" + email;
        boolean found = false;
        for (StudentRegistration reg : registrationsList) {
            String regKey = reg.getEventId() + "_" + reg.getEmail();
            Log.d(TAG, "Checking against: " + regKey);
            if (reg.getEventId().equals(eventId) && reg.getEmail().equalsIgnoreCase(email)) {
                found = true;
                Boolean isGrantedObj = entryGranted.get(key);
                boolean isGranted = isGrantedObj != null ? isGrantedObj : false;
                if (isGranted) {
                    getActivity().runOnUiThread(() -> new AlertDialog.Builder(getContext())
                            .setTitle("Entry Already Granted")
                            .setMessage("This student has already been granted entry. Unlock?")
                            .setPositiveButton("Yes", (dialog, which) -> {
                                entryGranted.put(key, false);
                                lockedEntries.put(key, false);
                                savePersistedStates();
                                updateUI(null);
                                Toast.makeText(getContext(), "Grant Unlocked", Toast.LENGTH_SHORT).show();
                            })
                            .setNegativeButton("Cancel", null)
                            .show());
                } else {
                    entryGranted.put(key, true);
                    lockedEntries.put(key, true);
                    savePersistedStates();
                    getActivity().runOnUiThread(() -> {
                        updateUI(null);
                        Toast.makeText(getContext(), "Entry granted for " + reg.getStudentName(), Toast.LENGTH_SHORT).show();
                    });
                }
                break;
            }
        }
        if (!found) {
            Log.w(TAG, "No matching registration found for " + key);
            getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "No matching registration found", Toast.LENGTH_SHORT).show());
        }
    }

    private void checkStoragePermission() {
        if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
            showDownloadDialog();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }
    }

    private void showDownloadDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Download Registrations");
        final EditText input = new EditText(getContext());
        input.setHint("Enter file name");
        builder.setView(input);
        builder.setPositiveButton("Download", (dialog, which) -> {
            String fileName = input.getText().toString().trim();
            if (!fileName.isEmpty()) downloadRegistrations(fileName);
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void downloadRegistrations(String fileName) {
        showLoading("Preparing download...");
        new Thread(() -> {
            try {
                String csvContent = "Sr No,Grant,Confirm,Student Name,Event Name,Email,Phone,Branch,Class,Payment Mode,Timestamp,Activation Status,Event Status\n";
                List<StudentRegistration> downloadList = filteredRegistrationsList.isEmpty() ? registrationsList : filteredRegistrationsList;
                int srNo = 1;
                for (StudentRegistration reg : downloadList) {
                    String key = reg.getEventId() + "_" + reg.getEmail();
                    Boolean grantObj = entryGranted.get(key);
                    Boolean confirmObj = paymentConfirmed.get(key);
                    boolean grant = grantObj != null ? grantObj : false;
                    boolean confirm = confirmObj != null ? confirmObj : false;
                    csvContent += String.format("\"%d\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"\n",
                            srNo++,
                            grant ? "Yes" : "No",
                            confirm ? "Yes" : "No",
                            reg.getStudentName(), reg.getEventName(), reg.getEmail(), reg.getPhone(),
                            reg.getBranch(), reg.getStudentClass(), reg.getPaymentMode(), reg.getTimestamp(),
                            reg.getActivationStatus(), isEventClosed(reg.getEventEndTime()) ? "Closed" : "Active");
                }

                File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName + ".csv");
                FileWriter writer = new FileWriter(file);
                writer.write(csvContent);
                writer.close();

                getActivity().runOnUiThread(() -> {
                    hideLoading();
                    btnDownloadData.setEnabled(true);
                    Toast.makeText(getContext(), "Downloaded to " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
                });
            } catch (Exception e) {
                getActivity().runOnUiThread(() -> {
                    hideLoading();
                    btnDownloadData.setEnabled(true);
                    Toast.makeText(getContext(), "Error downloading: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private boolean isEventClosed(String eventEndTime) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            Date endTime = sdf.parse(eventEndTime);
            return new Date().after(endTime);
        } catch (Exception e) {
            return false;
        }
    }

    private void showLoading(String message) {
        loadingText.setText(message);
        loadingContainer.setVisibility(View.VISIBLE);
        registrationTable.setVisibility(View.GONE);
        emptyStateTextView.setVisibility(View.GONE);
    }

    private void hideLoading() {
        loadingContainer.setVisibility(View.GONE);
        registrationTable.setVisibility(View.VISIBLE);
    }

    private void showEmptyState(String message) {
        emptyStateTextView.setText(message);
        emptyStateTextView.setVisibility(View.VISIBLE);
        registrationTable.setVisibility(View.GONE);
    }

    private String getRowText(TableRow row) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < row.getChildCount(); i++) {
            View v = row.getChildAt(i);
            if (v instanceof TextView) text.append(((TextView) v).getText()).append("\t");
            else if (v instanceof CheckBox) text.append(((CheckBox) v).isChecked() ? "Yes" : "No").append("\t");
        }
        return text.toString();
    }

    private void copyToClipboard(String text) {
        ClipboardManager clipboard = (ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Registration Data", text);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(getContext(), "Copied to clipboard", Toast.LENGTH_SHORT).show();
    }
}