package uz.pdp.voiceconvertor.factory;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.aspectj.apache.bcel.classfile.Module;
import org.springframework.aop.framework.AopConfigException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import uz.pdp.voiceconvertor.enums.Model;

@Service
@RequiredArgsConstructor
public class AITranscribeFactory {

    private final OpenAITranscribe openAITranscribe;
    private final GroqTranscribe groqTranscribe;
    private final GeminiTranscribe geminiTranscribe;


    public AITranscribe createTranscribe(Model model) {
        return switch (model) {
            case OPEN_AI -> openAITranscribe;
            case GROQ_AI -> groqTranscribe;
            case Gemini -> geminiTranscribe;
            default -> throw new IllegalArgumentException("Noto'g'ri model tanlandi: " + model);
        };
    }
}
