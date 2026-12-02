package com.uitm.ict602.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar seekBarRebate;
    private TextView tvRebateValue, tvTotalCharges, tvFinalCost, tvBreakdown;
    private CardView cardResult;
    private Button btnCalculate, btnSave, btnClear, btnViewHistory;

    private DatabaseHelper dbHelper;
    private double lastTotalCharges = -1;
    private double lastFinalCost = -1;
    private double lastUnits = -1;
    private double lastRebate = 0;
    private String lastMonth = "";

    private final String[] months = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        // Bind views
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebateValue = findViewById(R.id.tvRebateValue);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        tvBreakdown = findViewById(R.id.tvBreakdown);
        cardResult = findViewById(R.id.cardResult);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnClear = findViewById(R.id.btnClear);
        btnViewHistory = findViewById(R.id.btnViewHistory);

        // Setup Month Spinner
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, months);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        // Setup Rebate Slider (0% to 5%, step 0.5% -> max = 10)
        seekBarRebate.setMax(10);
        seekBarRebate.setProgress(0);
        tvRebateValue.setText("0.0%");

        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                double rebate = progress * 0.5;
                tvRebateValue.setText(String.format("%.1f%%", rebate));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Calculate Button
        btnCalculate.setOnClickListener(v -> calculateBill());

        // Save to Database Button
        btnSave.setOnClickListener(v -> saveBillToDatabase());

        // Clear Button
        btnClear.setOnClickListener(v -> resetForm());

        // View Saved Bills List
        btnViewHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, BillListActivity.class);
            startActivity(intent);
        });
    }

    private void calculateBill() {
        String unitsStr = etUnits.getText().toString().trim();

        // Input validation & error messages
        if (TextUtils.isEmpty(unitsStr)) {
            etUnits.setError("Please enter electricity units used (1 - 1000 kWh).");
            etUnits.requestFocus();
            Toast.makeText(this, "Error: Electricity unit field cannot be empty!", Toast.LENGTH_SHORT).show();
            return;
        }

        double units;
        try {
            units = Double.parseDouble(unitsStr);
        } catch (NumberFormatException e) {
            etUnits.setError("Invalid number format. Enter a numeric value.");
            etUnits.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 kWh and 1000 kWh.");
            etUnits.requestFocus();
            Toast.makeText(this, "Error: Units must be within 1 to 1000 kWh!", Toast.LENGTH_LONG).show();
            return;
        }

        String selectedMonth = spinnerMonth.getSelectedItem().toString();
        double rebatePercent = seekBarRebate.getProgress() * 0.5;

        double totalCharges = BillCalculator.calculateTotalCharges(units);
        double finalCost = BillCalculator.calculateFinalCost(totalCharges, rebatePercent);

        // Save state for DB insertion
        lastMonth = selectedMonth;
        lastUnits = units;
        lastRebate = rebatePercent;
        lastTotalCharges = totalCharges;
        lastFinalCost = finalCost;

        // Display on the same page
        tvTotalCharges.setText(String.format("RM %.2f", totalCharges));
        tvFinalCost.setText(String.format("RM %.2f", finalCost));
        tvBreakdown.setText(BillCalculator.getBreakdownText(units));
        cardResult.setVisibility(View.VISIBLE);
        btnSave.setEnabled(true);

        Toast.makeText(this, "Calculation completed for " + selectedMonth, Toast.LENGTH_SHORT).show();
    }

    private void saveBillToDatabase() {
        if (lastTotalCharges < 0 || lastFinalCost < 0) {
            Toast.makeText(this, "Please calculate a bill first before saving!", Toast.LENGTH_SHORT).show();
            return;
        }

        long id = dbHelper.insertBill(lastMonth, lastUnits, lastRebate, lastTotalCharges, lastFinalCost);
        if (id > 0) {
            Toast.makeText(this, "Saved! " + lastMonth + " bill added to local database.", Toast.LENGTH_LONG).show();
            btnSave.setEnabled(false); // Prevent accidental duplicate double-tap
        } else {
            Toast.makeText(this, "Database Error: Failed to save record.", Toast.LENGTH_SHORT).show();
        }
    }

    private void resetForm() {
        spinnerMonth.setSelection(0);
        etUnits.setText("");
        etUnits.setError(null);
        seekBarRebate.setProgress(0);
        tvRebateValue.setText("0.0%");
        cardResult.setVisibility(View.GONE);
        lastTotalCharges = -1;
        lastFinalCost = -1;
        btnSave.setEnabled(false);
        Toast.makeText(this, "Form cleared.", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_history) {
            startActivity(new Intent(this, BillListActivity.class));
            return true;
        } else if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        } else if (id == R.id.action_help) {
            showQuickHelpDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showQuickHelpDialog() {
        new AlertDialog.Builder(this)
                .setTitle("How to Use This App")
                .setMessage("1. Select the billing Month (January - December).\n" +
                        "2. Enter electricity units used (1 to 1000 kWh).\n" +
                        "3. Slide the Rebate bar to select rebate (0% - 5%).\n" +
                        "4. Tap 'Calculate Bill' to view Total Charges & Final Cost.\n" +
                        "5. Tap 'Save to Database' to store the record.\n" +
                        "6. Tap 'View Saved Bills' to see all records, inspect details, edit, or delete.")
                .setPositiveButton("Got It", null)
                .show();
    }
}
