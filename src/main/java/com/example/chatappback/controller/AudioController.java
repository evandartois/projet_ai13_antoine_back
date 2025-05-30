package com.example.chatappback.controller;

import jakarta.annotation.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@RestController
@RequestMapping("/api/audio")
@CrossOrigin(origins = "http://172.20.10.4")
public class AudioController {

    private static final String UPLOAD_DIR = "uploads/";

    /*
        Ce contrôleur gère l'upload et la lecture de fichiers audio MP3.
        Il permet aux utilisateurs d'uploader des fichiers audio et
        de les lire via une URL envoyé grâce à la websocket.
        Les fichiers sont stockés dans un dossier spécifique sur le serveur.
     */
    @PostMapping("/upload")
    public ResponseEntity<String> uploadAudio(@RequestParam("file") MultipartFile file) {
        try {
            if (!file.getContentType().equals("audio/mpeg")) {
                return ResponseEntity.badRequest().body("Le fichier doit être un MP3.");
            }

            // Crée le dossier s’il n’existe pas
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            String filename = UUID.randomUUID() + ".mp3";
            Path filepath = Paths.get(UPLOAD_DIR, filename);
            Files.copy(file.getInputStream(), filepath, StandardCopyOption.REPLACE_EXISTING);

            // Retourne une URL ou un identifiant
            return ResponseEntity.ok("/api/audio/play/" + filename);
        } catch (IOException e) {
            return ResponseEntity.status(500).body("Erreur lors de l'upload.");
        }
    }
    /*
        Cette méthode permet de lire un fichier audio MP3.
        Elle prend en paramètre le nom du fichier et retourne le contenu du fichier
        avec le type MIME approprié.
        Si le fichier n'existe pas ou n'est pas lisible, elle retourne une erreur 404.
     */
    @GetMapping("/play/{filename}")
    public ResponseEntity<Resource> getAudio(@PathVariable String filename) throws IOException {
        Path file = Paths.get(UPLOAD_DIR, filename);
        UrlResource resource = new UrlResource(file.toUri());

        if (resource.exists() && resource.isReadable()) {
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("audio/mpeg"))
                    .body((Resource) resource);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}


