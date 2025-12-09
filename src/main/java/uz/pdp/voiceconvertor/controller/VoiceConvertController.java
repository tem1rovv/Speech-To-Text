package uz.pdp.voiceconvertor.controller;


import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import uz.pdp.voiceconvertor.enums.Model;
import uz.pdp.voiceconvertor.service.VoiceConvertService;
import uz.pdp.voiceconvertor.service.VoiceConvertServiceImpl;

@RestController
@RequestMapping("/api/v1")
public class VoiceConvertController {


    private final VoiceConvertService voiceConvertService;

    public VoiceConvertController(VoiceConvertService voiceConvertService) {
        this.voiceConvertService = voiceConvertService;
    }

    @PostMapping(
            value = "/voice",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> voiceConvert(
            @RequestParam MultipartFile file,
            @RequestParam Model model
    ) {
        return ResponseEntity.ok(voiceConvertService.voiceConvert(file, model));
    }

}
