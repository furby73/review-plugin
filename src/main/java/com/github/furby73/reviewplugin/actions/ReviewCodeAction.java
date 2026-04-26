package com.github.furby73.reviewplugin.actions;

import com.github.furby73.reviewplugin.api.AiClient;
import com.github.furby73.reviewplugin.api.GeminiAiClient;
import com.intellij.credentialStore.CredentialAttributes;
import com.intellij.credentialStore.CredentialAttributesKt;
import com.intellij.credentialStore.Credentials;
import com.intellij.ide.passwordSafe.PasswordSafe;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import org.jetbrains.annotations.NotNull;

public class ReviewCodeAction extends AnAction {

    private static final CredentialAttributes CREDENTIAL_ATTRIBUTES =
            new CredentialAttributes(CredentialAttributesKt.generateServiceName("AiCodeReviewer", "GeminiApiKey"));

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        Editor editor = e.getData(CommonDataKeys.EDITOR);
        Project project = e.getProject();

        if (editor == null || project == null) return;

        String selectedText = editor.getSelectionModel().getSelectedText();
        if (selectedText == null || selectedText.trim().isEmpty()) {
            Messages.showWarningDialog(project, "Please select some code to review.", "No Code Selected");
            return;
        }

        String apiKey = getOrPromptForApiKey(project);
        if (apiKey == null || apiKey.trim().isEmpty()) {
            return;
        }

        ProgressManager.getInstance().run(new Task.Backgroundable(project, "AI is reviewing your code...", false) {
            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                try {
                    AiClient aiClient = new GeminiAiClient(apiKey);
                    String reviewResult = aiClient.reviewCode(selectedText);

                    ApplicationManager.getApplication().invokeLater(() ->
                            Messages.showInfoMessage(project, reviewResult, "AI Code Review"));

                } catch (Exception ex) {
                    ApplicationManager.getApplication().invokeLater(() -> {
                        Messages.showErrorDialog(project, "Failed to get review:\n" + ex.getMessage(), "API Error");
                        PasswordSafe.getInstance().setPassword(CREDENTIAL_ATTRIBUTES, null);
                    });
                }
            }
        });
    }

    private String getOrPromptForApiKey(Project project) {
        String savedKey = PasswordSafe.getInstance().getPassword(CREDENTIAL_ATTRIBUTES);

        if (savedKey != null && !savedKey.isEmpty()) {
            return savedKey;
        }

        String newKey = Messages.showInputDialog(
                project,
                "Please enter your Gemini API Key to use the reviewer:",
                "Gemini API Key Required",
                Messages.getQuestionIcon()
        );

        if (newKey != null && !newKey.trim().isEmpty()) {
            PasswordSafe.getInstance().set(CREDENTIAL_ATTRIBUTES, new Credentials("GeminiUser", newKey));
        }

        return newKey;
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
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