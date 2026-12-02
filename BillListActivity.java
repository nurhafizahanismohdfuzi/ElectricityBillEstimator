package com.uitm.ict602.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class BillListActivity extends AppCompatActivity {

    private ListView listViewBills;
    private TextView tvEmptyNotice;
    private DatabaseHelper dbHelper;
    private List<BillRecord> billRecords;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_list);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Saved Monthly Bills");
        }

        dbHelper = new DatabaseHelper(this);
        listViewBills = findViewById(R.id.listViewBills);
        tvEmptyNotice = findViewById(R.id.tvEmptyNotice);

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            BillRecord selected = billRecords.get(position);
            Intent intent = new Intent(BillListActivity.this, BillDetailActivity.class);
            intent.putExtra("BILL_ID", selected.getId());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {
        billRecords = dbHelper.getAllBills();

        if (billRecords.isEmpty()) {
            tvEmptyNotice.setVisibility(View.VISIBLE);
            listViewBills.setVisibility(View.GONE);
        } else {
            tvEmptyNotice.setVisibility(View.GONE);
            listViewBills.setVisibility(View.VISIBLE);

            // Requirement: "Use list view to display Month and Final cost only."
            List<String> displayItems = new ArrayList<>();
            for (BillRecord record : billRecords) {
                displayItems.add(String.format("%s  —  Final Cost: RM %.2f", record.getMonth(), record.getFinalCost()));
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    R.layout.item_bill_row,
                    R.id.tvRowText,
                    displayItems
            );
            listViewBills.setAdapter(adapter);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
