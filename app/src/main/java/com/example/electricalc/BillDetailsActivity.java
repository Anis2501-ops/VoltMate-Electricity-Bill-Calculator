package com.example.electricalc;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class BillDetailsActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private int billId;

    private TextView tvDetailMonth;
    private TextView tvDetailUnits;
    private TextView tvDetailTotal;
    private TextView tvDetailRebate;
    private TextView tvDetailFinalCost;

    private static final int EDIT_BILL_REQUEST = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_details);

        databaseHelper = new DatabaseHelper(this);

        billId = (int) getIntent().getLongExtra("bill_id", -1L);
        // Connect TextViews
        tvDetailMonth = findViewById(R.id.tvDetailMonth);
        tvDetailUnits = findViewById(R.id.tvDetailUnits);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailFinalCost = findViewById(R.id.tvDetailFinalCost);

        // Connect Buttons
        Button btnEdit = findViewById(R.id.btnEdit);
        Button btnDelete = findViewById(R.id.btnDelete);
        Button btnBack = findViewById(R.id.btnBack);

        // Back Button
        btnBack.setOnClickListener(v -> finish());

        // Delete Button
        btnDelete.setOnClickListener(v -> confirmDelete());

        // Edit Button
        btnEdit.setOnClickListener(v -> {

            Intent intent = new Intent(
                    BillDetailsActivity.this,
                    EditBillActivity.class
            );

            intent.putExtra("bill_id", billId);

            startActivityForResult(
                    intent,
                    EDIT_BILL_REQUEST
            );
        });

        // Load bill details
        loadBillDetails();
    }

    // Refresh details after returning from Edit Bill
    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == EDIT_BILL_REQUEST
                && resultCode == RESULT_OK) {

            loadBillDetails();

            Toast.makeText(
                    this,
                    "Bill details refreshed",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Retrieve selected bill from SQLite
    private void loadBillDetails() {

        if (billId == -1) {
            Toast.makeText(
                    this,
                    "Bill record not found",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        Cursor cursor = databaseHelper.getBillById(billId);

        try {

            if (cursor != null && cursor.moveToFirst()) {

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MONTH)
                );

                int units = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_UNITS)
                );

                double total = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TOTAL)
                );

                int rebate = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REBATE)
                );

                double finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FINAL)
                );

                tvDetailMonth.setText(month);
                tvDetailUnits.setText(units + " kWh");

                tvDetailTotal.setText(
                        String.format(Locale.US, "RM %.2f", total)
                );

                tvDetailRebate.setText(rebate + "%");

                tvDetailFinalCost.setText(
                        String.format(Locale.US, "RM %.2f", finalCost)
                );

            } else {

                Toast.makeText(
                        this,
                        "Bill record not found",
                        Toast.LENGTH_SHORT
                ).show();

                finish();
            }

        } finally {

            if (cursor != null) {
                cursor.close();
            }
        }
    }

    // Confirm before deleting a bill
    private void confirmDelete() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this bill record?")
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted = databaseHelper.deleteBill(billId);

                    if (deleted) {

                        Toast.makeText(
                                this,
                                "Bill deleted successfully",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();

                    } else {

                        Toast.makeText(
                                this,
                                "Unable to delete bill",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
