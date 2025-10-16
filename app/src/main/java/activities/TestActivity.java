package activities;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class TestActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            // Create a simple layout programmatically
            TextView textView = new TextView(this);
            textView.setText("Test Activity - App is working!");
            textView.setTextSize(20);
            textView.setPadding(50, 50, 50, 50);
            
            setContentView(textView);
            
            Toast.makeText(this, "Test activity loaded successfully!", Toast.LENGTH_SHORT).show();
            
        } catch (Exception e) {
            Toast.makeText(this, "Test activity error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }
}
