package com.hyt.skycast;

public class WeatherModel {
    private double temperature;
    private String description;
    private int humidity;
    private double windSpeed;
    private long sunrise;
    private long sunset;
    private String weatherMain;
    private int weatherId;
    private String cityName;
    
    public WeatherModel() {
        // Default constructor
    }
    
    public WeatherModel(double temperature, String description, int humidity, 
                       double windSpeed, long sunrise, long sunset, String weatherMain, 
                       int weatherId, String cityName) {
        this.temperature = temperature;
        this.description = description;
        this.humidity = humidity;
        this.windSpeed = windSpeed;
        this.sunrise = sunrise;
        this.sunset = sunset;
        this.weatherMain = weatherMain;
        this.weatherId = weatherId;
        this.cityName = cityName;
    }
    
    // Getters
    public double getTemperature() {
        return temperature;
    }
    
    public String getDescription() {
        return description;
    }
    
    public int getHumidity() {
        return humidity;
    }
    
    public double getWindSpeed() {
        return windSpeed;
    }
    
    public long getSunrise() {
        return sunrise;
    }
    
    public long getSunset() {
        return sunset;
    }
    
    public String getWeatherMain() {
        return weatherMain;
    }
    
    public int getWeatherId() {
        return weatherId;
    }
    
    public String getCityName() {
        return cityName;
    }
    
    // Setters
    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public void setHumidity(int humidity) {
        this.humidity = humidity;
    }
    
    public void setWindSpeed(double windSpeed) {
        this.windSpeed = windSpeed;
    }
    
    public void setSunrise(long sunrise) {
        this.sunrise = sunrise;
    }
    
    public void setSunset(long sunset) {
        this.sunset = sunset;
    }
    
    public void setWeatherMain(String weatherMain) {
        this.weatherMain = weatherMain;
    }
    
    public void setWeatherId(int weatherId) {
        this.weatherId = weatherId;
    }
    
    public void setCityName(String cityName) {
        this.cityName = cityName;
    }
    
    @Override
    public String toString() {
        return "WeatherModel{" +
                "temperature=" + temperature +
                ", description='" + description + '\'' +
                ", humidity=" + humidity +
                ", windSpeed=" + windSpeed +
                ", sunrise=" + sunrise +
                ", sunset=" + sunset +
                ", weatherMain='" + weatherMain + '\'' +
                ", weatherId=" + weatherId +
                ", cityName='" + cityName + '\'' +
                '}';
    }
}
