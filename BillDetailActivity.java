package com.uitm.ict602.electricitybill;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class BillDetailActivity extends AppCompatActivity {

    private Spinner spinnerDetailMonth;
    private EditText etDetailUnits;
    private SeekBar seekBarDetailRebate;
    private TextView tvDetailRebateValue, tvDetailTotalCharges, tvDetailFinalCost;
    private Button btnUpdateBill, btnDeleteBill;

    private DatabaseHelper dbHelper;
    private int billId = -1;
    private BillRecord currentRecord;

    private final String[] months = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Bill Details");
        }

        dbHelper = new DatabaseHelper(this);

        spinnerDetailMonth = findViewById(R.id.spinnerDetailMonth);
        etDetailUnits = findViewById(R.id.etDetailUnits);
        seekBarDetailRebate = findViewById(R.id.seekBarDetailRebate);
        tvDetailRebateValue = findViewById(R.id.tvDetailRebateValue);
        tvDetailTotalCharges = findViewById(R.id.tvDetailTotalCharges);
        tvDetailFinalCost = findViewById(R.id.tvDetailFinalCost);
        btnUpdateBill = findViewById(R.id.btnUpdateBill);
        btnDeleteBill = findViewById(R.id.btnDeleteBill);

        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, months);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDetailMonth.setAdapter(monthAdapter);

        seekBarDetailRebate.setMax(10);
        seekBarDetailRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                double rebate = progress * 0.5;
                tvDetailRebateValue.setText(String.format("%.1f%%", rebate));
                recalculatePreview();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        billId = getIntent().getIntExtra("BILL_ID", -1);
        if (billId == -1) {
            Toast.makeText(this, "Error: Bill record not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadBillDetails();

        btnUpdateBill.setOnClickListener(v -> updateBill());
        btnDeleteBill.setOnClickListener(v -> confirmDelete());
    }

    private void loadBillDetails() {
        currentRecord = dbHelper.getBillById(billId);
        if (currentRecord == null) {
            Toast.makeText(this, "Record no longer exists.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Set month spinner
        for (int i = 0; i < months.length; i++) {
            if (months[i].equalsIgnoreCase(currentRecord.getMonth())) {
                spinnerDetailMonth.setSelection(i);
                break;
            }
        }

        etDetailUnits.setText(String.valueOf(currentRecord.getUnits()));
        int progress = (int) Math.round(currentRecord.getRebate() / 0.5);
        seekBarDetailRebate.setProgress(progress);
        tvDetailRebateValue.setText(String.format("%.1f%%", currentRecord.getRebate()));
        tvDetailTotalCharges.setText(String.format("RM %.2f", currentRecord.getTotalCharges()));
        tvDetailFinalCost.setText(String.format("RM %.2f", currentRecord.getFinalCost()));
    }

    private void recalculatePreview() {
        String unitsStr = etDetailUnits.getText().toString().trim();
        if (!TextUtils.isEmpty(unitsStr)) {
            try {
                double units = Double.parseDouble(unitsStr);
                if (units >= 1 && units <= 1000) {
                    double rebate = seekBarDetailRebate.getProgress() * 0.5;
                    double total = BillCalculator.calculateTotalCharges(units);
                    double finalCost = BillCalculator.calculateFinalCost(total, rebate);
                    tvDetailTotalCharges.setText(String.format("RM %.2f", total));
                    tvDetailFinalCost.setText(String.format("RM %.2f", finalCost));
                }
            } catch (NumberFormatException ignored) {}
        }
    }

    private void updateBill() {
        String unitsStr = etDetailUnits.getText().toString().trim();
        if (TextUtils.isEmpty(unitsStr)) {
            etDetailUnits.setError("Please enter electricity units (1 - 1000 kWh).");
            etDetailUnits.requestFocus();
            return;
        }

        double units;
        try {
            units = Double.parseDouble(unitsStr);
        } catch (NumberFormatException e) {
            etDetailUnits.setError("Invalid number format.");
            etDetailUnits.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {
            etDetailUnits.setError("Units must be between 1 kWh and 1000 kWh.");
            etDetailUnits.requestFocus();
            return;
        }

        String updatedMonth = spinnerDetailMonth.getSelectedItem().toString();
        double updatedRebate = seekBarDetailRebate.getProgress() * 0.5;
        double updatedTotalCharges = BillCalculator.calculateTotalCharges(units);
        double updatedFinalCost = BillCalculator.calculateFinalCost(updatedTotalCharges, updatedRebate);

        int rows = dbHelper.updateBill(billId, updatedMonth, units, updatedRebate, updatedTotalCharges, updatedFinalCost);
        if (rows > 0) {
            tvDetailTotalCharges.setText(String.format("RM %.2f", updatedTotalCharges));
            tvDetailFinalCost.setText(String.format("RM %.2f", updatedFinalCost));
            Toast.makeText(this, "Bill record updated successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to update record.", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Bill Record")
                .setMessage("Are you sure you want to delete this " + currentRecord.getMonth() + " bill record?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    int rows = dbHelper.deleteBill(billId);
                    if (rows > 0) {
                        Toast.makeText(this, "Bill record deleted.", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Failed to delete record.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
