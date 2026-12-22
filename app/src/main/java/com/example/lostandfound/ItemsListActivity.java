package com.example.lostandfound;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ItemsListActivity extends AppCompatActivity {
    EditText etSearch;
    RadioGroup rgFilter;
    RadioButton rbLost, rbFound;
    ListView listView;
    TextView tvEmpty, tvTitle;
    ItemAdapter adapter;
    DBHelper db;
    boolean isAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_items_list);

        db = new DBHelper(this);
        isAdmin = getIntent().getBooleanExtra("admin", false);

        tvTitle = findViewById(R.id.tvListTitle);
        etSearch = findViewById(R.id.etSearch);
        rgFilter = findViewById(R.id.rgFilter);
        rbLost = findViewById(R.id.rbFilterLost);
        rbFound = findViewById(R.id.rbFilterFound);
        listView = findViewById(R.id.listItems);
        tvEmpty = findViewById(R.id.tvEmpty);

        tvTitle.setText(isAdmin ? "Manage Items (Admin)" : "Lost & Found Items");

        adapter = new ItemAdapter(this);
        listView.setAdapter(adapter);
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent i = new Intent(this, ItemDetailActivity.class);
            i.putExtra("id", (int) id);
            i.putExtra("admin", isAdmin);
            startActivity(i);
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { refresh(); }
            @Override public void afterTextChanged(Editable s) { }
        });
        rgFilter.setOnCheckedChangeListener((group, checkedId) -> refresh());
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        String type = rbLost.isChecked() ? "Lost" : rbFound.isChecked() ? "Found" : "All";
        adapter.setItems(db.getItems(etSearch.getText().toString().trim(), type));
        tvEmpty.setVisibility(adapter.getCount() == 0 ? TextView.VISIBLE : TextView.GONE);
    }
}
