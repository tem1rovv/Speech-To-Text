package uz.pdp.voiceconvertor.service;

import org.springframework.web.multipart.MultipartFile;
import uz.pdp.voiceconvertor.enums.Model;

public interface VoiceConvertService {


    Object voiceConvert(MultipartFile file, Model model);
}
