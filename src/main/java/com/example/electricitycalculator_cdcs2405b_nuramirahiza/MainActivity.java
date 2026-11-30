package com.example.electricitycalculator_cdcs2405b_nuramirahiza;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText etUnits;
    SeekBar seekBarRebate;
    TextView tvRebate, tvTotalCharges, tvFinalCost;
    Button btnCalculate;
    DatabaseHelper databaseHelper;
    Button btnHistory;
    Button btnAbout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        databaseHelper = new DatabaseHelper(this);

        //Connect XML components to Java
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);

        //Rebate slider
        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRebate.setText(progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        //Calculate button
        btnCalculate.setOnClickListener(v -> calculateBill());

        //History button
        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        //About button
        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });
    }

    private void calculateBill(){
        String unitsInput = etUnits.getText().toString().trim();

        //Validate empty input
        if (unitsInput.isEmpty()){
            etUnits.setError("Please enter electricity usage");
            etUnits.requestFocus();
            return;
        }

        int units = Integer.parseInt(unitsInput);

        //Validate electricity usage
        if (units < 1 || units > 1000){
            etUnits.setError("Enter a value between 1 and 1000 kWh");
            etUnits.requestFocus();
            return;
        }

        //Get selected rebate
        int rebate = seekBarRebate.getProgress();

        //Calculate electricity charges
        double totalCharges = 0;
        int remainingUnits = units;

        //First block: 1 - 200 kWh
        int firstBlock = Math.min(remainingUnits, 200);
        totalCharges += firstBlock * 0.218;
        remainingUnits -= firstBlock;

        //Second block: 201 - 300 kWh
        if (remainingUnits > 0){
            int secondBlock = Math.min(remainingUnits, 100);
            totalCharges += secondBlock * 0.334;
            remainingUnits -= secondBlock;
        }

        //Third Block: 301 - 600 kWh
        if (remainingUnits > 0){
            int thirdBlock = Math.min(remainingUnits, 300);
            totalCharges += thirdBlock * 0.516;
            remainingUnits -= thirdBlock;
        }

        //Fourth block: 601 -1000 kWh
        if (remainingUnits > 0){
            totalCharges += remainingUnits * 0.546;
        }

        //Calculate final cost after rebate
        double rebateAmount = totalCharges * rebate / 100.0;
        double finalCost = totalCharges - rebateAmount;

        //Get selected month
        String month = spinnerMonth.getSelectedItem().toString();

        //Save bill into SQLite database
        boolean isInserted = databaseHelper.insertBill(month, units, totalCharges, rebate, finalCost);

        if (isInserted){
            Toast.makeText(this, "Bill saved successfully!", Toast.LENGTH_SHORT).show();
        }
        else {
            Toast.makeText(this, "Failed to save bill!", Toast.LENGTH_SHORT).show();
        }

        //Display results
        tvTotalCharges.setText(String.format(Locale.US, "RM %.2f", totalCharges));

        tvFinalCost.setText(String.format(Locale.US, "RM %.2f", finalCost));

        Toast.makeText(this, "Bill calculated successfully!", Toast.LENGTH_SHORT).show();
    }
}