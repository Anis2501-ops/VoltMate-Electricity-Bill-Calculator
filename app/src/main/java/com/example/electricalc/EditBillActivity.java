package com.example.electricalc;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EditBillActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private int billId;

    private Spinner editSpinnerMonth;
    private EditText editEtUnits;
    private TextView editTvRebate;
    private SeekBar editSeekBarRebate;

    private final String[] months = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_bill);

        databaseHelper = new DatabaseHelper(this);

        billId = getIntent().getIntExtra("bill_id", -1);

        editSpinnerMonth = findViewById(R.id.editSpinnerMonth);
        editEtUnits = findViewById(R.id.editEtUnits);
        editTvRebate = findViewById(R.id.editTvRebate);
        editSeekBarRebate = findViewById(R.id.editSeekBarRebate);

        Button btnSaveChanges = findViewById(R.id.btnSaveChanges);
        Button btnCancel = findViewById(R.id.btnCancel);

        // Setup Month Spinner
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        monthAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        editSpinnerMonth.setAdapter(monthAdapter);

        // Update rebate percentage
        editSeekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {

                        editTvRebate.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        // Load existing bill
        loadExistingBill();

        // Save Changes
        btnSaveChanges.setOnClickListener(v -> saveChanges());

        // Cancel
        btnCancel.setOnClickListener(v -> finish());
    }

    // Load existing bill from SQLite
    private void loadExistingBill() {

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

                int rebate = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REBATE)
                );

                for (int i = 0; i < months.length; i++) {
                    if (months[i].equals(month)) {
                        editSpinnerMonth.setSelection(i);
                        break;
                    }
                }

                editEtUnits.setText(String.valueOf(units));
                editSeekBarRebate.setProgress(rebate);
                editTvRebate.setText(rebate + "%");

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

    // Calculate electricity charges using progressive tariff
    private double calculateTotalCharges(int units) {

        double total = 0;

        if (units > 0) {
            total += Math.min(units, 200) * 0.218;
        }

        if (units > 200) {
            total += Math.min(units - 200, 100) * 0.334;
        }

        if (units > 300) {
            total += Math.min(units - 300, 300) * 0.516;
        }

        if (units > 600) {
            total += (units - 600) * 0.546;
        }

        return total;
    }

    // Save updated bill
    private void saveChanges() {

        String unitsInput = editEtUnits.getText().toString().trim();

        if (unitsInput.isEmpty()) {
            editEtUnits.setError("Please enter electricity units");
            editEtUnits.requestFocus();
            return;
        }

        int units = Integer.parseInt(unitsInput);

        if (units < 1 || units > 1000) {
            editEtUnits.setError("Enter units between 1 and 1000");
            editEtUnits.requestFocus();
            return;
        }

        String month = editSpinnerMonth.getSelectedItem().toString();
        int rebate = editSeekBarRebate.getProgress();

        double totalCharges = calculateTotalCharges(units);

        double finalCost = totalCharges -
                (totalCharges * rebate / 100.0);

        boolean updated = databaseHelper.updateBill(
                billId,
                month,
                units,
                totalCharges,
                rebate,
                finalCost
        );

        if (updated) {

            Toast.makeText(
                    this,
                    "Bill updated successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            // Notify BillDetailsActivity that the bill was updated
            setResult(RESULT_OK);

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Unable to update bill",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
