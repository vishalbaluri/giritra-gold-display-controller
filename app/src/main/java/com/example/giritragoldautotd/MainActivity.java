
package com.example.giritragoldautotd;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;

import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.RouteInfo;

import android.os.Bundle;
import android.provider.Settings;

import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;

import android.util.Log;
import android.os.Handler;

import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;

import java.util.List;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;


import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private TextView textViewStatus;
    private List<EditText> editTexts;
    private final String esp32Ip = "192.168.4.1";
    private final String prefsKey = "ESP32_DATA";

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build();

    private final BroadcastReceiver wifiReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            updateWifiStatus();
        }
    };

    private void updateWifiStatus() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        if (cm == null) return;

        Network network = cm.getActiveNetwork();
        LinkProperties props = cm.getLinkProperties(network);
        boolean connected = false;

        if (props != null) {
            for (RouteInfo route : props.getRoutes()) {
                if ("192.168.4.1".equals(route.getGateway() != null ? route.getGateway().getHostAddress() : null)) {
                    connected = true;
                    break;
                }
            }
        }

        final boolean status = connected;
        runOnUiThread(() -> textViewStatus.setText(status ? "Status: Connected to Device" : "Status: Device not connected"));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> Log.e("CRASH", "Unhandled exception", e));
        setContentView(R.layout.activity_main);

        registerReceiver(wifiReceiver, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));

        Button buttonSend = findViewById(R.id.buttonSend);
        Button buttonClear = findViewById(R.id.buttonClear);
        Button buttonTest = findViewById(R.id.buttonTest);
        Button buttonWifi = findViewById(R.id.buttonWifi);
        Button buttonSettings = findViewById(R.id.buttonSettings);
        textViewStatus = findViewById(R.id.textViewStatus);

        editTexts = new ArrayList<>();
        for (int id : new int[]{
                R.id.editText1, R.id.editText2, R.id.editText3, R.id.editText4,
                R.id.editText5, R.id.editText6, R.id.editText7, R.id.editText8,
                R.id.editText9, R.id.editText10
        }) {
            editTexts.add(findViewById(id));
        }

        setupEditTexts();
        loadSavedData();
        setupSaveButtonWatcher();
        //autoFillDateTime();


        buttonWifi.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS)));
        buttonSettings.setOnClickListener(v -> showSettingsDialog());
        buttonTest.setOnClickListener(v -> sendTestPattern());
        buttonSend.setOnClickListener(v -> sendData());
        buttonClear.setOnClickListener(v -> clearData());
    }

    private void setupEditTexts() {
        EditText dateEdit = editTexts.get(0);
        EditText timeEdit = editTexts.get(1);

        // Make date and time fields read-only
        dateEdit.setInputType(InputType.TYPE_NULL);
        timeEdit.setInputType(InputType.TYPE_NULL);
        dateEdit.setFocusable(false);
        timeEdit.setFocusable(false);

        // Handler to update date and time every second
        Handler handler = new Handler();
        Runnable updateRunnable = new Runnable() {
            @Override
            public void run() {
                Calendar calendar = Calendar.getInstance();

                // Format Date as DD.MM.YY
                int day = calendar.get(Calendar.DAY_OF_MONTH);
                int month = calendar.get(Calendar.MONTH) + 1;
                int year = calendar.get(Calendar.YEAR) % 100;
                String dateStr = String.format(Locale.getDefault(), "%02d.%02d.%02d", day, month, year);
                dateEdit.setText(dateStr);

                // Format Time as HH:MM:SS
                int hour = calendar.get(Calendar.HOUR_OF_DAY);
                int minute = calendar.get(Calendar.MINUTE);
                int second = calendar.get(Calendar.SECOND);
                String timeStr = String.format(Locale.getDefault(), "%02d:%02d:%02d", hour, minute, second);
                timeEdit.setText(timeStr);

                handler.postDelayed(this, 1000); // Repeat every second
            }
        };
        handler.post(updateRunnable);

        // Set filters and format for numeric input EditTexts (index 2 to 9)
        for (int i = 2; i <= 9 && i < editTexts.size(); i++) {
            EditText e = editTexts.get(i);
            e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(7)});
            e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

            e.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

                @Override
                public void afterTextChanged(Editable s) {
                    String input = s.toString();
                    if (input.chars().filter(ch -> ch == '.').count() > 1) {
                        e.setText(input.substring(0, input.length() - 1));
                        e.setSelection(e.getText().length());
                        Toast.makeText(MainActivity.this, "Only 1 decimal allowed", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }


    private void showSettingsDialog() {
        EditText ssid = new EditText(this), pass = new EditText(this);
        ssid.setHint("Enter New SSID");
        pass.setHint("Enter New Password");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 30, 40, 10);
        layout.addView(ssid); layout.addView(pass);

        new AlertDialog.Builder(this)
                .setTitle("Wi-Fi Credentials")
                .setView(layout)
                .setMessage("Enter new SSID and Password")
                .setPositiveButton("OK", (d, w) -> {
                    String s = ssid.getText().toString().trim();
                    String p = pass.getText().toString().trim();
                    if (!s.isEmpty() && !p.isEmpty()) {
                        showConfirmPopup(s, p);
                    } else {
                        Toast.makeText(this, "Enter SSID & Password", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null).show();
    }

    private void showConfirmPopup(String s, String p) {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Wi-Fi")
                .setMessage("SSID: " + s + "\nPassword: " + p)
                .setPositiveButton("Confirm", (d, w) -> confirmWifiCredentials(s, p))
                .setNegativeButton("Cancel", null).show();
    }

    private void confirmWifiCredentials(String s, String p) {
        String url = "http://" + esp32Ip + "/setwifi?ssid=" + s + "&pass=" + p;
        client.newCall(new Request.Builder().url(url).build()).enqueue(new BaseCallback() {
            @Override public void onSuccess(Response r) {
                runOnUiThread(() -> new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Wi-Fi Updated").setMessage("SSID: " + s + "\nPassword: " + p)
                        .setPositiveButton("OK", null).show());
            }

            @Override public void onHttpError(Response r) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error: " + r.code(), Toast.LENGTH_SHORT).show());
            }

            @Override public void onFailureHandled(IOException e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void sendTestPattern() {
        client.newCall(new Request.Builder().url("http://" + esp32Ip + "/test").build())
                .enqueue(new BaseCallback() {
                    @Override public void onSuccess(Response r) {
                        runOnUiThread(() -> Toast.makeText(MainActivity.this, "Test pattern sent!", Toast.LENGTH_SHORT).show());
                    }

                    @Override public void onHttpError(Response r) {
                        runOnUiThread(() -> Toast.makeText(MainActivity.this, "HTTP Error: " + r.code(), Toast.LENGTH_SHORT).show());
                    }

                    @Override public void onFailureHandled(IOException e) {
                        runOnUiThread(() -> Toast.makeText(MainActivity.this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                    }
                });
    }

    private void sendData() {
        List<String> dataList = new ArrayList<>();
        if (!editTexts.get(0).getText().toString().trim().isEmpty())
            dataList.add("top=" + editTexts.get(0).getText().toString().trim());

        for (int i = 1; i < editTexts.size(); i++) {
            String v = editTexts.get(i).getText().toString().trim();
            if (!v.isEmpty()) dataList.add("v" + i + "=" + v);
        }

        if (dataList.isEmpty()) {
            Toast.makeText(this, "Enter at least one value", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = "http://" + esp32Ip + "/update?" + String.join("&", dataList);
        client.newCall(new Request.Builder().url(url).build()).enqueue(new BaseCallback() {
            @Override public void onSuccess(Response r) {
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, "Data sent!", Toast.LENGTH_SHORT).show();
                    saveData();
                });
            }

            @Override public void onHttpError(Response r) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "HTTP Error: " + r.code(), Toast.LENGTH_SHORT).show());
            }

            @Override public void onFailureHandled(IOException e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }


    private void clearData() {
        for (EditText e : editTexts) e.setText("");

        client.newCall(new Request.Builder().url("http://" + esp32Ip + "/clear").build()).enqueue(new BaseCallback() {
            @Override public void onSuccess(Response r) {
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, "Cleared!", Toast.LENGTH_SHORT).show();
                    loadSavedData();
                });
            }

            @Override public void onHttpError(Response r) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Clear Error: " + r.code(), Toast.LENGTH_SHORT).show());
            }

            @Override public void onFailureHandled(IOException e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void setupSaveButtonWatcher() {
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {}
        };
        for (EditText e : editTexts) e.addTextChangedListener(watcher);
    }

    private void saveData() {
        SharedPreferences prefs = getSharedPreferences(prefsKey, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        for (int i = 0; i < editTexts.size(); i++) {
            String value = editTexts.get(i).getText().toString().trim();
            if (!value.isEmpty()) editor.putString("v" + (i + 1), value);
        }
        editor.apply();
    }

    private void loadSavedData() {
        SharedPreferences prefs = getSharedPreferences(prefsKey, MODE_PRIVATE);
        for (int i = 0; i < editTexts.size(); i++) {
            editTexts.get(i).setText(prefs.getString("v" + (i + 1), ""));
        }
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(wifiReceiver);
    }

    public abstract static class BaseCallback implements Callback {
        @Override public void onFailure(@NonNull Call call, @NonNull IOException e) {
            Log.e("HTTP", "Failed: " + e.getMessage(), e);
            onFailureHandled(e);
        }

        @Override public void onResponse(@NonNull Call call, Response response) {
            if (!response.isSuccessful()) onHttpError(response);
            else onSuccess(response);
        }

        public abstract void onSuccess(Response response);
        public void onFailureHandled(IOException e) {}
        public void onHttpError(Response response) {}
    }
}
