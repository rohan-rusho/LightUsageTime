package com.ludo.sweet;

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

    private EditText editTextPaidHours, editTextUsedHours;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textParkingTimeLeftResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextPaidHours = findViewById(R.id.editTextPaidHours);
        editTextUsedHours = findViewById(R.id.editTextUsedHours);
        btnCalculate = findViewById(R.id.btnCalculateParkingTimeLeft);
        btnCopy = findViewById(R.id.btnCopyParkingTimeLeft);
        btnShare = findViewById(R.id.btnShareParkingTimeLeft);
        btnReset = findViewById(R.id.btnResetParkingTimeLeft);
        resultCard = findViewById(R.id.resultCardParkingTimeLeft);
        textParkingTimeLeftResult = findViewById(R.id.textParkingTimeLeftResult);

        resultCard.setVisibility(View.VISIBLE);
        textParkingTimeLeftResult.setText("Remaining parking time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateParkingTimeLeft();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateParkingTimeLeft() {
        String paidStr = editTextPaidHours.getText().toString().trim();
        String usedStr = editTextUsedHours.getText().toString().trim();

        if (paidStr.isEmpty() || usedStr.isEmpty()) {
            Toast.makeText(this, "Enter paid hours and used hours.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double paid = Double.parseDouble(paidStr);
            double used = Double.parseDouble(usedStr);

            if (paid < 0 || used < 0) {
                resultText = "Paid and used hours must be ≥ 0.";
                btnCopy.setVisibility(View.GONE);
                btnShare.setVisibility(View.GONE);
            } else {
                double remaining = paid - used;
                if (remaining < 0) remaining = 0;
                resultText = "Remaining Parking Time: " + String.format("%.2f", remaining) + " hours";
                btnCopy.setVisibility(View.VISIBLE);
                btnShare.setVisibility(View.VISIBLE);
            }

            textParkingTimeLeftResult.setText(resultText);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input! Use numbers only.", Toast.LENGTH_SHORT).show();
            textParkingTimeLeftResult.setText("Remaining parking time will appear here.");
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("ParkingTimeLeft Result", resultText);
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
        editTextPaidHours.setText("");
        editTextUsedHours.setText("");
        resultText = "";
        textParkingTimeLeftResult.setText("Remaining parking time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}