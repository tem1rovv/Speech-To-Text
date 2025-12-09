package uz.pdp.voiceconvertor.factory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;

@Service
public class GroqTranscribe implements AITranscribe {

    @Value("${groq.apiKey}")
    private String GROQ_API_KEY;
    @Value("${groq.url}")
    private String GROQ_API_URL;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public GroqTranscribe(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public String transcribe(MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("Fayl bo'sh");
        }

        try {
            // 1. Headerlar
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            headers.setBearerAuth(GROQ_API_KEY);

            // 2. Body (Multipart) yig'ish
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

            ByteArrayResource fileResource = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename(); // Fayl nomini saqlash muhim
                }
            };

            // Faylni qo'shamiz
            body.add("file", fileResource);

            // Model: Groq dagi eng kuchlisi
            body.add("model", "whisper-large-v3");

            // --- MUHIM: Prompt va Sozlamalar ---

            // Prompt: AI ga kontekst va qoidalar berish
            String instruction = "You are a professional multilingual transcriber. \" +\n" +
                    "                    \"Your task is to transcribe the audio exactly as spoken. \" +\n" +
                    "                    \"Rules: \" +\n" +
                    "                    \"1. Automatically detect the language(s) spoken in the audio. \" +\n" +
                    "                    \"2. If the speaker switches languages (code-switching), transcribe each phrase in its original language. Do NOT translate. \" +\n" +
                    "                    \"3. Maintain the original meaning and context. \" +\n" +
                    "                    \"4. Output ONLY the transcribed text. Do not include any introductory notes, explanations, or timestamps.";

            body.add("prompt", instruction);

            // Temperature: 0 bo'lsa AI "ijod" qilmaydi, aniq yozadi
            body.add("temperature", 0.0);

            // Response format: json (default) yoki verbose_json
            body.add("response_format", "json");

            // DIQQAT: "language" parametrini QO'SHMANG.
            // Agar qo'shsangiz, AI faqat o'sha tilda yozishga majburlanadi va
            // boshqa tildagi so'zlarni xato yozadi.
            // body.add("language", "uz"); // Olib tashlandi

            // 3. Request yuborish
            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    GROQ_API_URL,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            // 4. Javobni olish
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                return root.path("text").asText().trim();
            } else {
                throw new RuntimeException("Groq API Xatolik: " + response.getStatusCode());
            }

        } catch (IOException e) {
            throw new RuntimeException("Faylni o'qishda xatolik", e);
        } catch (Exception e) {
            throw new RuntimeException("Groq Transkripsiya xatosi: " + e.getMessage(), e);
        }
    }
}