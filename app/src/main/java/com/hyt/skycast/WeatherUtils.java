package com.hyt.skycast;

public class WeatherUtils {
    
    public static String capitalizeWords(String text) {
        try {
            if (text == null || text.isEmpty()) {
                return text;
            }
            
            String[] words = text.split(" ");
            StringBuilder result = new StringBuilder();
            
            for (String word : words) {
                if (word.length() > 0) {
                    result.append(Character.toUpperCase(word.charAt(0)))
                          .append(word.substring(1).toLowerCase())
                          .append(" ");
                }
            }
            
            return result.toString().trim();
        } catch (Exception e) {
            return text; // Return original text if error occurs
        }
    }
    
    public static String generateSmartSuggestion(WeatherModel weather) {
        try {
            double temp = weather.getTemperature();
            String condition = weather.getWeatherMain().toLowerCase();
            int weatherId = weather.getWeatherId();
            
            // Thunderstorm (200-299)
            if (weatherId >= 200 && weatherId < 300) {
                return "⛈️ Thunderstorm warning! Stay indoors and avoid outdoor activities. Unplug electronics.";
            }
            // Drizzle (300-399)
            else if (weatherId >= 300 && weatherId < 400) {
                return "🌦️ Light drizzle outside. A light jacket and umbrella would be perfect.";
            }
            // Rain (500-599)
            else if (weatherId >= 500 && weatherId < 600) {
                if (weatherId >= 520 && weatherId <= 531) {
                    return "🌧️ Heavy rain! Don't forget your umbrella and waterproof jacket.";
                } else {
                    return "☔ It's raining! Carry an umbrella and drive carefully.";
                }
            }
            // Snow (600-699)
            else if (weatherId >= 600 && weatherId < 700) {
                return "❄️ Snow alert! Bundle up warm, wear non-slip shoes, and drive very carefully.";
            }
            // Atmosphere - Fog, Mist, Haze (700-799)
            else if (weatherId >= 700 && weatherId < 800) {
                if (weatherId == 701 || weatherId == 741) {
                    return "🌫️ Foggy conditions ahead. Use headlights and drive slowly for safety.";
                } else if (weatherId == 711) {
                    return "💨 Smoky conditions. Consider staying indoors if you have respiratory issues.";
                } else if (weatherId == 721) {
                    return "🌫️ Hazy weather. Visibility might be reduced, drive carefully.";
                } else {
                    return "🌫️ Misty conditions. Take care while driving and use headlights.";
                }
            }
            // Clear Sky (800)
            else if (weatherId == 800) {
                if (temp > 30) {
                    return "☀️ Bright sunny day but very hot! Stay hydrated, use sunscreen, and seek shade.";
                } else if (temp > 25) {
                    return "☀️ Perfect sunny weather! Great day for outdoor activities. Don't forget sunscreen.";
                } else if (temp < 10) {
                    return "☀️ Sunny but chilly! Wear layers and enjoy the beautiful clear sky.";
                } else {
                    return "🌞 Beautiful clear weather! Perfect day to go outside and enjoy nature.";
                }
            }
            // Clouds (801-804)
            else if (weatherId > 800) {
                if (weatherId == 801) {
                    return "🌤️ Few clouds in the sky. Pleasant weather for any outdoor activities.";
                } else if (weatherId == 802) {
                    return "⛅ Partly cloudy day. Comfortable weather, perfect for a walk.";
                } else if (weatherId == 803 || weatherId == 804) {
                    return "☁️ Overcast sky. Cool and comfortable, great weather for outdoor activities.";
                } else {
                    return "☁️ Cloudy day ahead. Comfortable temperature, no need for sunscreen.";
                }
            }
            // Temperature-based suggestions for edge cases
            else if (temp > 35) {
                return "🔥 Extremely hot weather! Stay indoors during peak hours, drink lots of water.";
            } else if (temp < -10) {
                return "🥶 Extremely cold! Dress in layers, cover exposed skin, and limit outdoor time.";
            } else if (temp < 0) {
                return "🧊 Freezing temperature! Watch out for ice, dress warmly, and be extra careful.";
            } else {
                return "🌤️ Have a wonderful day! Check the weather before planning outdoor activities.";
            }
        } catch (Exception e) {
            return "🌤️ Have a great day! Stay weather aware and dress appropriately.";
        }
    }
    
    public static String getWeatherEmoji(String condition, int weatherId) {
        try {
            // Use weather ID for more accurate emoji selection
            if (weatherId >= 200 && weatherId < 300) {
                return "⛈️"; // Thunderstorm
            } else if (weatherId >= 300 && weatherId < 400) {
                return "🌦️"; // Drizzle
            } else if (weatherId >= 500 && weatherId < 600) {
                return "🌧️"; // Rain
            } else if (weatherId >= 600 && weatherId < 700) {
                return "❄️"; // Snow
            } else if (weatherId >= 700 && weatherId < 800) {
                return "🌫️"; // Fog/Mist
            } else if (weatherId == 800) {
                return "☀️"; // Clear
            } else if (weatherId > 800) {
                return "☁️"; // Clouds
            } else {
                return "🌤️"; // Default
            }
        } catch (Exception e) {
            return "🌤️";
        }
    }
    
    public static String getWeatherBackground(int weatherId) {
        try {
            if (weatherId >= 200 && weatherId < 300) {
                return "gradient_storm"; // Thunderstorm
            } else if (weatherId >= 300 && weatherId < 600) {
                return "gradient_rain"; // Rain/Drizzle
            } else if (weatherId >= 600 && weatherId < 700) {
                return "gradient_snow"; // Snow
            } else if (weatherId >= 700 && weatherId < 800) {
                return "gradient_fog"; // Fog
            } else if (weatherId == 800) {
                return "gradient_sunny"; // Clear
            } else if (weatherId > 800) {
                return "gradient_cloudy"; // Clouds
            } else {
                return "gradient_main"; // Default
            }
        } catch (Exception e) {
            return "gradient_main";
        }
    }
}
