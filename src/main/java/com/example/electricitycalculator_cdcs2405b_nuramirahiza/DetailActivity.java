package com.example.electricitycalculator_cdcs2405b_nuramirahiza;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    DatabaseHelper databaseHelper;

    TextView tvDetailMonth, tvDetailUnits, tvDetailTotal;
    TextView tvDetailRebate, tvDetailFinal, tvEditRebate;

    Spinner spinnerEditMonth;
    EditText etEditUnits;
    SeekBar seekBarEditRebate;

    Button btnEdit, btnDelete, btnSaveChanges, btnCancel;
    LinearLayout editButtonLayout;

    int billId;
    int currentUnits, currentRebate;
    String currentMonth;

    String[] months = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // Connect XML components
        tvDetailMonth = findViewById(R.id.tvDetailMonth);
        tvDetailUnits = findViewById(R.id.tvDetailUnits);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailFinal = findViewById(R.id.tvDetailFinal);

        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        etEditUnits = findViewById(R.id.etEditUnits);
        seekBarEditRebate = findViewById(R.id.seekBarEditRebate);
        tvEditRebate = findViewById(R.id.tvEditRebate);

        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnSaveChanges = findViewById(R.id.btnSaveChanges);
        btnCancel = findViewById(R.id.btnCancel);
        editButtonLayout = findViewById(R.id.editButtonLayout);

        databaseHelper = new DatabaseHelper(this);

        billId = getIntent().getIntExtra("BILL_ID", -1);

        // Set up month spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        spinnerEditMonth.setAdapter(adapter);

        loadBillDetails();

        // Edit button
        btnEdit.setOnClickListener(v -> enterEditMode());
        btnDelete.setOnClickListener(v -> confirmDelete());

        // Update rebate percentage display
        seekBarEditRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {
                        tvEditRebate.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {}
                }
        );

        // Save changes button
        btnSaveChanges.setOnClickListener(v -> saveChanges());

        // Cancel button
        btnCancel.setOnClickListener(v -> {
            loadBillDetails();
            exitEditMode();
        });
    }

    private void loadBillDetails() {

        Cursor cursor = databaseHelper.getBillById(billId);

        if (cursor.moveToFirst()) {

            currentMonth = cursor.getString(
                    cursor.getColumnIndexOrThrow("month"));

            currentUnits = cursor.getInt(
                    cursor.getColumnIndexOrThrow("units"));

            double totalCharges = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("total_charges"));

            currentRebate = cursor.getInt(
                    cursor.getColumnIndexOrThrow("rebate"));

            double finalCost = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("final_cost"));

            tvDetailMonth.setText(currentMonth);
            tvDetailUnits.setText(currentUnits + " kWh");

            tvDetailTotal.setText(String.format(
                    Locale.US, "RM %.2f", totalCharges));

            tvDetailRebate.setText(currentRebate + "%");

            tvDetailFinal.setText(String.format(
                    Locale.US, "RM %.2f", finalCost));

        } else {
            Toast.makeText(this,
                    "Bill record not found",
                    Toast.LENGTH_SHORT).show();
            finish();
        }

        cursor.close();
    }

    private void enterEditMode() {

        // Hide original display fields
        tvDetailMonth.setVisibility(View.GONE);
        tvDetailUnits.setVisibility(View.GONE);
        tvDetailRebate.setVisibility(View.GONE);

        // Show editable fields
        spinnerEditMonth.setVisibility(View.VISIBLE);
        etEditUnits.setVisibility(View.VISIBLE);
        seekBarEditRebate.setVisibility(View.VISIBLE);
        tvEditRebate.setVisibility(View.VISIBLE);

        // Fill inputs with existing values
        spinnerEditMonth.setSelection(
                java.util.Arrays.asList(months).indexOf(currentMonth));

        etEditUnits.setText(String.valueOf(currentUnits));

        seekBarEditRebate.setProgress(currentRebate);
        tvEditRebate.setText(currentRebate + "%");

        btnEdit.setVisibility(View.GONE);
        btnDelete.setVisibility(View.GONE);
        editButtonLayout.setVisibility(View.VISIBLE);
    }

    private void exitEditMode() {

        tvDetailMonth.setVisibility(View.VISIBLE);
        tvDetailUnits.setVisibility(View.VISIBLE);
        tvDetailRebate.setVisibility(View.VISIBLE);

        spinnerEditMonth.setVisibility(View.GONE);
        etEditUnits.setVisibility(View.GONE);
        seekBarEditRebate.setVisibility(View.GONE);
        tvEditRebate.setVisibility(View.GONE);

        btnEdit.setVisibility(View.VISIBLE);
        btnDelete.setVisibility(View.VISIBLE);
        editButtonLayout.setVisibility(View.GONE);
    }

    private void saveChanges() {

        String unitsInput = etEditUnits.getText().toString().trim();

        if (unitsInput.isEmpty()) {
            etEditUnits.setError("Please enter electricity usage");
            etEditUnits.requestFocus();
            return;
        }

        int units = Integer.parseInt(unitsInput);

        if (units < 1 || units > 1000) {
            etEditUnits.setError("Enter a value between 1 and 1000 kWh");
            etEditUnits.requestFocus();
            return;
        }

        String month = spinnerEditMonth.getSelectedItem().toString();
        int rebate = seekBarEditRebate.getProgress();

        double totalCharges = calculateCharges(units);
        double finalCost = totalCharges -
                (totalCharges * rebate / 100.0);

        boolean updated = databaseHelper.updateBill(
                billId, month, units,
                totalCharges, rebate, finalCost
        );

        if (updated) {
            Toast.makeText(this,
                    "Bill updated successfully!",
                    Toast.LENGTH_SHORT).show();

            loadBillDetails();
            exitEditMode();

        } else {
            Toast.makeText(this,
                    "Failed to update bill!",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete(){
        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this bill records?")
                .setPositiveButton("Delete", ((dialog, which) -> {

                    boolean deleted = databaseHelper.deleteBill(billId);

                    if (deleted){
                        Toast.makeText(this, "Bill deleted successfully!", Toast.LENGTH_SHORT).show();

                        finish();
                    } else {
                        Toast.makeText(this, "Failed to delete bill!", Toast.LENGTH_SHORT).show();
                    }
                }))
                .setNegativeButton("Cancel", ((dialog, which) -> {
                    dialog.dismiss();
                }))
                .show();
    }

    private double calculateCharges(int units) {

        double total = 0;
        int remaining = units;

        int firstBlock = Math.min(remaining, 200);
        total += firstBlock * 0.218;
        remaining -= firstBlock;

        if (remaining > 0) {
            int secondBlock = Math.min(remaining, 100);
            total += secondBlock * 0.334;
            remaining -= secondBlock;
        }

        if (remaining > 0) {
            int thirdBlock = Math.min(remaining, 300);
            total += thirdBlock * 0.516;
            remaining -= thirdBlock;
        }

        if (remaining > 0) {
            total += remaining * 0.546;
        }

        return total;
    }
}
