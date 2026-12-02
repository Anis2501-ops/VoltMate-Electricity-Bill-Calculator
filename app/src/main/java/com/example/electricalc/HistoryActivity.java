
package com.example.electricalc;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private ListView listViewBills;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> billList;
    private ArrayList<Long> billIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_history);

        // Initialize Database
        databaseHelper = new DatabaseHelper(this);

        // Connect UI components
        listViewBills = findViewById(R.id.listViewBills);
        Button btnBack = findViewById(R.id.btnBack);

        // Initialize Bill Lists
        billList = new ArrayList<>();
        billIds = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billList
        );

        listViewBills.setAdapter(adapter);

        // Back Button
        btnBack.setOnClickListener(v -> finish());

        // Click a bill record to open details
        listViewBills.setOnItemClickListener((parent, view, position, id) -> {

            long selectedBillId = billIds.get(position);

            Intent intent = new Intent(
                    HistoryActivity.this,
                    BillDetailsActivity.class
            );

            intent.putExtra("bill_id", selectedBillId);
            startActivity(intent);
        });

        // Load Bill History
        loadBillHistory();
    }

    // Retrieve saved bills from SQLite
    private void loadBillHistory() {

        billList.clear();
        billIds.clear();

        Cursor cursor = databaseHelper.getAllBills();

        try {

            if (cursor != null && cursor.moveToFirst()) {

                do {

                    // Get Bill ID
                    long billId = cursor.getLong(
                            cursor.getColumnIndexOrThrow("_id")
                    );

                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_MONTH
                            )
                    );

                    double finalCost = cursor.getDouble(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_FINAL
                            )
                    );

                    String billRecord = month + "     RM " +
                            String.format(
                                    Locale.US,
                                    "%.2f",
                                    finalCost
                            );

                    billIds.add(billId);
                    billList.add(billRecord);

                } while (cursor.moveToNext());

            }

        } finally {

            if (cursor != null) {
                cursor.close();
            }
        }

        adapter.notifyDataSetChanged();

        if (billList.isEmpty()) {
            Toast.makeText(
                    this,
                    "No bill records found",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Refresh history whenever page opens
    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && adapter != null) {
            loadBillHistory();
        }
    }
}
