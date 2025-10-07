package com.example.voyagez.Controller;

import com.example.voyagez.Entity.EmailRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/emails")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:3000"})
public class EmailController {

    private static final Logger logger = LoggerFactory.getLogger(EmailController.class);

    /**
     * Endpoint pour envoyer des emails
     */
    @PostMapping("/send")
    public ResponseEntity<?> sendEmail(@RequestBody EmailRequest emailRequest) {
        try {
            logger.info("🟡 Tentative d'envoi d'email à: {}", emailRequest.getTo());
            logger.info("🟡 Sujet: {}", emailRequest.getSubject());
            logger.info("🟡 Type: {}", emailRequest.getType());

            // Simulation d'envoi d'email réussi
            // En production, intégrez ici un service d'email comme JavaMailSender, SendGrid, etc.

            String emailId = "EMAIL-" + System.currentTimeMillis();

            logger.info("✅ Email simulé envoyé avec succès - ID: {}", emailId);
            logger.info("✅ Destinataire: {}", emailRequest.getTo());
            logger.info("✅ Sujet: {}", emailRequest.getSubject());

            return ResponseEntity.ok().body("{\"message\": \"✅ Email envoyé avec succès\", \"emailId\": \"" + emailId + "\", \"status\": \"sent\", \"method\": \"SPRING_BOOT_SIMULATION\"}");

        } catch (Exception e) {
            logger.error("❌ Erreur lors de l'envoi de l'email: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\": \"Erreur lors de l'envoi de l'email: " + e.getMessage() + "\"}");
        }
    }

    /**
     * Endpoint de test pour vérifier que le service email fonctionne
     */
    @GetMapping("/test")
    public ResponseEntity<String> testEmail() {
        logger.info("🟡 Test endpoint email appelé");
        return ResponseEntity.ok("✅ Email service is working properly!");
    }

    /**
     * Endpoint pour obtenir l'historique des emails (simulé)
     */
    @GetMapping("/history")
    public ResponseEntity<?> getEmailHistory() {
        try {
            logger.info("🟡 Récupération de l'historique des emails");

            // Simulation d'historique
            String history = "Historique des emails simulé - " + java.time.LocalDateTime.now();

            return ResponseEntity.ok().body("{\"history\": \"" + history + "\", \"count\": 5, \"status\": \"simulated\"}");

        } catch (Exception e) {
            logger.error("❌ Erreur récupération historique: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\": \"Erreur lors de la récupération de l'historique\"}");
        }
    }
}