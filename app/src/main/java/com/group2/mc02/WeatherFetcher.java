package com.group2.mc02;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Asks open-meteo (a free weather service) for the weather at Taft.
// The request runs on a background thread so the screen doesn't freeze.
public class WeatherFetcher {

    public interface Listener {
        void onResult(String icon, String temp, String description, String tip);
        void onFailure();
    }

    private static final String API_URL =
            "https://api.open-meteo.com/v1/forecast?latitude=14.5648&longitude=120.9932&current_weather=true";

    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static void fetch(final Listener listener) {
        executor.execute(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection conn = null;
                try {
                    conn = (HttpURLConnection) new URL(API_URL).openConnection();
                    conn.setRequestMethod("GET");
                    conn.setConnectTimeout(5000);
                    conn.setReadTimeout(5000);

                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                    reader.close();

                    JSONObject current = new JSONObject(sb.toString())
                            .getJSONObject("current_weather");
                    long temp = Math.round(current.getDouble("temperature"));
                    int code = current.getInt("weathercode");
                    // open-meteo also says if it's day (1) or night (0) at Taft
                    boolean isNight = current.optInt("is_day", 1) == 0;

                    final String icon = (isNight && code <= 3) ? "\uD83C\uDF19" : iconFor(code);
                    final String tempText = temp + "\u00B0C";
                    final String desc = "Taft, Manila \u2022 " + describe(code);
                    final String tip = isNight && code < 51
                            ? "Late night? Check which spots are still open \uD83C\uDF19"
                            : tipFor(code, temp);

                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            listener.onResult(icon, tempText, desc, tip);
                        }
                    });
                } catch (Exception e) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            listener.onFailure();
                        }
                    });
                } finally {
                    if (conn != null) {
                        conn.disconnect();
                    }
                }
            }
        });
    }

    // Turns open-meteo's weather number into words
    private static String describe(int code) {
        if (code == 0) return "clear sky";
        if (code <= 3) return "partly cloudy";
        if (code == 45 || code == 48) return "foggy";
        if (code >= 51 && code <= 57) return "drizzle";
        if (code >= 61 && code <= 67) return "rainy";
        if (code >= 71 && code <= 77) return "snowy";
        if (code >= 80 && code <= 82) return "rain showers";
        if (code >= 95) return "thunderstorm";
        return "cloudy";
    }

    // Picks the big weather icon
    private static String iconFor(int code) {
        if (code == 0) return "☀️";
        if (code <= 3) return "⛅";
        if (code == 45 || code == 48) return "🌫️";
        if (code >= 51 && code <= 57) return "🌦️";
        if ((code >= 61 && code <= 67) || (code >= 80 && code <= 82)) return "🌧️";
        if (code >= 95) return "⛈️";
        return "☁️";
    }

    // A food suggestion based on the weather
    private static String tipFor(int code, long temp) {
        boolean rainy = (code >= 51 && code <= 67) || (code >= 80 && code <= 82);
        if (code >= 95) return "Stormy out. Stay dry and pick a spot close by.";
        if (rainy) return "Rainy day? Perfect weather for hot ramen 🍜";
        if (temp >= 32) return "Hot one today. Cool down with some gelato 🍨";
        if (code <= 3) return "Nice day to explore Taft's food spots 🍽️";
        return "Great day for a good meal 🍽️";
    }
}