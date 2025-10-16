package com.example.margsetu.utils;

import android.graphics.Bitmap;
import android.util.Log;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

public class OCRProcessor {

    private static final String TAG = "OCRProcessor";

    public interface OCRCallback {
        void onSuccess(String recognizedText);
        void onFailure(Exception e);
    }

    /**
     * Process image with Latin script recognizer
     */
    public static void processImageLatin(Bitmap bitmap, OCRCallback callback) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);

        TextRecognizer recognizer = TextRecognition.getClient(
                TextRecognizerOptions.DEFAULT_OPTIONS
        );

        recognizer.process(image)
                .addOnSuccessListener(visionText -> {
                    String text = extractText(visionText);
                    callback.onSuccess(text);
                })
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Process image with Devanagari script recognizer
     */
    public static void processImageDevanagari(Bitmap bitmap, OCRCallback callback) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);

        TextRecognizer recognizer = TextRecognition.getClient(
                new DevanagariTextRecognizerOptions.Builder().build()
        );

        recognizer.process(image)
                .addOnSuccessListener(visionText -> {
                    String text = extractText(visionText);
                    callback.onSuccess(text);
                })
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Process image with auto-detection of script
     */
    public static void processImageAuto(Bitmap bitmap, OCRCallback callback) {
        // First try Devanagari (most Indian street signs)
        processImageDevanagari(bitmap, new OCRCallback() {
            @Override
            public void onSuccess(String devanagariText) {
                if (devanagariText != null && !devanagariText.trim().isEmpty()) {
                    callback.onSuccess(devanagariText);
                } else {
                    // If empty, try Latin
                    processImageLatin(bitmap, callback);
                }
            }

            @Override
            public void onFailure(Exception e) {
                // If Devanagari fails, try Latin
                processImageLatin(bitmap, callback);
            }
        });
    }

    /**
     * Extract text from ML Kit Text object
     */
    private static String extractText(Text visionText) {
        StringBuilder result = new StringBuilder();

        for (Text.TextBlock block : visionText.getTextBlocks()) {
            for (Text.Line line : block.getLines()) {
                result.append(line.getText()).append("\n");
            }
        }

        String finalText = result.toString().trim();
        Log.d(TAG, "Recognized text: " + finalText);

        return finalText;
    }
}