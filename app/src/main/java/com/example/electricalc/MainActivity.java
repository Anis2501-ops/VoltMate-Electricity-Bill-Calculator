package com.example.electricalc;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.SeekBar;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // SQLite Database
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Initialize Database
        databaseHelper = new DatabaseHelper(this);

        // Month Dropdown
        Spinner spinnerMonth = findViewById(R.id.spinnerMonth);

        ArrayAdapter<CharSequence> adapter =
                ArrayAdapter.createFromResource(
                        this,
                        R.array.months_array,
                        android.R.layout.simple_spinner_item
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        // Connect UI components
        EditText etUnits = findViewById(R.id.etUnits);
        SeekBar seekBarRebate = findViewById(R.id.seekBarRebate);

        TextView tvRebate = findViewById(R.id.tvRebate);
        TextView tvTotalCharges = findViewById(R.id.tvTotalCharges);
        TextView tvFinalCost = findViewById(R.id.tvFinalCost);

        Button btnCalculate = findViewById(R.id.btnCalculate);
        Button btnHistory = findViewById(R.id.btnHistory);
        Button btnAbout = findViewById(R.id.btnAbout);

        // Rebate Slider
        seekBarRebate.setMax(5);

        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        tvRebate.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        // Calculate Button
        btnCalculate.setOnClickListener(v -> {

            String unitsInput = etUnits.getText().toString().trim();

            if (unitsInput.isEmpty()) {
                etUnits.setError("Please enter electricity usage");
                etUnits.requestFocus();
                return;
            }

            int units;

            try {
                units = Integer.parseInt(unitsInput);
            } catch (NumberFormatException e) {
                etUnits.setError("Please enter a valid number");
                etUnits.requestFocus();
                return;
            }

            // Validate electricity usage range
            if (units < 1 || units > 1000) {
                etUnits.setError("Usage must be between 1 and 1000 kWh");
                etUnits.requestFocus();
                return;
            }

            // Get selected rebate and month
            int rebatePercent = seekBarRebate.getProgress();

            String selectedMonth =
                    spinnerMonth.getSelectedItem().toString();

            // Calculate electricity charges
            double totalCharges = calculateCharges(units);

            // Calculate rebate and final cost
            double rebateAmount =
                    totalCharges * rebatePercent / 100.0;

            double finalCost = totalCharges - rebateAmount;

            // Display Total Charges
            tvTotalCharges.setText(
                    String.format(
                            Locale.US,
                            "Total Charges: RM %.2f",
                            totalCharges
                    )
            );

            // Display Final Cost
            tvFinalCost.setText(
                    String.format(
                            Locale.US,
                            "Final Cost: RM %.2f",
                            finalCost
                    )
            );

            // Save Bill into SQLite Database
            boolean isInserted = databaseHelper.insertBill(
                    selectedMonth,
                    units,
                    totalCharges,
                    rebatePercent,
                    finalCost
            );

            // Display Database Status
            if (isInserted) {
                Toast.makeText(
                        MainActivity.this,
                        "Bill calculated and saved successfully!",
                        Toast.LENGTH_SHORT
                ).show();

            } else {
                Toast.makeText(
                        MainActivity.this,
                        "Failed to save bill!",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        // View Bill History Button
        btnHistory.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );

            startActivity(intent);
        });

        // About Button
        btnAbout.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class
            );

            startActivity(intent);
        });

        // Edge-to-edge screen adjustment
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );
    }

    // Electricity Tariff Calculation
    private double calculateCharges(int units) {

        double total = 0;

        // First 200 kWh: RM 0.218 per kWh
        if (units > 0) {
            int block1 = Math.min(units, 200);
            total += block1 * 0.218;
        }

        // Next 100 kWh: RM 0.334 per kWh
        if (units > 200) {
            int block2 = Math.min(units - 200, 100);
            total += block2 * 0.334;
        }

        // Next 300 kWh: RM 0.516 per kWh
        if (units > 300) {
            int block3 = Math.min(units - 300, 300);
            total += block3 * 0.516;
        }

        // Remaining usage (601-1000): RM 0.546 per kWh
        if (units > 600) {
            int block4 = units - 600;
            total += block4 * 0.546;
        }

        return total;
    }
}
