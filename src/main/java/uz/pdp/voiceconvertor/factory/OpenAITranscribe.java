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
public class OpenAITranscribe implements AITranscribe {

    @Value("${openAI.url}")
    private String OPENAI_API_URL;
    @Value("${openAI.apiKey}")
    private String OPENAI_API_KEY;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;


    public OpenAITranscribe(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public String transcribe(MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }

        try {
            // 1. Headerlarni sozlash
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            headers.setBearerAuth(OPENAI_API_KEY);

            // 2. Body qismini (Multipart) yig'ish
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

            // Faylni resursga o'girish (fayl nomi bilan)
            ByteArrayResource fileResource = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename(); // API fayl nomini talab qiladi
                }
            };

            body.add("file", fileResource);
            body.add("model", "whisper-1"); // Eng sifatli model
            // body.add("language", "uz"); // Agar faqat o'zbek tili bo'lsa, aniqlikni oshirish uchun qo'shish mumkin

            // 3. Requestni yuborish
            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    OPENAI_API_URL,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            // 4. Javobni parse qilish (JSON ichidan "text" maydonini olish)
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                return root.path("text").asText();
            } else {
                throw new RuntimeException("API Error: " + response.getStatusCode());
            }

        } catch (IOException e) {
            throw new RuntimeException("File reading error", e);
        } catch (Exception e) {
            throw new RuntimeException("Transcription failed: " + e.getMessage(), e);
        }
    }
}