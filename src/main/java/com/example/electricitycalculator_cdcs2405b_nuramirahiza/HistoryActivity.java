package com.example.electricitycalculator_cdcs2405b_nuramirahiza;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewHistory;
    DatabaseHelper databaseHelper;
    ArrayList<String> billList;
    ArrayList<Integer> billIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);

        listViewHistory = findViewById(R.id.listViewHistory);

        databaseHelper = new DatabaseHelper(this);

        billList = new ArrayList<>();
        billIds = new ArrayList<>();

        loadBillHistory();
    }

    private void loadBillHistory() {
        billList.clear();
        billIds.clear();

        Cursor cursor = databaseHelper.getAllBills();

        while (cursor.moveToNext()) {
            int id = cursor.getInt(0);
            String month = cursor.getString(1);
            double finalCost = cursor.getDouble(2);

            String cost = String.format(Locale.US, "RM %.2f", finalCost);

            billList.add(month + "|" + cost);
            billIds.add(id);
        }

        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, 0, billList) {

            @Override
            public View getView(int position, View convertView,
                                android.view.ViewGroup parent) {

                View view = convertView;

                if (view == null) {
                    view = getLayoutInflater().inflate(
                            R.layout.item_bill, parent, false);
                }

                TextView tvMonth = view.findViewById(R.id.tvHistoryMonth);
                TextView tvCost = view.findViewById(R.id.tvHistoryCost);

                String[] billDetails = getItem(position).split("\\|");

                tvMonth.setText(billDetails[0]);
                tvCost.setText(billDetails[1]);

                return view;
            }
        };

        listViewHistory.setAdapter(adapter);

        // Handle clicking a bill
        listViewHistory.setOnItemClickListener((parent, view, position, id) -> {
            int selectedBillId = billIds.get(position);

            Intent intent = new Intent(
                    HistoryActivity.this, DetailActivity.class);

            intent.putExtra("BILL_ID", selectedBillId);
            startActivity(intent);
        });
    }


    @Override
    protected void onResume(){
        super.onResume();
        loadBillHistory();
    }
}