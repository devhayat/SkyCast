package com.hyt.skycast;

import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private EditText etCity;
    private ImageView backgroundImageView;
    private VideoView weatherVideoView;
    private Button btnGetWeather, btnHistory;
    private TextView tvTemperature, tvDescription, tvHumidity, tvWind, tvSunrise, tvSunset, tvSuggestion;
    private LinearLayout weatherCard;
    private ProgressBar progressBar, videoProgressBar;
    private ToggleButton toggleMusic;
    private ImageView ivWeatherIcon;
    private ScrollView mainScrollView;

    private MediaPlayer mediaPlayer;
    private SharedPrefManager sharedPrefManager;
    private ExecutorService executorService;
    private Handler mainHandler;
    private WeatherModel currentWeatherModel;

    private static final String API_KEY = "3f9ba95cd1650d8ff9bf5671d9391463";
    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/weather?q=";

    // Video state tracking
    private boolean isWeatherVideoLoaded = false;
    private String currentVideoName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        initializeServices();
        setupVideoViews();
        setupClickListeners();
        handleIntentData();
    }

    private void initializeViews() {
        try {
            backgroundImageView = findViewById(R.id.backgroundImageView);
            weatherVideoView = findViewById(R.id.weatherVideoView);
            etCity = findViewById(R.id.etCity);
            btnGetWeather = findViewById(R.id.btnGetWeather);
            btnHistory = findViewById(R.id.btnHistory);
            tvTemperature = findViewById(R.id.tvTemperature);
            tvDescription = findViewById(R.id.tvDescription);
            tvHumidity = findViewById(R.id.tvHumidity);
            tvWind = findViewById(R.id.tvWind);
            tvSunrise = findViewById(R.id.tvSunrise);
            tvSunset = findViewById(R.id.tvSunset);
            tvSuggestion = findViewById(R.id.tvSuggestion);
            weatherCard = findViewById(R.id.weatherCard);
            progressBar = findViewById(R.id.progressBar);
            videoProgressBar = findViewById(R.id.videoProgressBar);
            toggleMusic = findViewById(R.id.toggleMusic);
            ivWeatherIcon = findViewById(R.id.ivWeatherIcon);

            // Get the main ScrollView
            mainScrollView = (ScrollView) weatherCard.getParent().getParent();

            // Initial setup
            weatherCard.setVisibility(View.GONE);
            weatherVideoView.setVisibility(View.GONE);
            weatherVideoView.setAlpha(0f);

            // Set default background image
            backgroundImageView.setImageResource(R.drawable.default_weather_bg);

            debugLog("✅ Views initialized successfully with static background");

        } catch (Exception e) {
            debugLog("❌ Error initializing views: " + e.getMessage());
            Toast.makeText(this, "Error initializing views: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void debugLog(String message) {
        System.out.println("🔍 DEBUG: " + message);
    }

    private void initializeServices() {
        try {
            sharedPrefManager = new SharedPrefManager(this);
            executorService = Executors.newFixedThreadPool(2);
            mainHandler = new Handler(Looper.getMainLooper());
            toggleMusic.setChecked(sharedPrefManager.isMusicEnabled());
            debugLog("✅ Services initialized successfully");
        } catch (Exception e) {
            debugLog("❌ Error initializing services: " + e.getMessage());
        }
    }

    private void setupVideoViews() {
        try {
            // Setup weather video (ONLY weather video now, no background video)
            weatherVideoView.setOnPreparedListener(mp -> {
                try {
                    debugLog("🌦️ Weather video prepared successfully: " + currentVideoName);

                    // Hide loading indicator
                    videoProgressBar.setVisibility(View.GONE);

                    mp.setLooping(true);
                    mp.setVolume(0f, 0f); // Mute video (audio comes from MediaPlayer)
                    mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING);

                    // Adjust video size for full screen
                    adjustVideoViewSize(weatherVideoView, mp.getVideoWidth(), mp.getVideoHeight());

                    // Start the weather video
                    weatherVideoView.start();
                    isWeatherVideoLoaded = true;

                    // Make weather video visible with smooth transition
                    weatherVideoView.setVisibility(View.VISIBLE);
                    weatherVideoView.animate()
                            .alpha(1f)
                            .setDuration(1000)
                            .withEndAction(() -> {
                                // Dim the background image when weather video is playing
                                backgroundImageView.animate()
                                        .alpha(0.3f)
                                        .setDuration(500)
                                        .start();
                                debugLog("✅ Background image dimmed, weather video is now prominent");
                            })
                            .start();

                    // Ensure UI stays on top
                    mainScrollView.setVisibility(View.VISIBLE);
                    mainScrollView.setAlpha(1f);

                    debugLog("✅ Weather video is NOW VISIBLE and playing: " + currentVideoName);
                    Toast.makeText(MainActivity.this, "✅ " + currentVideoName + " video loaded!", Toast.LENGTH_SHORT).show();

                } catch (Exception e) {
                    debugLog("❌ Error preparing weather video: " + e.getMessage());
                    handleWeatherVideoError();
                }
            });

            weatherVideoView.setOnErrorListener((mp, what, extra) -> {
                debugLog("❌ Weather video error: what=" + what + ", extra=" + extra);
                handleWeatherVideoError();
                return true;
            });

            // Completion listener for weather video
            weatherVideoView.setOnCompletionListener(mp -> {
                try {
                    debugLog("Weather video completed - restarting");
                    if (weatherVideoView.getVisibility() == View.VISIBLE && isWeatherVideoLoaded) {
                        weatherVideoView.start();
                    }
                } catch (Exception e) {
                    debugLog("Error restarting weather video: " + e.getMessage());
                }
            });

        } catch (Exception e) {
            debugLog("❌ Error setting up video views: " + e.getMessage());
        }
    }

    private void handleWeatherVideoError() {
        try {
            debugLog("Handling weather video error - falling back to background image");

            videoProgressBar.setVisibility(View.GONE);
            weatherVideoView.setVisibility(View.GONE);
            weatherVideoView.setAlpha(0f);
            isWeatherVideoLoaded = false;

            // Restore background image visibility
            backgroundImageView.animate()
                    .alpha(1f)
                    .setDuration(500)
                    .start();

            Toast.makeText(this, "Weather video unavailable - using background image", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            debugLog("❌ Error handling weather video error: " + e.getMessage());
        }
    }

    private void adjustVideoViewSize(VideoView videoView, int videoWidth, int videoHeight) {
        try {
            if (videoWidth > 0 && videoHeight > 0) {
                int screenWidth = getResources().getDisplayMetrics().widthPixels;
                int screenHeight = getResources().getDisplayMetrics().heightPixels;

                float videoAspectRatio = (float) videoWidth / videoHeight;
                float screenAspectRatio = (float) screenWidth / screenHeight;

                ViewGroup.LayoutParams layoutParams = videoView.getLayoutParams();

                if (videoAspectRatio > screenAspectRatio) {
                    layoutParams.width = (int) (screenHeight * videoAspectRatio);
                    layoutParams.height = screenHeight;
                } else {
                    layoutParams.width = screenWidth;
                    layoutParams.height = (int) (screenWidth / videoAspectRatio);
                }

                videoView.setLayoutParams(layoutParams);
                videoView.requestLayout();

                debugLog("Video resized: " + layoutParams.width + "x" + layoutParams.height);
            }
        } catch (Exception e) {
            debugLog("❌ Error adjusting video size: " + e.getMessage());
        }
    }

    private void setupClickListeners() {
        btnGetWeather.setOnClickListener(v -> {
            String city = etCity.getText().toString().trim();
            if (validateCity(city)) getWeatherData(city);
        });

        btnHistory.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Error opening history: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        toggleMusic.setOnCheckedChangeListener((buttonView, isChecked) -> {
            try {
                sharedPrefManager.setMusicEnabled(isChecked);
                if (isChecked && currentWeatherModel != null) {
                    updateWeatherEffects(currentWeatherModel);
                } else if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Error toggling music: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean validateCity(String city) {
        if (city.isEmpty()) {
            Toast.makeText(this, "Enter a city name", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (!city.matches("[a-zA-Z\\s\\-']+") || city.length() < 2) {
            Toast.makeText(this, "Invalid city name", Toast.LENGTH_LONG).show();
            return false;
        }
        return true;
    }

    private void handleIntentData() {
        try {
            Intent intent = getIntent();
            if (intent != null && intent.hasExtra("city")) {
                String city = intent.getStringExtra("city");
                if (city != null && !city.isEmpty()) {
                    etCity.setText(city);
                    getWeatherData(city);
                }
            }
        } catch (Exception e) {
            debugLog("❌ Error handling intent data: " + e.getMessage());
        }
    }

    private void getWeatherData(String city) {
        debugLog("🌍 Getting weather data for: " + city);
        progressBar.setVisibility(View.VISIBLE);
        weatherCard.setVisibility(View.GONE);

        executorService.execute(() -> {
            try {
                String urlString = BASE_URL + city + "&appid=" + API_KEY + "&units=metric";
                URL url = new URL(urlString);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                int responseCode = conn.getResponseCode();
                debugLog("📡 API Response code: " + responseCode);

                if (responseCode == 200) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) response.append(line);
                    reader.close();
                    parseWeatherData(response.toString(), city);
                } else {
                    mainHandler.post(() -> {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(this, "City not found", Toast.LENGTH_LONG).show();
                    });
                }
                conn.disconnect();
            } catch (Exception e) {
                debugLog("❌ Network error: " + e.getMessage());
                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void parseWeatherData(String json, String city) {
        try {
            debugLog("📊 Parsing weather data...");
            JSONObject obj = new JSONObject(json);
            JSONObject main = obj.getJSONObject("main");
            JSONObject wind = obj.getJSONObject("wind");
            JSONObject sys = obj.getJSONObject("sys");
            JSONObject weather = obj.getJSONArray("weather").getJSONObject(0);

            WeatherModel model = new WeatherModel();
            model.setCityName(city);
            model.setTemperature(main.getDouble("temp"));
            model.setHumidity(main.getInt("humidity"));
            model.setWindSpeed(wind.getDouble("speed"));
            model.setSunrise(sys.getLong("sunrise"));
            model.setSunset(sys.getLong("sunset"));
            model.setDescription(weather.getString("description"));
            model.setWeatherMain(weather.getString("main"));
            model.setWeatherId(weather.getInt("id"));

            currentWeatherModel = model;

            debugLog("✅ Weather data parsed - ID: " + model.getWeatherId() + ", Main: " + model.getWeatherMain());

            mainHandler.post(() -> {
                updateUI(model);
                updateWeatherEffects(model); // This will load the weather video
                sharedPrefManager.addCityToHistory(city);
            });
        } catch (Exception e) {
            debugLog("❌ Parse error: " + e.getMessage());
            mainHandler.post(() -> {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(this, "Parse error", Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void updateUI(WeatherModel weather) {
        try {
            debugLog("🎨 Updating UI with weather data");
            progressBar.setVisibility(View.GONE);
            weatherCard.setVisibility(View.VISIBLE);

            tvTemperature.setText(String.format("%.0f°C", weather.getTemperature()));
            tvDescription.setText(WeatherUtils.capitalizeWords(weather.getDescription()));
            tvHumidity.setText("💧 Humidity: " + weather.getHumidity() + "%");
            tvWind.setText("💨 Wind: " + weather.getWindSpeed() + " m/s");

            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            tvSunrise.setText("🌅 Sunrise: " + sdf.format(new Date(weather.getSunrise() * 1000)));
            tvSunset.setText("🌇 Sunset: " + sdf.format(new Date(weather.getSunset() * 1000)));
            tvSuggestion.setText(WeatherUtils.generateSmartSuggestion(weather));

            // Ensure UI stays visible on top
            mainScrollView.setVisibility(View.VISIBLE);
            mainScrollView.setAlpha(1f);

            // Apply fade in animation to weather card
            weatherCard.startAnimation(android.view.animation.AnimationUtils.loadAnimation(this, R.anim.fade_in));

            debugLog("✅ UI updated successfully");
        } catch (Exception e) {
            debugLog("❌ Error updating UI: " + e.getMessage());
        }
    }

    private void updateWeatherEffects(WeatherModel weather) {
        try {
            debugLog("🎬 Updating weather effects for weather ID: " + weather.getWeatherId());

            // Stop current music
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                mediaPlayer.release();
                mediaPlayer = null;
            }

            String videoFile = determineVideoFile(weather.getWeatherId());
            int musicRes = determineMusicResource(weather.getWeatherId());

            debugLog("🎥 Selected video: " + videoFile + " for weather ID: " + weather.getWeatherId());

            // Always load weather video when weather changes
            loadWeatherVideo(videoFile);

            // Play music if enabled
            if (sharedPrefManager.isMusicEnabled()) {
                try {
                    mediaPlayer = MediaPlayer.create(this, musicRes);
                    if (mediaPlayer != null) {
                        mediaPlayer.setLooping(true);
                        mediaPlayer.start();
                        debugLog("🎵 Weather music started");
                    }
                } catch (Exception e) {
                    debugLog("❌ Error loading weather music: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            debugLog("❌ Error updating weather effects: " + e.getMessage());
        }
    }

    private String determineVideoFile(int weatherId) {
        if (weatherId >= 200 && weatherId < 300) {
            return "storm_video";
        } else if (weatherId >= 300 && weatherId < 600) {
            return "rain_video";
        } else if (weatherId >= 600 && weatherId < 700) {
            return "snow_video";
        } else if (weatherId >= 700 && weatherId < 800) {
            return "fog_video";
        } else if (weatherId == 800) {
            return "sunny_video";
        } else if (weatherId == 801 || weatherId == 802 || weatherId == 803 || weatherId == 804) {
            return "cloudy_videoo";
        } else {
            return "sunny_video"; // fallback
        }
    }




    private int determineMusicResource(int weatherId) {
        if (weatherId >= 200 && weatherId < 300) {
            return R.raw.storm;
        } else if (weatherId >= 300 && weatherId < 600) {
            return R.raw.rain;
        } else if (weatherId >= 600 && weatherId < 700) {
            return R.raw.snow;
        } else if (weatherId >= 700 && weatherId < 800) {
            return R.raw.fog;
        } else if (weatherId == 800) {
            return R.raw.sunny;
        } else if (weatherId == 801 || weatherId == 802 || weatherId == 803 || weatherId == 804) {
            return R.raw.snow;
        } else {
            return R.raw.sunny ;
        }
    }



    private void loadWeatherVideo(String videoName) {
        try {
            debugLog("🎬 Loading weather video: " + videoName);

            videoProgressBar.setVisibility(View.VISIBLE);

            // Stop current weather video if playing
            if (weatherVideoView.isPlaying()) {
                weatherVideoView.stopPlayback();
                debugLog("⏹️ Stopped previous weather video");
            }

            // Reset weather video state
            weatherVideoView.setVisibility(View.VISIBLE);
            weatherVideoView.setAlpha(0f); // Start invisible, will fade in when ready
            isWeatherVideoLoaded = false;

            // Update current video name
            currentVideoName = videoName;

            // Load the video
            Uri uri = Uri.parse("android.resource://" + getPackageName() + "/raw/" + videoName);
            weatherVideoView.setVideoURI(uri);

            debugLog("📹 Weather video URI set: " + uri.toString());
            Toast.makeText(this, "🎬 Loading " + videoName + "...", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            debugLog("❌ Error loading weather video: " + e.getMessage());
            handleWeatherVideoError();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        debugLog("⏸️ Activity paused");
        try {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) mediaPlayer.pause();
            if (weatherVideoView != null && weatherVideoView.isPlaying()) weatherVideoView.pause();
        } catch (Exception e) {
            debugLog("❌ Error in onPause: " + e.getMessage());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        debugLog("▶️ Activity resumed");
        try {
            if (sharedPrefManager.isMusicEnabled() && mediaPlayer != null) mediaPlayer.start();
            if (weatherVideoView != null && weatherVideoView.getVisibility() == View.VISIBLE && isWeatherVideoLoaded) {
                weatherVideoView.start();
            }
        } catch (Exception e) {
            debugLog("❌ Error in onResume: " + e.getMessage());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        debugLog("🗑️ Activity destroyed");
        try {
            if (mediaPlayer != null) {
                mediaPlayer.release();
                mediaPlayer = null;
            }
            if (weatherVideoView != null) weatherVideoView.stopPlayback();
            if (executorService != null) executorService.shutdown();
        } catch (Exception e) {
            debugLog("❌ Error in onDestroy: " + e.getMessage());
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        debugLog("⏹️ Activity stopped");
        try {
            if (weatherVideoView != null && weatherVideoView.isPlaying()) weatherVideoView.pause();
        } catch (Exception e) {
            debugLog("❌ Error in onStop: " + e.getMessage());
        }
    }
}
