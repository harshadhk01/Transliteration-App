package activities;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions;
import com.margsetu.app.R;
import transliteration.ScriptDetector;
import transliteration.TransliterationEngine;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

public class ResultActivity extends AppCompatActivity {

    // Key for saving state
    private static final String KEY_IMAGE_URI = "key_image_uri";

    private ImageView imgPreview;
    private TextView tvDetectedText, tvTransliteratedText, tvDetectedScript;
    private Spinner spinnerTargetScript;
    private Button btnCopy, btnSpeak, btnTryAgain;
    private ProgressBar progressBar;
    private CardView cardDetected, cardTransliterated;

    private String detectedText = "";
    private String detectedScript = "";
    private String transliteratedText = "";
    private String imageUriString; // Store the URI as a class member

    private TextToSpeech tts;
    private boolean isTtsInitialized = false;
    private TransliterationEngine transliterationEngine;
    private TextRecognizer textRecognizer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        initViews();
        initTTS();

        textRecognizer = TextRecognition.getClient(new DevanagariTextRecognizerOptions.Builder().build());
        transliterationEngine = new TransliterationEngine(this);

        setupSpinner();
        setupClickListeners();

        // ** NEW LIFECYCLE-AWARE LOGIC **
        if (savedInstanceState != null) {
            // The activity is being recreated, so restore the URI from the bundle
            imageUriString = savedInstanceState.getString(KEY_IMAGE_URI);
        } else {
            // This is the first time the activity is created, get URI from Intent
            imageUriString = getIntent().getStringExtra("image_uri");
        }

        processInput();
    }

    // ** NEW METHOD TO SAVE THE STATE **
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        // Save the image URI string to the bundle
        if (imageUriString != null) {
            outState.putString(KEY_IMAGE_URI, imageUriString);
        }
    }

    private void initViews() {
        imgPreview = findViewById(R.id.imgPreview);
        tvDetectedText = findViewById(R.id.tvDetectedText);
        // ... (rest of initViews is the same)
        tvTransliteratedText = findViewById(R.id.tvTransliteratedText);
        tvDetectedScript = findViewById(R.id.tvDetectedScript);
        spinnerTargetScript = findViewById(R.id.spinnerTargetScript);
        btnCopy = findViewById(R.id.btnCopy);
        btnSpeak = findViewById(R.id.btnSpeak);
        btnTryAgain = findViewById(R.id.btnTryAgain);
        progressBar = findViewById(R.id.progressBar);
        cardDetected = findViewById(R.id.cardDetected);
        cardTransliterated = findViewById(R.id.cardTransliterated);
        btnSpeak.setEnabled(false);
    }

    private void processInput() {
        Intent intent = getIntent();
        String source = intent.getStringExtra("source");

        if ("manual".equals(source)) {
            detectedText = intent.getStringExtra("input_text");
            imgPreview.setVisibility(View.GONE);
            displayResults();
        } else if (imageUriString != null) {
            try {
                Uri imageUri = Uri.parse(imageUriString);

                InputStream imageStream;
                if ("content".equals(imageUri.getScheme())) {
                    imageStream = getContentResolver().openInputStream(imageUri);
                } else {
                    imageStream = new FileInputStream(new File(imageUri.getPath()));
                }

                Bitmap capturedImage = BitmapFactory.decodeStream(imageStream);
                if (imageStream != null) imageStream.close();

                if (capturedImage != null) {
                    imgPreview.setImageBitmap(capturedImage);
                    performOCR(capturedImage);
                } else {
                    showError("Error: Failed to decode image from file.");
                }
            } catch (IOException e) {
                Log.e("ResultActivity", "File could not be read from URI", e);
                showError("Error: Image file could not be read.");
            }
        } else {
            // This error will now only show if the URI was truly never sent or restored.
            showError("Error: Could not receive the image.");
        }
    }

    // (The rest of your file (performOCR, displayResults, etc.) is unchanged.)
    // ...
    private void performOCR(Bitmap bitmap) {
        progressBar.setVisibility(View.VISIBLE);
        cardDetected.setVisibility(View.GONE);
        cardTransliterated.setVisibility(View.GONE);
        InputImage image = InputImage.fromBitmap(bitmap, 0);
        textRecognizer.process(image)
                .addOnSuccessListener(visionText -> {
                    progressBar.setVisibility(View.GONE);
                    String recognizedText = visionText.getText();
                    if (recognizedText != null && !recognizedText.trim().isEmpty()) {
                        detectedText = recognizedText;
                        displayResults();
                    } else {
                        showError(getString(R.string.no_text_detected));
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Log.e("OCR", "Text recognition failed", e);
                    showError(getString(R.string.error_processing));
                });
    }

    private void displayResults() {
        detectedScript = ScriptDetector.detectScript(detectedText);
        cardDetected.setVisibility(View.VISIBLE);
        tvDetectedText.setText(detectedText);
        tvDetectedScript.setText("Detected Script: " + detectedScript);
        autoSelectTargetScript();
        performTransliteration();
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        tvDetectedText.setText(message);
        cardDetected.setVisibility(View.VISIBLE);
        btnTryAgain.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (textRecognizer != null) {
            textRecognizer.close();
        }
        super.onDestroy();
    }

    private void initTTS() {
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = tts.setLanguage(new Locale("hi", "IN"));
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts.setLanguage(Locale.US);
                }
                isTtsInitialized = true;
                btnSpeak.setEnabled(true);
            } else {
                isTtsInitialized = false;
                Log.e("TTS", "Initialization failed.");
            }
        });
    }

    private void setupSpinner() {
        String[] scripts = {"Devanagari (हिंदी)", "Gurmukhi (ਪੰਜਾਬੀ)", "Telugu (తెలుగు)", "Roman (English)"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, scripts);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTargetScript.setAdapter(adapter);
        spinnerTargetScript.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                performTransliteration();
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private void setupClickListeners() {
        btnCopy.setOnClickListener(v -> copyToClipboard());
        btnSpeak.setOnClickListener(v -> speakText());
        btnTryAgain.setOnClickListener(v -> finish());
    }

    private void autoSelectTargetScript() {
        switch (detectedScript) {
            case "Devanagari": spinnerTargetScript.setSelection(3); break;
            default: spinnerTargetScript.setSelection(0); break;
        }
    }

    private void performTransliteration() {
        if (detectedText.isEmpty()) return;
        String targetScript = getSelectedTargetScript();
        progressBar.setVisibility(View.VISIBLE);
        cardTransliterated.setVisibility(View.GONE);
        transliterationEngine.transliterateAsync(detectedText, detectedScript, targetScript, new TransliterationEngine.TransliterationCallback() {
            @Override
            public void onSuccess(String result) {
                runOnUiThread(() -> {
                    transliteratedText = result;
                    progressBar.setVisibility(View.GONE);
                    cardTransliterated.setVisibility(View.VISIBLE);
                    tvTransliteratedText.setText(transliteratedText);
                    updateTTSLanguage(targetScript);
                });
            }
            @Override
            public void onFailure(String error) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(ResultActivity.this, "Transliteration error: " + error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private String getSelectedTargetScript() {
        int position = spinnerTargetScript.getSelectedItemPosition();
        switch (position) {
            case 0: return "Devanagari";
            case 1: return "Gurmukhi";
            case 2: return "Telugu";
            case 3: return "Roman";
            default: return "Devanagari";
        }
    }

    private void updateTTSLanguage(String targetScript) {
        if (tts == null) return;
        switch (targetScript) {
            case "Devanagari": tts.setLanguage(new Locale("hi", "IN")); break;
            case "Gurmukhi": tts.setLanguage(new Locale("pa", "IN")); break;
            case "Telugu": tts.setLanguage(new Locale("te", "IN")); break;
            case "Roman": tts.setLanguage(Locale.US); break;
        }
    }

    private void copyToClipboard() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Transliterated Text", transliteratedText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Text copied to clipboard", Toast.LENGTH_SHORT).show();
    }

    private void speakText() {
        if (isTtsInitialized && !transliteratedText.isEmpty()) {
            tts.speak(transliteratedText, TextToSpeech.QUEUE_FLUSH, null, null);
        } else {
            Toast.makeText(this, "Text-to-Speech not available", Toast.LENGTH_SHORT).show();
        }
    }
}