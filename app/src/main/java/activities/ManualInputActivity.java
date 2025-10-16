package activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.margsetu.app.R;
import activities.ResultActivity;

public class ManualInputActivity extends AppCompatActivity {

    private TextInputEditText etInputText;
    private Button btnProcess;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manual_input);

        // Enable back button in action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Manual Input");
        }

        initViews();
        setupClickListeners();
    }

    /**
     * Initialize UI elements
     */
    private void initViews() {
        etInputText = findViewById(R.id.etInputText);
        btnProcess = findViewById(R.id.btnProcess);
    }

    /**
     * Setup button click listeners
     */
    private void setupClickListeners() {
        btnProcess.setOnClickListener(v -> processText());
    }

    /**
     * Validate and process input text
     */
    private void processText() {
        String inputText = etInputText.getText().toString().trim();

        // Check if text is empty
        if (TextUtils.isEmpty(inputText)) {
            Toast.makeText(this, "Please enter some text", Toast.LENGTH_SHORT).show();
            etInputText.requestFocus();
            return;
        }

        // Pass text to ResultActivity
        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra("input_text", inputText);
        intent.putExtra("source", "manual");
        startActivity(intent);
    }

    /**
     * Handle back button in action bar
     */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}