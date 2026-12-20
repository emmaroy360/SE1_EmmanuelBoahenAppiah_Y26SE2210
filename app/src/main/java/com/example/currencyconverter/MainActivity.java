package com.example.currencyconverter;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private EditText editAmount;
    private Spinner spinnerCurrency;
    private Button btnConvert;
    private Button btnClear;
    private TextView txtTargetCurrency;
    private TextView txtExchangeRate;
    private TextView txtConvertedAmount;
    private TextView txtStatus;
    private ProgressBar progressBar;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    // Free endpoint (no API key required): https://open.er-api.com/v6/latest/USD
    private static final String API_URL = "https://open.er-api.com/v6/latest/USD";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editAmount = findViewById(R.id.editAmount);
        spinnerCurrency = findViewById(R.id.spinnerCurrency);
        btnConvert = findViewById(R.id.btnConvert);
        btnClear = findViewById(R.id.btnClear);
        txtTargetCurrency = findViewById(R.id.txtTargetCurrency);
        txtExchangeRate = findViewById(R.id.txtExchangeRate);
        txtConvertedAmount = findViewById(R.id.txtConvertedAmount);
        txtStatus = findViewById(R.id.txtStatus);
        progressBar = findViewById(R.id.progressBar);

        String[] currencies = new String[]{"GHS", "EUR", "GBP"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, currencies);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCurrency.setAdapter(adapter);

        btnConvert.setOnClickListener(v -> startConversion());
        btnClear.setOnClickListener(v -> clearForm());
    }

    private void startConversion() {
        String amountStr = editAmount.getText().toString().trim();
        if (amountStr.isEmpty()) {
            showError("Please enter an amount in USD.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            showError("Please enter a valid numeric amount.");
            return;
        }

        if (amount <= 0) {
            showError("Amount must be greater than zero.");
            return;
        }

        String targetCurrency = spinnerCurrency.getSelectedItem().toString();
        fetchRateAndConvert(amount, targetCurrency);
    }

    private void fetchRateAndConvert(double amount, String targetCurrency) {
        setLoading(true);
        txtStatus.setText("Fetching live exchange rate...");

        executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(API_URL);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                int responseCode = connection.getResponseCode();
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    throw new Exception("Server returned HTTP " + responseCode);
                }

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                JSONObject json = new JSONObject(response.toString());
                String result = json.optString("result", "");
                if (!"success".equalsIgnoreCase(result)) {
                    throw new Exception("API error: unable to fetch rates.");
                }

                JSONObject rates = json.getJSONObject("rates");
                if (!rates.has(targetCurrency)) {
                    throw new Exception("Rate not found for " + targetCurrency);
                }

                double rate = rates.getDouble(targetCurrency);
                String date = json.optString("time_last_update_utc", "N/A");

                CurrencyConversion conversion = new CurrencyConversion(amount, targetCurrency, rate, date);

                mainHandler.post(() -> {
                    setLoading(false);
                    updateUI(conversion);
                    txtStatus.setText("Conversion completed successfully");
                    Toast.makeText(MainActivity.this, "Conversion completed successfully", Toast.LENGTH_SHORT).show();
                });

            } catch (Exception e) {
                String message = e.getMessage();
                if (message == null || message.trim().isEmpty()) {
                    message = "Failed to fetch exchange rate.";
                }
                final String errorMessage = message;
                mainHandler.post(() -> {
                    setLoading(false);
                    txtStatus.setText("Error: " + errorMessage);
                    Toast.makeText(MainActivity.this,
                            "Network/API error: " + errorMessage + ". Please check your internet connection.",
                            Toast.LENGTH_LONG).show();
                });
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    private void updateUI(CurrencyConversion conversion) {
        txtTargetCurrency.setText(String.format(Locale.US, "Target Currency: %s", conversion.getTargetCurrency()));
        txtExchangeRate.setText(String.format(Locale.US, "Exchange Rate: 1 USD = %.4f %s", conversion.getRate(), conversion.getTargetCurrency()));
        txtConvertedAmount.setText(String.format(Locale.US, "Converted Amount: %.2f %s", conversion.getConvertedAmount(), conversion.getTargetCurrency()));
    }

    private void clearForm() {
        editAmount.setText("");
        spinnerCurrency.setSelection(0);
        txtTargetCurrency.setText("Target Currency: -");
        txtExchangeRate.setText("Exchange Rate: -");
        txtConvertedAmount.setText("Converted Amount: -");
        txtStatus.setText("Ready");
        progressBar.setVisibility(View.GONE);
        btnConvert.setEnabled(true);
        editAmount.requestFocus();
        Toast.makeText(this, "Form cleared", Toast.LENGTH_SHORT).show();
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnConvert.setEnabled(!loading);
        btnClear.setEnabled(!loading);
        spinnerCurrency.setEnabled(!loading);
        editAmount.setEnabled(!loading);
    }

    private void showError(String message) {
        txtStatus.setText(message);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
