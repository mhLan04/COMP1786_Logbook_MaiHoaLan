package com.example.temconverter_logbook_comp1786_maihoalan;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private TextInputLayout tilTemperature;
    private TextInputEditText etTemperature;
    private Spinner spinnerFrom, spinnerTo;
    private Button btnConvert;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        initViews();

        btnConvert.setOnClickListener(v -> performConversion());
    }

    private void initViews() {
        tilTemperature = findViewById(R.id.til_temperature);
        etTemperature = findViewById(R.id.et_temperature);
        spinnerFrom = findViewById(R.id.spinner_from);
        spinnerTo = findViewById(R.id.spinner_to);
        btnConvert = findViewById(R.id.btn_convert);
        tvResult = findViewById(R.id.tv_result);

        spinnerTo.setSelection(1);
    }

    private void performConversion() {
        tilTemperature.setError(null);

        String inputStr = etTemperature.getText().toString().trim();

        if (inputStr.isEmpty()) {
            tilTemperature.setError(getString(R.string.error_empty));
            return;
        }

        double inputTemp;
        try {
            inputTemp = Double.parseDouble(inputStr);
        } catch (NumberFormatException e) {
            tilTemperature.setError(getString(R.string.error_invalid_number));
            return;
        }

        String fromScale = spinnerFrom.getSelectedItem().toString();
        String toScale = spinnerTo.getSelectedItem().toString();

        if (!isValidTemperature(inputTemp, fromScale)) {
            tilTemperature.setError(getString(R.string.error_absolute_zero));
            return;
        }

        double resultTemp = calculateConversion(inputTemp, fromScale, toScale);

        String symbol = getScaleSymbol(toScale);
        tvResult.setText(String.format(Locale.getDefault(), "Result: %.2f %s", resultTemp, symbol));
    }

    private boolean isValidTemperature(double temp, String scale) {
        switch (scale) {
            case "Celsius": return temp >= -273.15;
            case "Fahrenheit": return temp >= -459.67;
            case "Kelvin": return temp >= 0.0;
            default: return true;
        }
    }

    private double calculateConversion(double temp, String from, String to) {
        if (from.equals(to)) {
            return temp;
        }

        double baseCelsius;
        switch (from) {
            case "Fahrenheit":
                baseCelsius = (temp - 32) * 5.0 / 9.0;
                break;
            case "Kelvin":
                baseCelsius = temp - 273.15;
                break;
            default:
                baseCelsius = temp;
                break;
        }

        switch (to) {
            case "Fahrenheit":
                return (baseCelsius * 9.0 / 5.0) + 32;
            case "Kelvin":
                return baseCelsius + 273.15;
            default:
                return baseCelsius;
        }
    }

    private String getScaleSymbol(String scale) {
        switch (scale) {
            case "Celsius": return "°C";
            case "Fahrenheit": return "°F";
            case "Kelvin": return "K";
            default: return "";
        }
    }
}
