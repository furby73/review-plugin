package com.github.furby73.reviewplugin.actions;

import com.github.furby73.reviewplugin.api.AiClient;
import com.github.furby73.reviewplugin.api.GeminiAiClient;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import org.jetbrains.annotations.NotNull;

public class ReviewCodeAction extends AnAction {

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        Editor editor = e.getData(CommonDataKeys.EDITOR);
        Project project = e.getProject();

        if (editor == null) {
            System.out.println("No active editor found.");
            return;
        }

        String selectedText = editor.getSelectionModel().getSelectedText();
        if (selectedText == null || selectedText.trim().isEmpty()) {
            Messages.showWarningDialog(project, "Select code to review.", "No Code Selected");
            return;
        }

        AiClient aiClient = new GeminiAiClient("API_KEY");

        try {
            String reviewResult = aiClient.reviewCode(selectedText);
            Messages.showInfoMessage(project, reviewResult, "AI Code Review Result");
        } catch (Exception ex) {
            Messages.showErrorDialog(project, "Error calling AI: " + ex.getMessage(), "AI Error");
        }
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        // Only when something is selected
        Editor editor = e.getData(CommonDataKeys.EDITOR);
        e.getPresentation().setEnabledAndVisible(
                editor != null && editor.getSelectionModel().hasSelection()
        );
    }

    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.EDT;
    }
}