package com.example.margsetu.utils; // Or your correct package name

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import androidx.camera.core.ImageProxy;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;

public class ImageUtils {

    public static Bitmap imageProxyToBitmap(ImageProxy image) {
        ImageProxy.PlaneProxy planeProxy = image.getPlanes()[0];
        ByteBuffer buffer = planeProxy.getBuffer();
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }

    public static byte[] bitmapToByteArray(Bitmap bitmap) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        return stream.toByteArray();
    }

    public static Bitmap byteArrayToBitmap(byte[] byteArray) {
        return BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
    }

    // **ADD THIS NEW METHOD**
    // Scales a bitmap to a maximum dimension while maintaining aspect ratio.
    public static Bitmap scaleBitmap(Bitmap bitmap, int maxDimension) {
        int originalWidth = bitmap.getWidth();
        int originalHeight = bitmap.getHeight();

        if (originalWidth <= maxDimension && originalHeight <= maxDimension) {
            return bitmap;
        }

        int scaledWidth;
        int scaledHeight;

        if (originalWidth > originalHeight) {
            scaledWidth = maxDimension;
            scaledHeight = (int) (originalHeight * (float) maxDimension / originalWidth);
        } else {
            scaledHeight = maxDimension;
            scaledWidth = (int) (originalWidth * (float) maxDimension / originalHeight);
        }

        return Bitmap.createScaledBitmap(bitmap, scaledWidth, scaledHeight, true);
    }
}