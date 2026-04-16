package com.example.bustickets;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.bustickets.network.SupabaseClient;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin, btnRegister, btnForgotPassword;

    private static final String SUPABASE_URL = "https://xwqrqxidbczvgcquycxl.supabase.co/auth/v1";
    private static final String API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Inh3cXJxeGlkYmN6dmdjcXV5Y3hsIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzQ3MDQwMDIsImV4cCI6MjA5MDI4MDAwMn0.hc2dhqbzMnX7OTs4XQQWkEktAHCI6LTApasZTZd0_t0";

    private final OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        btnForgotPassword = findViewById(R.id.btnForgotPassword);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
                return;
            }
            login(email, password);
        });

        btnRegister.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
                return;
            }
            register(email, password);
        });

        setupForgotPassword();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void register(String email, String password) {
        String url = SUPABASE_URL + "/signup";
        JSONObject json = new JSONObject();
        try {
            json.put("email", email);
            json.put("password", password);
        } catch (Exception e) {
            e.printStackTrace();
        }

        RequestBody body = RequestBody.create(MediaType.parse("application/json"), json.toString());
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .header("apikey", API_KEY)
                .header("Content-Type", "application/json")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(LoginActivity.this, "Ошибка сети: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body() != null ? response.body().string() : "";
                if (response.isSuccessful()) {
                    try {
                        JSONObject obj = new JSONObject(responseBody);
                        if (obj.has("access_token")) {
                            String accessToken = obj.getString("access_token");
                            String refreshToken = obj.getString("refresh_token");
                            String userId = obj.getJSONObject("user").getString("id");

                            SupabaseClient.getInstance(LoginActivity.this).saveSession(accessToken, refreshToken, userId);

                            runOnUiThread(() -> {
                                Toast.makeText(LoginActivity.this, "Регистрация и вход выполнены", Toast.LENGTH_SHORT).show();
                                setResult(RESULT_OK);
                                finish();
                            });
                        } else {
                            runOnUiThread(() -> {
                                Toast.makeText(LoginActivity.this, "Регистрация успешна. Подтвердите email.", Toast.LENGTH_LONG).show();
                            });
                        }
                    } catch (Exception e) {
                        runOnUiThread(() -> Toast.makeText(LoginActivity.this, "Ошибка обработки ответа", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    String errorMsg = "Ошибка регистрации";
                    try {
                        JSONObject errorObj = new JSONObject(responseBody);
                        if (errorObj.has("msg")) errorMsg = errorObj.getString("msg");
                        else if (errorObj.has("message")) errorMsg = errorObj.getString("message");
                    } catch (Exception ignored) {
                    }
                    final String finalErrorMsg = errorMsg;
                    runOnUiThread(() -> Toast.makeText(LoginActivity.this, finalErrorMsg, Toast.LENGTH_LONG).show());
                }
            }
        });
    }

    private void login(String email, String password) {
        String url = SUPABASE_URL + "/token?grant_type=password";
        JSONObject json = new JSONObject();
        try {
            json.put("email", email);
            json.put("password", password);
        } catch (Exception e) {
            e.printStackTrace();
        }

        RequestBody body = RequestBody.create(MediaType.parse("application/json"), json.toString());
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .header("apikey", API_KEY)
                .header("Content-Type", "application/json")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(LoginActivity.this, "Ошибка сети: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body() != null ? response.body().string() : "";
                if (response.isSuccessful()) {
                    try {
                        JSONObject obj = new JSONObject(responseBody);
                        String accessToken = obj.getString("access_token");
                        String refreshToken = obj.getString("refresh_token");
                        String userId = obj.getJSONObject("user").getString("id");

                        SupabaseClient.getInstance(LoginActivity.this).saveSession(accessToken, refreshToken, userId);

                        runOnUiThread(() -> {
                            Toast.makeText(LoginActivity.this, "Вход выполнен", Toast.LENGTH_SHORT).show();
                            setResult(RESULT_OK);
                            finish();
                        });
                    } catch (Exception e) {
                        runOnUiThread(() -> Toast.makeText(LoginActivity.this, "Ошибка обработки ответа", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    String errorMsg = "Неверный email или пароль";
                    try {
                        JSONObject errorObj = new JSONObject(responseBody);
                        if (errorObj.has("msg")) errorMsg = errorObj.getString("msg");
                        else if (errorObj.has("message")) errorMsg = errorObj.getString("message");
                    } catch (Exception ignored) {
                    }
                    final String finalErrorMsg = errorMsg;
                    runOnUiThread(() -> Toast.makeText(LoginActivity.this, finalErrorMsg, Toast.LENGTH_LONG).show());
                }
            }
        });
    }

    private void setupForgotPassword() {
        btnForgotPassword = findViewById(R.id.btnForgotPassword);
        btnForgotPassword.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            if (email.isEmpty()) {
                Toast.makeText(this, "Введите email", Toast.LENGTH_SHORT).show();
                return;
            }
            sendPasswordResetEmail(email);
        });
    }

    private void sendPasswordResetEmail(String email) {
        String url = SUPABASE_URL + "/recover";
        JSONObject json = new JSONObject();
        try {
            json.put("email", email);
            json.put("gotrue_meta_security", new JSONObject().put("captcha_token", null));
        } catch (JSONException e) {
            e.printStackTrace();
        }

        RequestBody body = RequestBody.create(
                MediaType.parse("application/json"),
                json.toString()
        );

        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .header("apikey", API_KEY)
                .header("Content-Type", "application/json")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                runOnUiThread(() -> Toast.makeText(LoginActivity.this,
                        "Ошибка сети: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                runOnUiThread(() -> {
                    if (response.isSuccessful()) {
                        Toast.makeText(LoginActivity.this,
                                "Инструкция по сбросу пароля отправлена на email",
                                Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(LoginActivity.this,
                                "Ошибка отправки: " + response.message(),
                                Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }
}