package transliteration;
import java.lang.Character.UnicodeBlock;

public class ScriptDetector {

    public static String detectScript(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "Unknown";
        }

        // --- SAFETY CHECK ---
        // Make sure the sample text is not longer than the actual text
        int sampleLength = Math.min(text.length(), 50); // Check the first 50 chars
        String sample = text.substring(0, sampleLength);

        // Your existing detection logic might be more complex.
        // This is a basic example.
        for (char c : sample.toCharArray()) {
            UnicodeBlock block = UnicodeBlock.of(c);
            if (block == UnicodeBlock.DEVANAGARI) {
                return "Devanagari";
            }
            if (block == UnicodeBlock.GURMUKHI) {
                return "Gurmukhi";
            }
            if (block == UnicodeBlock.TELUGU) {
                return "Telugu";
            }
        }

        return "Roman"; // Default to Roman if no other script is found
    }
}