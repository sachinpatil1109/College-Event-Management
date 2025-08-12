package com.example.sachincem;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class admin_profile_fragment extends Fragment {

    private TextView txtName, txtEmail, txtRole;
    private ImageView imgProfile;
    private Button btnLogout;
    private DatabaseReference userRef;
    private FirebaseAuth auth;
    private SharedPreferences prefs;
    private static final String PREF_NAME = "ProfilePrefs";
    private static final String KEY_IMAGE_PATH = "profile_image_path";
    private static final int STORAGE_PERMISSION_CODE = 1;

    private ActivityResultLauncher<Intent> imagePickerLauncher;

    public admin_profile_fragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_std_profile, container, false);

        // Permission check
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(),
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, STORAGE_PERMISSION_CODE);
        }

        // Initialize UI components
        txtName = view.findViewById(R.id.stdtxtName);
        txtEmail = view.findViewById(R.id.stdtxtEmail);
        txtRole = view.findViewById(R.id.stdtxtRole);
        imgProfile = view.findViewById(R.id.imgProfile);
        btnLogout = view.findViewById(R.id.stdbtnLogout);

        // Initialize SharedPreferences
        prefs = requireActivity().getSharedPreferences(PREF_NAME, 0);

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        if (user != null) {
            userRef = FirebaseDatabase.getInstance().getReference("Users").child(user.getUid());
            loadUserProfile();
        }

        // Load saved image
        loadSavedImage();

        // Image picker launcher with resize only
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == requireActivity().RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        try {
                            Bitmap bitmap = MediaStore.Images.Media.getBitmap(
                                    requireActivity().getContentResolver(), imageUri);
                            int targetSize = (int) (120 * getResources().getDisplayMetrics().density);
                            Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, targetSize, targetSize, true);
                            imgProfile.setImageBitmap(resizedBitmap);
                            saveImageToInternalStorage(resizedBitmap);
                        } catch (IOException e) {
                            e.printStackTrace();
                            Toast.makeText(getActivity(), "Failed to load image", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        // Set click listener for image upload
        imgProfile.setOnClickListener(v -> pickImage());

        // Logout Button
        btnLogout.setOnClickListener(v -> logoutUser());

        return view;
    }

    private void loadUserProfile() {
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String name = snapshot.child("name").getValue(String.class);
                    String email = snapshot.child("email").getValue(String.class);
                    String role = snapshot.child("role").getValue(String.class);

                    txtName.setText(name);
                    txtEmail.setText(email);
                    txtRole.setText(role);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getActivity(), "Failed to load profile", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void pickImage() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED) {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        } else {
            ActivityCompat.requestPermissions(requireActivity(),
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, STORAGE_PERMISSION_CODE);
        }
    }

    private void saveImageToInternalStorage(Bitmap bitmap) {
        try {
            File file = new File(requireActivity().getFilesDir(), "profile_image.jpg");
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
            fos.close();

            SharedPreferences.Editor editor = prefs.edit();
            editor.putString(KEY_IMAGE_PATH, file.getAbsolutePath());
            editor.apply();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(getActivity(), "Failed to save image", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadSavedImage() {
        String imagePath = prefs.getString(KEY_IMAGE_PATH, null);
        if (imagePath != null) {
            Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
            if (bitmap != null) {
                int targetSize = (int) (120 * getResources().getDisplayMetrics().density);
                Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, targetSize, targetSize, true);
                imgProfile.setImageBitmap(resizedBitmap);
            } else {
                imgProfile.setImageResource(R.drawable.adminlogo);
            }
        } else {
            imgProfile.setImageResource(R.drawable.adminlogo);
        }
    }

    private void logoutUser() {
        FirebaseAuth.getInstance().signOut();
        startActivity(new Intent(requireActivity(), LoginActivity.class));
        requireActivity().finish();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                pickImage();
            } else {
                Toast.makeText(getActivity(), "Storage permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}