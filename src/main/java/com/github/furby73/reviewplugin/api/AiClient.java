package com.github.furby73.reviewplugin.api;

public interface AiClient {
    String reviewCode(String codeSnippet) throws Exception;
}