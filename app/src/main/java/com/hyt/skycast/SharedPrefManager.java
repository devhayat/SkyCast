package com.hyt.skycast;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SharedPrefManager {
    
    private static final String PREF_NAME = "WeatherAppPrefs";
    private static final String KEY_SEARCH_HISTORY = "search_history";
    private static final String KEY_MUSIC_ENABLED = "music_enabled";
    private static final int MAX_HISTORY_SIZE = 5;
    
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    
    public SharedPrefManager(Context context) {
        try {
            sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            editor = sharedPreferences.edit();
        } catch (Exception e) {
            // Handle initialization error
        }
    }
    
    public void addCityToHistory(String city) {
        try {
            List<String> history = getSearchHistory();
            
            // Remove city if it already exists (to avoid duplicates)
            history.remove(city.toLowerCase());
            
            // Add city to the beginning of the list
            history.add(0, city.toLowerCase());
            
            // Keep only the last 5 cities
            if (history.size() > MAX_HISTORY_SIZE) {
                history = history.subList(0, MAX_HISTORY_SIZE);
            }
            
            // Convert list to set for SharedPreferences
            Set<String> historySet = new HashSet<>(history);
            editor.putStringSet(KEY_SEARCH_HISTORY, historySet);
            editor.apply();
            
        } catch (Exception e) {
            // Handle error adding city to history
        }
    }
    
    public List<String> getSearchHistory() {
        try {
            Set<String> historySet = sharedPreferences.getStringSet(KEY_SEARCH_HISTORY, new HashSet<>());
            return new ArrayList<>(historySet);
        } catch (Exception e) {
            return new ArrayList<>(); // Return empty list if error occurs
        }
    }
    
    public void clearHistory() {
        try {
            editor.remove(KEY_SEARCH_HISTORY);
            editor.apply();
        } catch (Exception e) {
            // Handle error clearing history
        }
    }
    
    public void setMusicEnabled(boolean enabled) {
        try {
            editor.putBoolean(KEY_MUSIC_ENABLED, enabled);
            editor.apply();
        } catch (Exception e) {
            // Handle error setting music preference
        }
    }
    
    public boolean isMusicEnabled() {
        try {
            return sharedPreferences.getBoolean(KEY_MUSIC_ENABLED, true); // Default to enabled
        } catch (Exception e) {
            return true; // Default to enabled if error occurs
        }
    }
}
