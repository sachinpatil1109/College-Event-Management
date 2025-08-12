package com.example.sachincem;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatImageView;

public class CustomPaymentImageView extends AppCompatImageView {

    public CustomPaymentImageView(Context context) {
        super(context);
        init();
    }

    public CustomPaymentImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CustomPaymentImageView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        // Custom initialization (e.g., set default properties)
        setScaleType(ScaleType.CENTER_CROP); // Example customization
    }

    // Optional: Add custom methods if needed
    public void loadImage(Bitmap bitmap) {
        setImageBitmap(bitmap);
        setVisibility(VISIBLE);
    }
}