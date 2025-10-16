package com.margsetu.app.models;

public class TransliterationRequest {
    private String text;
    private String source_script;
    private String target_script;

    public TransliterationRequest(String text, String sourceScript, String targetScript) {
        this.text = text;
        this.source_script = sourceScript;
        this.target_script = targetScript;
    }

    // Getters and setters
    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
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
}