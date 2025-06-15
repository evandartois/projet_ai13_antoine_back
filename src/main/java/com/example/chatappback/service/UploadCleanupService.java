package com.example.chatappback.service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import java.io.File;

@Component
public class UploadCleanupService {

    private static final String AUDIO_DIR_PATH = "uploads/audio";

    /**
     * Nettoie le dossier des fichiers audio à la fermeture de l'application.
     * Supprime tous les fichiers dans le répertoire spécifié.
     */
    @PreDestroy
    public void cleanupUploads() {
        File audioDir = new File(AUDIO_DIR_PATH);
        if (audioDir.exists() && audioDir.isDirectory()) {
            File[] files = audioDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    boolean deleted = file.delete();
                    if (!deleted) {
                        System.err.println(" Impossible de supprimer : " + file.getName());
                    } else {
                        System.out.println(" Fichier supprimé : " + file.getName());
                    }
                }
            }
        }
    }
    @PostConstruct
    public void logOnStartup() {
        System.out.println(" Surveillance du dossier audio : " + new File(AUDIO_DIR_PATH).getAbsolutePath());
    }

}
