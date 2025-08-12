package com.example.sachincem;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.CycleInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class SplashActivity extends AppCompatActivity {
    private FirebaseAuth auth;
    private LinearLayout loadingDots;
    private View dot1, dot2, dot3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

//        // Initialize views
//        TextView titleText = findViewById(R.id.collegetxt);
//        Animation fadeInScale = AnimationUtils.loadAnimation(this, R.anim.fade_in_scale);
//        titleText.startAnimation(fadeInScale);
//
//        ImageView left_icon = findViewById(R.id.welcome1_image);
//        Animation slideLeft = AnimationUtils.loadAnimation(this, R.anim.slide_left);
//        left_icon.startAnimation(slideLeft);
//
//        ImageView Right_icon = findViewById(R.id.welcome2_image);
//        Animation slideright = AnimationUtils.loadAnimation(this, R.anim.slide_right);
//        Right_icon.startAnimation(slideright);
//
        ImageView fliptxt = findViewById(R.id.img);
        Animation zoomIn = AnimationUtils.loadAnimation(this, R.anim.zoom_in);
        fliptxt.startAnimation(zoomIn);




        loadingDots = findViewById(R.id.loading_dots);
        dot1 = findViewById(R.id.dot1);
        dot2 = findViewById(R.id.dot2);
        dot3 = findViewById(R.id.dot3);

        // Start animations
        startAnimations();

        // Initialize Firebase Auth
        auth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = auth.getCurrentUser();

        // Delay navigation until animations complete (2.5 seconds)
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (currentUser != null) {
                navigateToDashboard();
            } else {
                transitionToActivity(SignupActivity.class);
            }
        }, 2000); // Increased to 2ms to match animation duration
    }

    private void startAnimations() {
        // Loading dots animation
        loadingDots.animate()
                .alpha(1f)
                .setDuration(500)
                .setStartDelay(1000)
                .start();

        // Individual dot animations
        animateDot(dot1, 1200);
        animateDot(dot2, 1400);
        animateDot(dot3, 1600);
    }

    private void animateDot(View dot, long delay) {
        dot.animate()
                .translationY(-20f)
                .setDuration(500)
                .setStartDelay(delay)
                .setInterpolator(new CycleInterpolator(2f))
                .withEndAction(() -> dot.animate()
                        .translationY(0f)
                        .setDuration(500)
                        .start())
                .start();
    }

    private void navigateToDashboard() {
        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("Users")
                .child(auth.getCurrentUser().getUid());

        dbRef.get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                String role = snapshot.child("role").getValue(String.class);
                Class<?> targetActivity;
                if ("Student".equals(role)) {
                    targetActivity = StudentDashboard.class;
                } else if ("Admin".equals(role)) {
                    targetActivity = AdminDashboard.class;
                } else {
                    targetActivity = SignupActivity.class;
                }
                transitionToActivity(targetActivity);
            } else {
                transitionToActivity(SignupActivity.class);
            }
        }).addOnFailureListener(e -> transitionToActivity(SignupActivity.class));
    }

    private void transitionToActivity(Class<?> targetActivity) {
        // Fade out animation before transition
        findViewById(android.R.id.content).animate()
                .alpha(0f)
                .setDuration(500)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        startActivity(new Intent(SplashActivity.this, targetActivity));
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                        finish();
                    }
                })
                .start();
    }
}