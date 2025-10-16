package transliteration;
import android.content.Context;
import android.util.Log;

import com.margsetu.app.models.TransliterationRequest;
import com.margsetu.app.models.TransliterationResponse;
import com.example.margsetu.utils.APIClient;
import com.example.margsetu.utils.TransliterationAPI;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TransliterationEngine {

    private static final String TAG = "TransliterationEngine";
    private Context context;
    private boolean useBackend = true;

    private Map<String, String> devanagariToRoman;
    private Map<String, String> romanToDevanagari;
    private Map<String, String> gurmukhiToRoman;
    private Map<String, String> romanToGurmukhi;
    private Map<String, String> teluguToRoman;
    private Map<String, String> romanToTelugu;

    public TransliterationEngine(Context context) {
        this.context = context;
        try {
            initializeMappings();
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize transliteration mappings", e);
        }
    }

    public interface TransliterationCallback {
        void onSuccess(String transliteratedText);
        void onFailure(String error);
    }

    public void transliterateAsync(String text, String sourceScript, String targetScript,
                                   TransliterationCallback callback) {
        if (text == null || text.isEmpty()) {
            callback.onSuccess("");
            return;
        }

        if (sourceScript.equals(targetScript)) {
            callback.onSuccess(text);
            return;
        }

        if (useBackend) {
            transliterateWithBackend(text, sourceScript, targetScript, callback);
        } else {
            String result = transliterateLocally(text, sourceScript, targetScript);
            callback.onSuccess(result);
        }
    }

    public String transliterate(String text, String sourceScript, String targetScript) {
        return transliterateLocally(text, sourceScript, targetScript);
    }

    // <-- FIX 2: RESTORED THIS MISSING METHOD
    private void transliterateWithBackend(String text, String sourceScript, String targetScript,
                                          TransliterationCallback callback) {
        TransliterationAPI api = APIClient.getTransliterationAPI();
        TransliterationRequest request = new TransliterationRequest(text, sourceScript, targetScript);

        Call<TransliterationResponse> call = api.transliterate(request);

        call.enqueue(new Callback<TransliterationResponse>() {
            @Override
            public void onResponse(Call<TransliterationResponse> call,
                                   Response<TransliterationResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    TransliterationResponse result = response.body();
                    if (result.isSuccess()) {
                        Log.d(TAG, "Backend transliteration successful: " +
                                result.getTransliterated_text());
                        callback.onSuccess(result.getTransliterated_text());
                    } else {
                        Log.e(TAG, "Backend returned error: " + result.getError());
                        String localResult = transliterateLocally(text, sourceScript, targetScript);
                        callback.onSuccess(localResult);
                    }
                } else {
                    Log.e(TAG, "Backend response failed: " + response.code());
                    String localResult = transliterateLocally(text, sourceScript, targetScript);
                    callback.onSuccess(localResult);
                }
            }

            @Override
            public void onFailure(Call<TransliterationResponse> call, Throwable t) {
                Log.e(TAG, "Backend call failed: " + t.getMessage());
                String localResult = transliterateLocally(text, sourceScript, targetScript);
                callback.onSuccess(localResult);
            }
        });
    }

    // <-- FIX 3: RESTORED THIS MISSING METHOD
    private String transliterateLocally(String text, String sourceScript, String targetScript) {
        Map<String, String> mapping = getMapping(sourceScript, targetScript);
        if (mapping == null) {
            return text;
        }
        return applyMapping(text, mapping);
    }

    public void setUseBackend(boolean useBackend) {
        this.useBackend = useBackend;
    }

    private void initializeMappings() {
        initDevanagariMappings();
        initGurmukhiMappings();
        initTeluguMappings();
    }

    private Map<String, String> getMapping(String source, String target) {
        String key = source + "_to_" + target;

        switch (key) {
            case "Devanagari_to_Roman": return devanagariToRoman;
            case "Roman_to_Devanagari": return romanToDevanagari;
            case "Gurmukhi_to_Roman": return gurmukhiToRoman;
            case "Roman_to_Gurmukhi": return romanToGurmukhi;
            case "Telugu_to_Roman": return teluguToRoman;
            case "Roman_to_Telugu": return romanToTelugu;
            case "Devanagari_to_Gurmukhi": return createCrossMapping(devanagariToRoman, romanToGurmukhi);
            case "Devanagari_to_Telugu": return createCrossMapping(devanagariToRoman, romanToTelugu);
            case "Gurmukhi_to_Devanagari": return createCrossMapping(gurmukhiToRoman, romanToDevanagari);
            case "Gurmukhi_to_Telugu": return createCrossMapping(gurmukhiToRoman, romanToTelugu);
            case "Telugu_to_Devanagari": return createCrossMapping(teluguToRoman, romanToDevanagari);
            case "Telugu_to_Gurmukhi": return createCrossMapping(teluguToRoman, romanToGurmukhi);
            default: return null;
        }
    }

    private Map<String, String> createCrossMapping(Map<String, String> map1, Map<String, String> map2) {
        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, String> entry : map1.entrySet()) {
            String intermediate = entry.getValue();
            if (map2.containsKey(intermediate)) {
                result.put(entry.getKey(), map2.get(intermediate));
            }
        }
        return result;
    }

    private String applyMapping(String text, Map<String, String> mapping) {
        StringBuilder result = new StringBuilder();
        int i = 0;
        while (i < text.length()) {
            boolean matched = false;
            for (int len = Math.min(3, text.length() - i); len > 0; len--) {
                String substring = text.substring(i, i + len);
                if (mapping.containsKey(substring)) {
                    result.append(mapping.get(substring));
                    i += len;
                    matched = true;
                    break;
                }
            }
            if (!matched) {
                result.append(text.charAt(i));
                i++;
            }
        }
        return result.toString();
    }

    // (The new improved mappings from before)
    private void initDevanagariMappings() {
        devanagariToRoman = new HashMap<>();
        romanToDevanagari = new HashMap<>();

        addBidirectionalMapping("अ", "a", devanagariToRoman, romanToDevanagari);
        addBidirectionalMapping("आ", "aa", devanagariToRoman, romanToDevanagari);
        addBidirectionalMapping("इ", "i", devanagariToRoman, romanToDevanagari);
        addBidirectionalMapping("ई", "ee", devanagariToRoman, romanToDevanagari);
        addBidirectionalMapping("उ", "u", devanagariToRoman, romanToDevanagari);
        addBidirectionalMapping("ऊ", "oo", devanagariToRoman, romanToDevanagari);
        addBidirectionalMapping("ऋ", "ri", devanagariToRoman, romanToDevanagari);
        addBidirectionalMapping("ए", "e", devanagariToRoman, romanToDevanagari);
        addBidirectionalMapping("ऐ", "ai", devanagariToRoman, romanToDevanagari);
        addBidirectionalMapping("ओ", "o", devanagariToRoman, romanToDevanagari);
        addBidirectionalMapping("औ", "au", devanagariToRoman, romanToDevanagari);

        devanagariToRoman.put("ा", "a");
        devanagariToRoman.put("ि", "i");
        devanagariToRoman.put("ी", "ee");
        devanagariToRoman.put("ु", "u");
        devanagariToRoman.put("ू", "oo");
        devanagariToRoman.put("ृ", "ri");
        devanagariToRoman.put("े", "e");
        devanagariToRoman.put("ै", "ai");
        devanagariToRoman.put("ो", "o");
        devanagariToRoman.put("ौ", "au");

        addBidirectionalMapping("ं", "n", devanagariToRoman, romanToDevanagari);
        addBidirectionalMapping("ः", "ah", devanagariToRoman, romanToDevanagari);
        addBidirectionalMapping("ँ", "n", devanagariToRoman, romanToDevanagari);
        devanagariToRoman.put("्", "");

        String[] consonants = {"क", "ख", "ग", "घ", "ङ", "च", "छ", "ज", "झ", "ञ", "ट", "ठ", "ड", "ढ", "ण", "त", "थ", "द", "ध", "न", "प", "फ", "ब", "भ", "म", "य", "र", "ल", "व", "श", "ष", "स", "ह"};
        String[] romanConsonants = {"k", "kh", "g", "gh", "ng", "ch", "chh", "j", "jh", "ny", "t", "th", "d", "dh", "n", "t", "th", "d", "dh", "n", "p", "ph", "b", "bh", "m", "y", "r", "l", "v", "sh", "sh", "s", "h"};

        for (int i = 0; i < consonants.length; i++) {
            String c = consonants[i];
            String rc = romanConsonants[i];
            addBidirectionalMapping(c, rc + "a", devanagariToRoman, romanToDevanagari);
            romanToDevanagari.put(rc, c + "्");
            romanToDevanagari.put(rc + "aa", c + "ा");
            romanToDevanagari.put(rc + "i", c + "ि");
            romanToDevanagari.put(rc + "ee", c + "ी");
            romanToDevanagari.put(rc + "u", c + "ु");
            romanToDevanagari.put(rc + "oo", c + "ू");
            romanToDevanagari.put(rc + "ri", c + "ृ");
            romanToDevanagari.put(rc + "e", c + "े");
            romanToDevanagari.put(rc + "ai", c + "ै");
            romanToDevanagari.put(rc + "o", c + "ो");
            romanToDevanagari.put(rc + "au", c + "ौ");
        }

        addBidirectionalMapping("क्ष", "ksha", devanagariToRoman, romanToDevanagari);
        addBidirectionalMapping("त्र", "tra", devanagariToRoman, romanToDevanagari);
        addBidirectionalMapping("ज्ञ", "gya", devanagariToRoman, romanToDevanagari);

        for (int i = 0; i <= 9; i++) {
            char devanagariDigit = (char) ('\u0966' + i);
            addBidirectionalMapping(String.valueOf(devanagariDigit), String.valueOf(i), devanagariToRoman, romanToDevanagari);
        }
    }

    private void initGurmukhiMappings() {
        gurmukhiToRoman = new HashMap<>();
        romanToGurmukhi = new HashMap<>();
        addBidirectionalMapping("ਅ", "a", gurmukhiToRoman, romanToGurmukhi);
        addBidirectionalMapping("ਆ", "aa", gurmukhiToRoman, romanToGurmukhi);
    }

    private void initTeluguMappings() {
        teluguToRoman = new HashMap<>();
        romanToTelugu = new HashMap<>();
        addBidirectionalMapping("అ", "a", teluguToRoman, romanToTelugu);
        addBidirectionalMapping("ఆ", "aa", teluguToRoman, romanToTelugu);
    }

    private void addBidirectionalMapping(String script, String roman,
                                         Map<String, String> scriptToRoman,
                                         Map<String, String> romanToScript) {
        scriptToRoman.put(script, roman);
        romanToScript.put(roman, script);
    }
}