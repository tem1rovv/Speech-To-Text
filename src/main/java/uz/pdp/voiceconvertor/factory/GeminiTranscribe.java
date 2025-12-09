package uz.pdp.voiceconvertor.factory;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import uz.pdp.voiceconvertor.factory.AITranscribe;

import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class GeminiTranscribe implements AITranscribe {

    @Value("${gemini.apiKey}")
    private String apiKey;

    @Value("${gemini.url}")
    private String url;


    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    @Override
    public String transcribe(MultipartFile file) {
        // URL xavfsizligi uchun (avvalgi tavsiya asosida)
        String finalUrl = url + "?key=" + apiKey;

        try {
            if (file.isEmpty()) {
                throw new RuntimeException("Audio fayl bo'sh!");
            }

            String base64Audio = Base64.getEncoder().encodeToString(file.getBytes());

            String mimeType = file.getContentType();
            if (mimeType == null || !mimeType.startsWith("audio")) {
                mimeType = "audio/mp3";
            }

            // --- O'ZGARG JOYI SHU YERDA ---
            String prompt = "You are a professional multilingual transcriber. " +
                    "Your task is to transcribe the audio exactly as spoken. " +
                    "Rules: " +
                    "1. Automatically detect the language(s) spoken in the audio. " +
                    "2. If the speaker switches languages (code-switching), transcribe each phrase in its original language. Do NOT translate. " +
                    "3. Maintain the original meaning and context. " +
                    "4. Output ONLY the transcribed text. Do not include any introductory notes, explanations, or timestamps.";
            // -----------------------------

            Map<String, Object> inlineData = new HashMap<>();
            inlineData.put("mime_type", mimeType);
            inlineData.put("data", base64Audio);

            Map<String, Object> audioPart = new HashMap<>();
            audioPart.put("inline_data", inlineData);

            Map<String, Object> textPart = new HashMap<>();
            textPart.put("text", prompt);

            Map<String, Object> content = new HashMap<>();
            content.put("parts", new Object[]{textPart, audioPart});

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("contents", Collections.singletonList(content));

            Map<String, Object> generationConfig = new HashMap<>();
            // Temperature 0.2 da qolgani yaxshi, u "ijodkorlikni" o'chirib, aniqlikni oshiradi
            generationConfig.put("temperature", 0.2);
            requestBody.put("generationConfig", generationConfig);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            log.info("Gemini API ga so'rov yuborilmoqda...");
            ResponseEntity<String> response = restTemplate.postForEntity(finalUrl, entity, String.class);

            JsonNode root = objectMapper.readTree(response.getBody());

            if (root.has("error")) {
                throw new RuntimeException("API Xatosi: " + root.get("error").get("message").asText());
            }

            if (root.path("candidates").isEmpty()) {
                return "Matnni aniqlab bo'lmadi.";
            }

            String text = root.path("candidates").get(0)
                    .path("content").path("parts").get(0)
                    .path("text").asText();

            return text.trim();

        } catch (HttpClientErrorException e) {
            log.error("HTTP Xatolik: {} - Body: {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Gemini API xatosi: " + e.getMessage());
        } catch (Exception e) {
            log.error("Kutilmagan xatolik", e);
            throw new RuntimeException("Tizim xatosi: " + e.getMessage());
        }
    }
}