package uz.pdp.voiceconvertor.factory;

import lombok.SneakyThrows;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.vosk.LibVosk;
import org.vosk.LogLevel;
import org.vosk.Model;
import org.vosk.Recognizer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;


@Service
public class VoskTranscribe implements AITranscribe {


    private final Model model;

    public VoskTranscribe() {
        try {
            LibVosk.setLogLevel(LogLevel.DEBUG);
            this.model = new Model("src/main/resources/vosk-model-uz");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    @SneakyThrows
    public String transcribe(MultipartFile file) {
        File input = File.createTempFile("audio", ".mp3");
        file.transferTo(input);
        String ffmpegPath = "C:\\Users\\Lenovo\\Downloads\\ffmpeg\\bin\\ffmpeg.exe";

        // 2. ffmpeg orqali WAV ga konvert qilish
        File wav = File.createTempFile("audio", ".wav");
        Process process = new ProcessBuilder(
                ffmpegPath, "-y",
                "-i", input.getAbsolutePath(),
                "-ar", "16000",
                "-ac", "1",
                "-c:a", "pcm_s16le",
                wav.getAbsolutePath()
        ).start();
        process.waitFor();
        wav.getAbsolutePath();

        try (InputStream ais = new FileInputStream(wav.getAbsolutePath());
             Recognizer recognizer = new Recognizer(model, 16000)) {

            byte[] buffer = new byte[4096];
            int bytesRead;

            while ((bytesRead = ais.read(buffer)) >= 0) {
                recognizer.acceptWaveForm(buffer, bytesRead);
            }

            return recognizer.getFinalResult(); // JSON qaytadi
        }
    }
}
