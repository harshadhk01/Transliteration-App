package activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.margsetu.app.R;
import com.example.margsetu.utils.ImageUtils;

import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    private Button btnScanSign, btnUploadImage, btnManualInput;
    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<String> storagePermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupLaunchers();
        setupClickListeners();
    }

    /**
     * Initialize all UI elements
     */
    private void initViews() {
        btnScanSign = findViewById(R.id.btnScanSign);
        btnUploadImage = findViewById(R.id.btnUploadImage);
        btnManualInput = findViewById(R.id.btnManualInput);
    }

    /**
     * Setup activity result launchers for gallery and permissions
     */
    private void setupLaunchers() {
        // Gallery launcher - handles image selection from gallery
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        processGalleryImage(imageUri);
                    }
                }
        );

        // Storage permission launcher
        storagePermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        openGallery();
                    } else {
                        Toast.makeText(this, "Storage permission required",
                                Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    /**
     * Setup click listeners for all buttons
     */
    private void setupClickListeners() {
        btnScanSign.setOnClickListener(v -> openCamera());
        btnUploadImage.setOnClickListener(v -> checkStoragePermissionAndOpenGallery());
        btnManualInput.setOnClickListener(v -> openManualInput());
    }

    /**
     * Open camera screen
     */
    private void openCamera() {
        Intent intent = new Intent(this, CameraActivity.class);
        startActivity(intent);
    }

    /**
     * Check storage permission before opening gallery
     */
    private void checkStoragePermissionAndOpenGallery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ uses READ_MEDIA_IMAGES
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                storagePermissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES);
            }
        } else {
            // Below Android 13 uses READ_EXTERNAL_STORAGE
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                storagePermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
            }
        }
    }

    /**
     * Open system gallery picker
     */
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    /**
     * Process image selected from gallery
     */
    private void processGalleryImage(Uri imageUri) {
        try {
            // Load bitmap from URI
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);

            // Optimize bitmap size for processing
            bitmap = ImageUtils.scaleBitmap(bitmap, 1024);

            // Convert to byte array for passing to ResultActivity
            byte[] byteArray = ImageUtils.bitmapToByteArray(bitmap);

            // Start ResultActivity with image data
            Intent intent = new Intent(this, ResultActivity.class);
            intent.putExtra("image", byteArray);
            startActivity(intent);

        } catch (IOException e) {
            Toast.makeText(this, "Error processing image", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Open manual text input screen
     */
    private void openManualInput() {
        Intent intent = new Intent(this, ManualInputActivity.class);
        startActivity(intent);
    }

    /**
     * Handle back button - double tap to access test activity
     */
    private long lastBackPress = 0;
    
    @Override
    public void onBackPressed() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastBackPress < 2000) {
            // Double tap detected - open test activity
            Intent intent = new Intent(this, TestActivity.class);
            startActivity(intent);
        } else {
            lastBackPress = currentTime;
            Toast.makeText(this, "Press back again to access test mode", Toast.LENGTH_SHORT).show();
        }
    }
}