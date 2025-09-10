package com.example.youtubeaudiototext.controller;

import org.vosk.Model;
import org.vosk.Recognizer;

import java.io.FileInputStream;

public class SpeechToTextTelugu {

    public static String convertAudioToText(String filePath, String modelPath) throws Exception {
        // Load Telugu (or any language) model
        Model model = new Model(modelPath);

        StringBuilder resultText = new StringBuilder();

        try (FileInputStream fis = new FileInputStream(filePath)) {
            Recognizer recognizer = new Recognizer(model, 16000);
            byte[] buffer = new byte[4096];
            int bytesRead;

            while ((bytesRead = fis.read(buffer)) >= 0) {
                if (recognizer.acceptWaveForm(buffer, bytesRead)) {
                    String text = extractText(recognizer.getResult());
                    if (!text.isBlank()) {
                        resultText.append(text).append(" ");
                    }
                }
            }

            // Append the last chunk
            String finalText = extractText(recognizer.getFinalResult());
            if (!finalText.isBlank()) {
                resultText.append(finalText);
            }
        }

        return resultText.toString().trim();
    }

    // Helper: Extract only recognized words from Vosk JSON
    private static String extractText(String json) {
        int idx = json.indexOf("\"text\" :");
        if (idx != -1) {
            String part = json.substring(idx + 9).trim();
            if (part.endsWith("}")) {
                part = part.substring(0, part.length() - 1);
            }
            return part.replaceAll("\"", "").trim();
        }
        return "";
    }
}
