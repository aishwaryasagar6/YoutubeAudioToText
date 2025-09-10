package com.example.youtubeaudiototext.controller;

import org.vosk.Model;
import org.vosk.Recognizer;

import java.io.FileInputStream;

public class SpeechToText {

    public static String convertAudioToText(String filePath) throws Exception {
        // Load Vosk model (place the model in /models/)
        Model model = new Model("models/vosk-model-small-en-us-0.15");

        StringBuilder resultText = new StringBuilder();

        try (FileInputStream fis = new FileInputStream(filePath)) {
            Recognizer recognizer = new Recognizer(model, 16000);
            byte[] buffer = new byte[4096];
            int bytesRead;

            while ((bytesRead = fis.read(buffer)) >= 0) {
                if (recognizer.acceptWaveForm(buffer, bytesRead)) {
                    resultText.append(recognizer.getResult()).append("\n");
                }
            }
            resultText.append(recognizer.getFinalResult());
        }

        return resultText.toString();
    }
}
