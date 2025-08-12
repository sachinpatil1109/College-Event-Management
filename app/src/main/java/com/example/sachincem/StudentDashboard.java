package com.example.sachincem;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class StudentDashboard extends AppCompatActivity {

    //number of selected tab, we have 5 tabs so value must lie between 1-5, default value is 1 because first tab is selected by default.
    private int selectedTab = 1;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        final LinearLayout homelayout = findViewById(R.id.stdhomeLayout);
        final LinearLayout eventlayout = findViewById(R.id.stdEventLayout);
        final LinearLayout registorlayout = findViewById(R.id.stdRegisterLayout);
        final LinearLayout profillayout = findViewById(R.id.stdProfileLayout);

        final ImageView homeimg = findViewById(R.id.stdhomeImg);
        final ImageView eventimg = findViewById(R.id.stdEventImg);
        final ImageView registorimg = findViewById(R.id.stdRegisterImg);
        final ImageView profilimg = findViewById(R.id.stdProfileImg);

        final TextView hometxt = findViewById(R.id.stdhometxt);
        final TextView eventtxt = findViewById(R.id.stdEventtxt);
        final TextView registortxt = findViewById(R.id.stdRegistertxt);
        final TextView profiltxt = findViewById(R.id.stdProfiletxt);

        final LinearLayout bottombar = findViewById(R.id.bottomBar);



        //set home fragment by default
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, std_home_fragment.class,null)
                .commit();


        homelayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //check if home is already selected or not.

                if (selectedTab != 1) {

                    // set default home fragment
                    getSupportFragmentManager().beginTransaction()
                            .setReorderingAllowed(true)
                            .replace(R.id.fragmentContainer, std_home_fragment.class,null)
                            .commit();


                    // selector other tabs expect home tab
                    eventtxt.setVisibility(View.GONE);
                    registortxt.setVisibility(View.GONE);
                    profiltxt.setVisibility(View.GONE);

                    eventimg.setImageResource(R.drawable.std_event_icon);
                    registorimg.setImageResource(R.drawable.std_registor_icon);
                    profilimg.setImageResource(R.drawable.std_profile_icon);

                    eventlayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));
                    registorlayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));
                    profillayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));

                    // select home tab
                    hometxt.setVisibility(View.VISIBLE);
                    homeimg.setImageResource(R.drawable.std_home_selector_icon);
                    homelayout.setBackgroundResource(R.drawable.round_back_std_home_100);

                    // create animation

                    ScaleAnimation scaleAnimation = new ScaleAnimation(0.8f,1.0f,1f,1.0f, ScaleAnimation.RELATIVE_TO_SELF,0.0f, Animation.RELATIVE_TO_SELF,0.0f);
                    scaleAnimation.setDuration(200);
                    scaleAnimation.setFillAfter(true);
                    homelayout.startAnimation(scaleAnimation);

                    // set 1st tab as selected tab
                    selectedTab = 1;
                }
            }
        });


        eventlayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //check if event tab  is already selected or not.

                if (selectedTab != 2) {

                    // set default Event fragment
                    getSupportFragmentManager().beginTransaction()
                            .setReorderingAllowed(true)
                            .replace(R.id.fragmentContainer, std_event_fragment.class,null)
                            .commit();

                    // selector other tabs expect event tab
                    hometxt.setVisibility(View.GONE);
                    registortxt.setVisibility(View.GONE);
                    profiltxt.setVisibility(View.GONE);

                    homeimg.setImageResource(R.drawable.std_home_icon);
                    registorimg.setImageResource(R.drawable.std_registor_icon);
                    profilimg.setImageResource(R.drawable.std_profile_icon);

                    homelayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));
                    registorlayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));
                    profillayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));

                    // select event tab
                    eventtxt.setVisibility(View.VISIBLE);
                    eventimg.setImageResource(R.drawable.std_event_selector_icon);
                    eventlayout.setBackgroundResource(R.drawable.round_back_std_event_100);



                    // create animation

                    ScaleAnimation scaleAnimation = new ScaleAnimation(0.8f,1.0f,1f,1.0f, ScaleAnimation.RELATIVE_TO_SELF,1.0f, Animation.RELATIVE_TO_SELF,0.0f);
                    scaleAnimation.setDuration(200);
                    scaleAnimation.setFillAfter(true);
                    eventlayout.startAnimation(scaleAnimation);

                    // set 2nd tab as selected tab
                    selectedTab = 2;
                }

            }
        });

        registorlayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //check if registor tab  is already selected or not.

                if (selectedTab != 3) {

                    // set default Registor fragment
                    getSupportFragmentManager().beginTransaction()
                            .setReorderingAllowed(true)
                            .replace(R.id.fragmentContainer, std_register_fragment.class,null)
                            .commit();

                    // selector other tabs expect registor tab
                    hometxt.setVisibility(View.GONE);
                    eventtxt.setVisibility(View.GONE);
                    profiltxt.setVisibility(View.GONE);

                    homeimg.setImageResource(R.drawable.std_home_icon);
                    eventimg.setImageResource(R.drawable.std_event_icon);
                    profilimg.setImageResource(R.drawable.std_profile_icon);

                    homelayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));
                    eventlayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));
                    profillayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));

                    // select event tab
                    registortxt.setVisibility(View.VISIBLE);
                    registorimg.setImageResource(R.drawable.std_registor_icon);
                    registorlayout.setBackgroundResource(R.drawable.round_back_std_register_100);

                    // create animation

                    ScaleAnimation scaleAnimation = new ScaleAnimation(0.8f,1.0f,1f,1.0f, ScaleAnimation.RELATIVE_TO_SELF,1.0f, Animation.RELATIVE_TO_SELF,0.0f);
                    scaleAnimation.setDuration(200);
                    scaleAnimation.setFillAfter(true);
                    registorlayout.startAnimation(scaleAnimation);

                    // set 3rd tab as selected tab
                    selectedTab = 3;
                }

            }
        });


        profillayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //check if profil tab  is already selected or not.

                if (selectedTab != 4) {

                    // set default Profile fragment
                    getSupportFragmentManager().beginTransaction()
                            .setReorderingAllowed(true)
                            .replace(R.id.fragmentContainer, std_profile_fragment.class,null)
                            .commit();

                    // selector other tabs expect profile tab
                    hometxt.setVisibility(View.GONE);
                    eventtxt.setVisibility(View.GONE);
                    registortxt.setVisibility(View.GONE);

                    homeimg.setImageResource(R.drawable.std_home_icon);
                    eventimg.setImageResource(R.drawable.std_event_icon);
                    registorimg.setImageResource(R.drawable.std_registor_icon);

                    homelayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));
                    eventlayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));
                    registorlayout.setBackgroundColor(getResources().getColor(android.R.color.transparent));


                    // select event tab
                    profiltxt.setVisibility(View.VISIBLE);
                    profilimg.setImageResource(R.drawable.std_profile_selector_icon);
                    profillayout.setBackgroundResource(R.drawable.round_back_std_profile_100);

                    // create animation

                    ScaleAnimation scaleAnimation = new ScaleAnimation(0.8f,1.0f,1f,1.0f, ScaleAnimation.RELATIVE_TO_SELF,1.0f, Animation.RELATIVE_TO_SELF,0.0f);
                    scaleAnimation.setDuration(200);
                    scaleAnimation.setFillAfter(true);
                    profillayout.startAnimation(scaleAnimation);

                    // set 5th tab as selected tab
                    selectedTab = 4;
                }

            }
        });

    }





}
