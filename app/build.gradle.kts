plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.example.sachincem"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.sachincem"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    // Add this to resolve META-INF/DEPENDENCIES conflict
    packaging {
        resources {
            excludes += "/META-INF/DEPENDENCIES"
        }
    }
}

dependencies {
    // Core AndroidX libraries (from libs if defined, otherwise explicit)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // Firebase (explicit versions, avoid duplicates)
    implementation("com.google.firebase:firebase-auth:23.2.0")
    implementation("com.google.firebase:firebase-database:21.0.0")
    implementation("com.google.firebase:firebase-storage:21.0.1")
    implementation("com.firebaseui:firebase-ui-database:8.0.0")

    // AndroidX explicit versions (remove if already in libs)
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.2.1")

    // Image Processing
    implementation("com.github.bumptech.glide:glide:4.15.1")
    implementation(libs.play.services.cast.tv)
    annotationProcessor("com.github.bumptech.glide:compiler:4.15.1")


    // Networking
    implementation("com.squareup.okhttp3:okhttp:4.9.3")

    // Google Sheets API (use only one version, latest recommended)
    implementation("com.google.apis:google-api-services-sheets:v4-rev20230815-2.0.0") // Latest as of 2023
    implementation("com.google.api-client:google-api-client:2.0.0") // Updated to latest
    implementation("com.google.auth:google-auth-library-oauth2-http:1.19.0") // Updated to latest

    // ViewPager2
    implementation("androidx.viewpager2:viewpager2:1.0.0")
    // TabLayout (Material Components)
    implementation("com.google.android.material:material:1.9.0")
    // Picasso for image loading
    implementation("com.squareup.picasso:picasso:2.71828")
    // CardView (already added in previous steps)
    implementation("androidx.cardview:cardview:1.0.0")

    // Add to your app's build.gradle (Module level)
    implementation("com.google.android.material:material:1.9.0") // Use latest version

    implementation("com.cloudinary:cloudinary-android:2.3.1")

//    implementation("androidmads.library.qrgen:qrgen:1.0.4") // Library for QR code generation

    implementation("com.google.zxing:core:3.5.3")

    implementation ("androidx.activity:activity:1.8.0")

    implementation ("com.github.rubensousa:gravitysnaphelper:2.2.2")

    implementation ("com.journeyapps:zxing-android-embedded:4.3.0")


    // Test dependencies
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
}