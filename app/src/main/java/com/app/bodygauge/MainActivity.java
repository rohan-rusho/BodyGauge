package com.app.bodygauge;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText editTextHeight, editTextWeight;
    private AppCompatButton btnCheck, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textBodyGaugeResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextHeight = findViewById(R.id.editTextHeight);
        editTextWeight = findViewById(R.id.editTextWeight);
        btnCheck = findViewById(R.id.btnCheckBMI);
        btnCopy = findViewById(R.id.btnCopyBMI);
        btnShare = findViewById(R.id.btnShareBMI);
        btnReset = findViewById(R.id.btnResetBMI);
        resultCard = findViewById(R.id.resultCardBMI);
        textBodyGaugeResult = findViewById(R.id.textBodyGaugeResult);

        resultCard.setVisibility(View.VISIBLE);
        textBodyGaugeResult.setText("BMI category will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCheck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkBMI();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void checkBMI() {
        String heightStr = editTextHeight.getText().toString().trim();
        String weightStr = editTextWeight.getText().toString().trim();

        if (heightStr.isEmpty() || weightStr.isEmpty()) {
            Toast.makeText(this, "Enter height and weight.", Toast.LENGTH_SHORT).show();
            return;
        }

        double height, weight, bmi;
        try {
            height = Double.parseDouble(heightStr.replaceAll("[^0-9.]", ""));
            weight = Double.parseDouble(weightStr.replaceAll("[^0-9.]", ""));
            if (height == 0) throw new ArithmeticException();
        } catch (Exception e) {
            Toast.makeText(this, "Enter valid numbers (height can't be zero).", Toast.LENGTH_SHORT).show();
            return;
        }

        // Height is expected in centimeters; convert to meters
        height = height / 100.0;
        bmi = weight / (height * height);

        String category;
        if (bmi < 18.5) {
            category = "Underweight";
        } else if (bmi < 25) {
            category = "Normal weight";
        } else if (bmi < 30) {
            category = "Overweight";
        } else {
            category = "Obese";
        }

        resultText = String.format("BMI: %.1f (%s)", bmi, category);
        textBodyGaugeResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("BodyGauge Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextHeight.setText("");
        editTextWeight.setText("");
        resultText = "";
        textBodyGaugeResult.setText("BMI category will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}