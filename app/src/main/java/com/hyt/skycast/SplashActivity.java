package com.hyt.skycast;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    
    private static final int SPLASH_DURATION = 2000; // 2 seconds
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        
        try {
            TextView tvWelcome = findViewById(R.id.tvWelcome);
            tvWelcome.startAnimation(android.view.animation.AnimationUtils.loadAnimation(this, R.anim.fade_in));
            
            new Handler().postDelayed(() -> {
                try {
                    Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                } catch (Exception e) {
                    Toast.makeText(SplashActivity.this, "Error starting main activity: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }, SPLASH_DURATION);
            
        } catch (Exception e) {
            Toast.makeText(this, "Error in splash screen: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            // If splash fails, go directly to main activity
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }
    }
}
