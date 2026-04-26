package com.github.furby73.reviewplugin.api;

public class GeminiAiClient implements AiClient {

    private final String apiKey;

    public GeminiAiClient(String apiKey) {
        this.apiKey = apiKey;
    }

    @Override
    public String reviewCode(String codeSnippet) throws Exception {
        // For now, return a fake response to test the UI flow
        return "This is a fake AI review for:\n"
                + codeSnippet.substring(0, Math.min(codeSnippet.length(), 20))
                + "...";
    }
}