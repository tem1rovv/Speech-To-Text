package uz.pdp.voiceconvertor.service;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import uz.pdp.voiceconvertor.enums.Model;
import uz.pdp.voiceconvertor.factory.AITranscribe;
import uz.pdp.voiceconvertor.factory.AITranscribeFactory;

@Service
@RequiredArgsConstructor
public class VoiceConvertServiceImpl implements VoiceConvertService {

    private final AITranscribeFactory aiTranscribeFactory;


    public String voiceConvert(MultipartFile file, Model model) {

        AITranscribe aiTranscribe = aiTranscribeFactory.createTranscribe(model);
        return aiTranscribe.transcribe(file);
    }
}
