package com.example.electricitycalculator_cdcs2405b_nuramirahiza;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    TextView tvWebsite;

    // Replace this with your actual GitHub repository URL
    private final String appWebsiteUrl =
            "https://github.com/Amirahiza/ElectricityCalculator_IndividualAssgn";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        tvWebsite = findViewById(R.id.tvWebsite);

        tvWebsite.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(appWebsiteUrl)
                );
                startActivity(intent);

            } catch (Exception e) {
                Toast.makeText(this,
                        "Unable to open website",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
