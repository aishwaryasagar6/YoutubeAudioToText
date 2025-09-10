package com.example.youtubeaudiototext.controller;

import org.springframework.web.bind.annotation.*;
import java.io.*;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class AudioController {

    @PostMapping("/youtube-to-text")
    public String convertYoutubeToText(@RequestParam String youtubeUrl,String language) {
        String uniqueId = UUID.randomUUID().toString();  // unique for each request
        String rawFile = "audio_raw_" + uniqueId + ".wav";
        String processedFile = "audio_mono_" + uniqueId + ".wav";
        String transcriptFile = "transcript_" + uniqueId + ".txt";

        try {
            // 1. Download YouTube audio
            ProcessBuilder downloadBuilder = new ProcessBuilder(
                    "yt-dlp", "-x",
                    "--audio-format", "wav",
                    "-o", rawFile,
                    youtubeUrl
            );
            downloadBuilder.inheritIO();
            Process downloadProcess = downloadBuilder.start();
            downloadProcess.waitFor();

            // 2. Convert to 16kHz mono
            ProcessBuilder ffmpegBuilder = new ProcessBuilder(
                    "ffmpeg", "-y", "-i", rawFile,
                    "-ar", "16000", "-ac", "1", "-acodec", "pcm_s16le",
                    processedFile
            );
            ffmpegBuilder.inheritIO();
            Process ffmpegProcess = ffmpegBuilder.start();
            ffmpegProcess.waitFor();
            String languageset;
            // 3. Speech-to-text
            if(language.equals("telugu"))
            {
            languageset="models/vosk-model-small-te-0.42";
            System.out.println("Hi");
            }
            else {
            languageset="models/vosk-model-small-en-us-0.15";
            }
            String transcript = SpeechToTextTelugu.convertAudioToText(processedFile,languageset);

            // 4. Clean transcript
            String cleanedText = transcript.replaceAll("[{}\"]", "")
                                           .replaceAll("\\n+", " ")
                                           .trim();

            // 5. Save unique transcript file
            try (FileWriter fw = new FileWriter(transcriptFile)) {
                fw.write(cleanedText);
            }

            // 6. (Optional) Cleanup old audio files
            new File(rawFile).delete();
            new File(processedFile).delete();

            return cleanedText.isEmpty() ? "No speech recognized" : cleanedText;

        } catch (Exception e) {
            e.printStackTrace();
            return "Error: " + e.getMessage();
        }
    }
}

