package com.hyt.skycast;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {
    
    private LinearLayout historyContainer;
    private TextView tvNoHistory;
    private SharedPrefManager sharedPrefManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        
        initializeViews();
        loadHistory();
    }
    
    private void initializeViews() {
        try {
            historyContainer = findViewById(R.id.historyContainer);
            tvNoHistory = findViewById(R.id.tvNoHistory);
            sharedPrefManager = new SharedPrefManager(this);
        } catch (Exception e) {
            Toast.makeText(this, "Error initializing views: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void loadHistory() {
        try {
            List<String> history = sharedPrefManager.getSearchHistory();
            
            if (history.isEmpty()) {
                tvNoHistory.setVisibility(View.VISIBLE);
                historyContainer.setVisibility(View.GONE);
            } else {
                tvNoHistory.setVisibility(View.GONE);
                historyContainer.setVisibility(View.VISIBLE);
                
                for (String city : history) {
                    addHistoryItem(city);
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading history: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void addHistoryItem(String city) {
        try {
            View historyItem = LayoutInflater.from(this).inflate(R.layout.history_item, historyContainer, false);
            
            TextView tvCityName = historyItem.findViewById(R.id.tvCityName);
            TextView tvLastSearched = historyItem.findViewById(R.id.tvLastSearched);
            
            tvCityName.setText(WeatherUtils.capitalizeWords(city));
            
            // Show current time as last searched (you can enhance this to store actual timestamps)
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault());
            tvLastSearched.setText("Last searched: " + sdf.format(new Date()));
            
            historyItem.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent();
                    intent.putExtra("selected_city", city);
                    setResult(RESULT_OK, intent);
                    
                    // Go back to MainActivity with selected city
                    Intent mainIntent = new Intent(HistoryActivity.this, MainActivity.class);
                    mainIntent.putExtra("city", city);
                    startActivity(mainIntent);
                    finish();
                } catch (Exception e) {
                    Toast.makeText(HistoryActivity.this, "Error selecting city: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
            
            historyContainer.addView(historyItem);
            
        } catch (Exception e) {
            Toast.makeText(this, "Error adding history item: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
