package activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.margsetu.app.R;
import com.example.margsetu.utils.ImageUtils;

public class ARActivity extends AppCompatActivity {

    private TextView tvAROverlay;
    private ImageButton btnCloseAR;

    private String originalText;
    private String transliteratedText;
    private Bitmap capturedImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ar);

        // Get the bitmap from the static holder
        Bitmap capturedImage = com.example.margsetu.utils.ImageDataHolder.image;

        // IMPORTANT: Clear the holder to avoid memory leaks
        com.example.margsetu.utils.ImageDataHolder.image = null;

        // Hide action bar for immersive AR experience
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        initViews();
        loadData();
        setupClickListeners();
    }

    /**
     * Initialize UI elements
     */
    private void initViews() {
        tvAROverlay = findViewById(R.id.tvAROverlay);
        btnCloseAR = findViewById(R.id.btnCloseAR);
    }

    /**
     * Load data from intent
     */
    private void loadData() {
        Intent intent = getIntent();

        originalText = intent.getStringExtra("original_text");
        transliteratedText = intent.getStringExtra("transliterated_text");

        byte[] byteArray = intent.getByteArrayExtra("image");
        if (byteArray != null) {
            capturedImage = ImageUtils.byteArrayToBitmap(byteArray);
        }

        // Display transliterated text as overlay
        if (transliteratedText != null && !transliteratedText.isEmpty()) {
            tvAROverlay.setText(transliteratedText);
        } else {
            tvAROverlay.setText("No transliteration available");
        }
    }

    /**
     * Setup click listeners
     */
    private void setupClickListeners() {
        btnCloseAR.setOnClickListener(v -> finish());
    }

    /**
     * Keep screen on while in AR mode
     */
    @Override
    protected void onResume() {
        super.onResume();
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    /**
     * Release screen lock when leaving AR mode
     */
    @Override
    protected void onPause() {
        super.onPause();
        getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }
}