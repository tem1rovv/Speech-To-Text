package uz.pdp.voiceconvertor.factory;

import org.springframework.web.multipart.MultipartFile;

public interface AITranscribe {

    String transcribe(MultipartFile file);
}
