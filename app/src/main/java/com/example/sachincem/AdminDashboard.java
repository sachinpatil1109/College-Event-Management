package com.example.sachincem;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class AdminDashboard extends AppCompatActivity {

    //number of selected tab, we have 5 tabs so value must lie between 1-5, default value is 1 because first tab is selected by default.
    private int selectedTab = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        final LinearLayout eventlayout = findViewById(R.id.admineventLayout);
        final LinearLayout stdlayout = findViewById(R.id.adminstdLayout);
        final LinearLayout addlayout = findViewById(R.id.adminaddLayout);
        final LinearLayout profillayout = findViewById(R.id.adminProfileLayout);

        final ImageView eventimg = findViewById(R.id.admineventImg);
        final ImageView stdimg = findViewById(R.id.adminstdImg);
        final ImageView addimg = findViewById(R.id.adminaddImg);
        final ImageView profilimg = findViewById(R.id.adminProfileImg);

        final TextView eventtxt = findViewById(R.id.admineventtxt);
        final TextView stdtxt = findViewById(R.id.adminstdtxt);
        final TextView addtxt = findViewById(R.id.adminaddtxt);
        final TextView profiltext = findViewById(R.id.adminProfiletxt);

        final LinearLayout bottombar = findViewById(R.id.bottomBar);

        //set home fragment by default
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, admin_event_fragment.class,null)
                .commit();

        eventlayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //check if home is already selected or not.

                if (selectedTab != 1) {

                    // set default home fragment
                    getSupportFragmentManager().beginTransaction()
                            .setReorderingAllowed(true)
                            .replace(R.id.fragmentContainer, admin_event_fragment.class,null)
                            .commit();


                    // selector other tabs expect home tab
                    stdtxt.setVisibility(View.GONE);
                    addtxt.setVisibility(View.GONE);
                    profiltext.setVisibility(View.GONE);

                    stdimg.setImageResource(R.drawable.admin_std_icon);
                    addimg.setImageResource(R.drawable.admin_add_icon);
                    profilimg.setImageResource(R.drawable.admin_profile_icon);

                    stdlayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));
                    addlayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));
                    profillayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));

                    // select home tab
                    eventtxt.setVisibility(View.VISIBLE);
                    eventimg.setImageResource(R.drawable.admin_event_selector_icon);
                    eventlayout.setBackgroundResource(R.drawable.round_back_admin_event_100);

                    // create animation

                    ScaleAnimation scaleAnimation = new ScaleAnimation(0.8f,1.0f,1f,1.0f, ScaleAnimation.RELATIVE_TO_SELF,0.0f, Animation.RELATIVE_TO_SELF,0.0f);
                    scaleAnimation.setDuration(200);
                    scaleAnimation.setFillAfter(true);
                    eventlayout.startAnimation(scaleAnimation);

                    // set 1st tab as selected tab
                    selectedTab = 1;
                }
            }
        });

        stdlayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //check if home is already selected or not.

                if (selectedTab != 2) {

                    // set default home fragment
                    getSupportFragmentManager().beginTransaction()
                            .setReorderingAllowed(true)
                            .replace(R.id.fragmentContainer, admin_std_fragment.class,null)
                            .commit();


                    // selector other tabs expect home tab
                    eventtxt.setVisibility(View.GONE);
                    addtxt.setVisibility(View.GONE);
                    profiltext.setVisibility(View.GONE);

                    eventimg.setImageResource(R.drawable.admin_event_icon);
                    addimg.setImageResource(R.drawable.admin_add_icon);
                    profilimg.setImageResource(R.drawable.admin_profile_icon);

                    eventlayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));
                    addlayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));
                    profillayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));

                    // select home tab
                    stdtxt.setVisibility(View.VISIBLE);
                    stdimg.setImageResource(R.drawable.admin_std_selector_icon);
                    stdlayout.setBackgroundResource(R.drawable.round_back_admin_std_100);

                    // create animation

                    ScaleAnimation scaleAnimation = new ScaleAnimation(0.8f,1.0f,1f,1.0f, ScaleAnimation.RELATIVE_TO_SELF,0.0f, Animation.RELATIVE_TO_SELF,0.0f);
                    scaleAnimation.setDuration(200);
                    scaleAnimation.setFillAfter(true);
                    stdlayout.startAnimation(scaleAnimation);

                    // set 1st tab as selected tab
                    selectedTab = 2;
                }
            }
        });

        addlayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //check if home is already selected or not.

                if (selectedTab != 3) {

                    // set default home fragment
                    getSupportFragmentManager().beginTransaction()
                            .setReorderingAllowed(true)
                            .replace(R.id.fragmentContainer, admin_add_fragment.class,null)
                            .commit();


                    // selector other tabs expect home tab
                    eventtxt.setVisibility(View.GONE);
                    stdtxt.setVisibility(View.GONE);
                    profiltext.setVisibility(View.GONE);

                    eventimg.setImageResource(R.drawable.admin_event_icon);
                    stdimg.setImageResource(R.drawable.admin_std_icon);
                    profilimg.setImageResource(R.drawable.admin_profile_icon);

                    eventlayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));
                    stdlayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));
                    profillayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));

                    // select home tab
                    addtxt.setVisibility(View.VISIBLE);
                    addimg.setImageResource(R.drawable.admin_add_selector_icon);
                    addlayout.setBackgroundResource(R.drawable.round_back_admin_add_100);

                    // create animation

                    ScaleAnimation scaleAnimation = new ScaleAnimation(0.8f,1.0f,1f,1.0f, ScaleAnimation.RELATIVE_TO_SELF,0.0f, Animation.RELATIVE_TO_SELF,0.0f);
                    scaleAnimation.setDuration(200);
                    scaleAnimation.setFillAfter(true);
                    addlayout.startAnimation(scaleAnimation);

                    // set 1st tab as selected tab
                    selectedTab = 3;
                }
            }
        });

        profillayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //check if home is already selected or not.

                if (selectedTab != 4) {

                    // set default home fragment
                    getSupportFragmentManager().beginTransaction()
                            .setReorderingAllowed(true)
                            .replace(R.id.fragmentContainer, admin_profile_fragment.class,null)
                            .commit();


                    // selector other tabs expect home tab
                    eventtxt.setVisibility(View.GONE);
                    stdtxt.setVisibility(View.GONE);
                    addtxt.setVisibility(View.GONE);

                    eventimg.setImageResource(R.drawable.admin_event_icon);
                    stdimg.setImageResource(R.drawable.admin_std_icon);
                    addimg.setImageResource(R.drawable.admin_add_icon);

                    eventlayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));
                    stdlayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));
                    addlayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));

                    // select home tab
                    profiltext.setVisibility(View.VISIBLE);
                    profilimg.setImageResource(R.drawable.admin_profile_selector_icon);
                    profillayout.setBackgroundResource(R.drawable.round_back_admin_profile_100);

                    // create animation

                    ScaleAnimation scaleAnimation = new ScaleAnimation(0.8f,1.0f,1f,1.0f, ScaleAnimation.RELATIVE_TO_SELF,0.0f, Animation.RELATIVE_TO_SELF,0.0f);
                    scaleAnimation.setDuration(200);
                    scaleAnimation.setFillAfter(true);
                    profillayout.startAnimation(scaleAnimation);

                    // set 1st tab as selected tab
                    selectedTab = 4;
                }
            }
        });

    }


}
