package com.example.bustickets.network;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKeys;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.security.GeneralSecurityException;

import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class SupabaseClient {
    private static final String BASE_URL = "https://xwqrqxidbczvgcquycxl.supabase.co/rest/v1/";
    private static final String API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Inh3cXJxeGlkYmN6dmdjcXV5Y3hsIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzQ3MDQwMDIsImV4cCI6MjA5MDI4MDAwMn0.hc2dhqbzMnX7OTs4XQQWkEktAHCI6LTApasZTZd0_t0";

    private static SupabaseClient instance;
    private Retrofit retrofit;
    private SharedPreferences prefs;

    private SupabaseClient(Context context) {
        initPrefs(context);
        initRetrofit();
    }

    public static synchronized SupabaseClient getInstance(Context context) {
        if (instance == null) {
            instance = new SupabaseClient(context);
        }
        return instance;
    }

    private void initPrefs(Context context) {
        try {
            String masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC);
            prefs = EncryptedSharedPreferences.create(
                    "secure_prefs",
                    masterKeyAlias,
                    context,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException e) {
            prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        }
    }

    private void initRetrofit() {
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(new Interceptor() {
                    @Override
                    public Response intercept(Chain chain) throws IOException {
                        Request original = chain.request();
                        HttpUrl url = original.url().newBuilder()
                                .addQueryParameter("apikey", API_KEY)
                                .build();

                        Request.Builder requestBuilder = original.newBuilder()
                                .url(url)
                                .header("Content-Type", "application/json")
                                .header("Prefer", "return=representation");

                        String accessToken = getAccessToken();
                        if (accessToken != null && !accessToken.isEmpty()) {
                            requestBuilder.header("Authorization", "Bearer " + accessToken);
                        }

                        Request request = requestBuilder.build();
                        Log.d("SupabaseClient", "Request URL: " + request.url());
                        Log.d("SupabaseClient", "Headers: auth=" + accessToken);
                        return chain.proceed(request);
                    }
                })
                .build();

        retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())   // Стандартный Gson
                .client(client)
                .build();
    }

    public SupabaseApi getApi() {
        return retrofit.create(SupabaseApi.class);
    }

    public void saveSession(String accessToken, String refreshToken, String userId) {
        prefs.edit()
                .putString("access_token", accessToken)
                .putString("refresh_token", refreshToken)
                .putString("user_id", userId)
                .apply();
        Log.d("SupabaseClient", "Session saved: " + userId);
    }

    public static String getApiKey() {
        return API_KEY;
    }

    public String getAccessToken() {
        return prefs.getString("access_token", "");
    }

    public String getUserId() {
        return prefs.getString("user_id", "");
    }

    public void clearSession() {
        prefs.edit().clear().apply();
    }

    public boolean isLoggedIn() {
        return !getAccessToken().isEmpty();
    }
}