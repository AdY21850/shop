package com.example.sweet.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sweet.R;
import com.example.sweet.network.ApiClient;
import com.example.sweet.network.SweetApi;

public class dialog_add_edit_sweet extends AppCompatActivity {

    private EditText nameInput, categoryInput, priceInput, imageInput, descriptionInput;
    private TextView dialogTitle, subtitleText;

    private String mode;
    private long sweetId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dialog_add_edit_sweet);

        bindViews();
        setupMode();
        setupClicks();
    }

    private void bindViews() {
        nameInput = findViewById(R.id.nameInput);
        categoryInput = findViewById(R.id.categoryInput);
        priceInput = findViewById(R.id.priceInput);
        imageInput = findViewById(R.id.imageInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        dialogTitle = findViewById(R.id.dialogTitle);
        subtitleText = findViewById(R.id.subtitleText);
    }

    private void setupMode() {

        mode = getIntent().getStringExtra("MODE");

        if ("EDIT".equals(mode)) {

            dialogTitle.setText("Edit Sweet");
            subtitleText.setText("Update only required fields");

            sweetId = getIntent().getLongExtra("SWEET_ID", -1);

            nameInput.setText(getIntent().getStringExtra("NAME"));
            categoryInput.setText(getIntent().getStringExtra("CATEGORY"));
            priceInput.setText(String.valueOf(getIntent().getDoubleExtra("PRICE", 0)));
            imageInput.setText(getIntent().getStringExtra("IMAGE"));

        } else {
            dialogTitle.setText("Add New Sweet");
            subtitleText.setText("All fields are mandatory");
        }
    }

    private void setupClicks() {

        findViewById(R.id.cancelBtn).setOnClickListener(v -> finish());

        findViewById(R.id.saveBtn).setOnClickListener(v -> {

            if ("ADD".equals(mode)) {
                handleAdd();
            } else {
                handleEdit();
            }
        });
    }

    private void handleAdd() {

        if (isAnyEmpty()) {
            Toast.makeText(this, "All fields are mandatory", Toast.LENGTH_SHORT).show();
            return;
        }

        // 🔥 Call backend ADD API here
        Toast.makeText(this, "Sweet added (API call here)", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void handleEdit() {

        if (areAllEmpty()) {
            Toast.makeText(this, "Nothing to update", Toast.LENGTH_SHORT).show();
            return;
        }

        // 🔥 Call backend UPDATE API here
        Toast.makeText(this, "Sweet updated (API call here)", Toast.LENGTH_SHORT).show();
        finish();
    }

    private boolean isAnyEmpty() {
        return TextUtils.isEmpty(nameInput.getText())
                || TextUtils.isEmpty(categoryInput.getText())
                || TextUtils.isEmpty(priceInput.getText())
                || TextUtils.isEmpty(imageInput.getText())
                || TextUtils.isEmpty(descriptionInput.getText());
    }

    private boolean areAllEmpty() {
        return TextUtils.isEmpty(nameInput.getText())
                && TextUtils.isEmpty(categoryInput.getText())
                && TextUtils.isEmpty(priceInput.getText())
                && TextUtils.isEmpty(imageInput.getText())
                && TextUtils.isEmpty(descriptionInput.getText());
    }
}
