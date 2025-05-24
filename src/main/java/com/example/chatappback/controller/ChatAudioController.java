package com.example.chatappback.controller;

import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "http://172.20.10.4")
public class ChatAudioController {

    private static final String AUDIO_DIR = "uploads/audio/";

    // Endpoint pour uploader un fichier audio
    @PostMapping("/{canalId}/upload-audio")
    public ResponseEntity<Map<String, String>> uploadAudio(@PathVariable Long canalId,
                                                           @RequestParam("file") MultipartFile file) {
        try {
            if (!file.getContentType().equals("audio/mpeg")) {
                return ResponseEntity.badRequest().body(Map.of("error", "Le fichier doit être au format MP3."));
            }

            // Créer le répertoire s’il n’existe pas
            File uploadDir = new File(AUDIO_DIR);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            String filename = UUID.randomUUID() + ".mp3";
            Path filepath = Paths.get(AUDIO_DIR, filename);
            Files.copy(file.getInputStream(), filepath, StandardCopyOption.REPLACE_EXISTING);

            String fileUrl = "/api/chat/audio/" + filename;
            return ResponseEntity.ok(Map.of("url", fileUrl));

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors du traitement du fichier audio"));
        }
    }

    // Endpoint pour lire le fichier audio
    @GetMapping("/audio/{filename:.+}")
    public ResponseEntity<UrlResource> getAudio(@PathVariable String filename) throws MalformedURLException {
        Path file = Paths.get(AUDIO_DIR, filename);
        if (!Files.exists(file)) {
            return ResponseEntity.notFound().build();
        }

        UrlResource resource = new UrlResource(file.toUri());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .body(resource);
    }
}

