package com.margsetu.app.models;

public class TransliterationResponse {
    private boolean success;
    private String original_text;
    private String transliterated_text;
    private String source_script;
    private String target_script;
    private String error;

    // Getters and setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getOriginal_text() {
        return original_text;
    }

    public void setOriginal_text(String original_text) {
        this.original_text = original_text;
    }

    public String getTransliterated_text() {
        return transliterated_text;
    }

    public void setTransliterated_text(String transliterated_text) {
        this.transliterated_text = transliterated_text;
    }

    public String getSource_script() {
        return source_script;
    }

    public void setSource_script(String source_script) {
        this.source_script = source_script;
    }

    public String getTarget_script() {
        return target_script;
    }

    public void setTarget_script(String target_script) {
        this.target_script = target_script;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}