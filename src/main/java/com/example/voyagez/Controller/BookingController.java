package com.example.voyagez.Controller;

import com.example.voyagez.Entity.Booking;
import com.example.voyagez.Service.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "http://localhost:4200")
public class BookingController {

    private static final Logger logger = LoggerFactory.getLogger(BookingController.class);

    @Autowired
    private BookingService bookingService;

    /**
     * Endpoint de test pour vérifier que le contrôleur fonctionne
     */
    @GetMapping("/test")
    public ResponseEntity<String> test() {
        logger.info("🟡 Test endpoint called");
        return ResponseEntity.ok("✅ Booking controller is working properly!");
    }

    /**
     * Récupérer toutes les réservations
     */
    @GetMapping
    public ResponseEntity<?> getAllBookings() {
        try {
            logger.info("🟡 Attempting to retrieve all bookings...");
            List<Booking> bookings = bookingService.getAllBookings();
            logger.info("✅ Successfully retrieved {} bookings", bookings.size());

            if (bookings.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                        .body("Aucune réservation trouvée.");
            }

            return ResponseEntity.ok(bookings);

        } catch (Exception e) {
            logger.error("❌ Error retrieving all bookings: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur serveur lors de la récupération des réservations : " +
                            e.getMessage() + ". Consultez les logs pour plus de détails.");
        }
    }

    /**
     * Récupérer une réservation par son ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getBooking(@PathVariable Long id) {
        try {
            logger.info("🟡 Retrieving booking with ID: {}", id);

            if (id == null || id <= 0) {
                return ResponseEntity.badRequest()
                        .body("❌ ID de réservation invalide : " + id);
            }

            Optional<Booking> booking = bookingService.getBookingById(id);

            if (booking.isPresent()) {
                logger.info("✅ Booking found with ID: {}", id);
                return ResponseEntity.ok(booking.get());
            } else {
                logger.warn("⚠️ Booking not found with ID: {}", id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("❌ Réservation non trouvée avec l'id : " + id);
            }

        } catch (Exception e) {
            logger.error("❌ Error retrieving booking with ID {}: ", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la récupération de la réservation : " + e.getMessage());
        }
    }

    /**
     * Créer une nouvelle réservation
     */
    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody Booking booking) {
        try {
            logger.info("🟡 Creating new booking for: {}", booking.getCustomerEmail());

            // Validation des champs obligatoires
            if (booking.getDestinationTitle() == null || booking.getDestinationTitle().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("❌ Le titre de la destination est obligatoire.");
            }
            if (booking.getStartDate() == null) {
                return ResponseEntity.badRequest().body("❌ La date de début est obligatoire.");
            }
            if (booking.getEndDate() == null) {
                return ResponseEntity.badRequest().body("❌ La date de fin est obligatoire.");
            }
            if (booking.getCustomerName() == null || booking.getCustomerName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("❌ Le nom du client est obligatoire.");
            }
            if (booking.getCustomerEmail() == null || booking.getCustomerEmail().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("❌ L'email du client est obligatoire.");
            }
            if (!isValidEmail(booking.getCustomerEmail())) {
                return ResponseEntity.badRequest().body("❌ Format d'email invalide.");
            }
            if (booking.getEndDate().isBefore(booking.getStartDate())) {
                return ResponseEntity.badRequest().body("❌ La date de fin ne peut pas être avant la date de début.");
            }
            if (booking.getStartDate().isBefore(java.time.LocalDate.now())) {
                return ResponseEntity.badRequest().body("❌ La date de début ne peut pas être dans le passé.");
            }

            Booking createdBooking = bookingService.createBooking(booking);
            logger.info("✅ Booking created successfully with ID: {}", createdBooking.getId());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("✅ Réservation créée avec succès et email de confirmation envoyé.\n" + createdBooking);

        } catch (IllegalArgumentException e) {
            logger.warn("⚠️ Validation error while creating booking: {}", e.getMessage());
            return ResponseEntity.badRequest().body("⚠️ Erreur de validation : " + e.getMessage());
        } catch (Exception e) {
            logger.error("❌ Error creating booking: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la création de la réservation : " + e.getMessage());
        }
    }

    /**
     * Créer une réservation avec ID utilisateur
     */
    @PostMapping("/user/{userId}")
    public ResponseEntity<?> createBookingWithUser(@PathVariable Long userId, @RequestBody Booking booking) {
        try {
            logger.info("🟡 Creating new booking for user ID: {}", userId);

            if (userId == null || userId <= 0) {
                return ResponseEntity.badRequest().body("❌ ID utilisateur invalide.");
            }

            // Validation des champs obligatoires
            if (booking.getDestinationTitle() == null || booking.getDestinationTitle().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("❌ Le titre de la destination est obligatoire.");
            }
            if (booking.getStartDate() == null) {
                return ResponseEntity.badRequest().body("❌ La date de début est obligatoire.");
            }
            if (booking.getEndDate() == null) {
                return ResponseEntity.badRequest().body("❌ La date de fin est obligatoire.");
            }
            if (booking.getEndDate().isBefore(booking.getStartDate())) {
                return ResponseEntity.badRequest().body("❌ La date de fin ne peut pas être avant la date de début.");
            }
            if (booking.getStartDate().isBefore(java.time.LocalDate.now())) {
                return ResponseEntity.badRequest().body("❌ La date de début ne peut pas être dans le passé.");
            }

            Booking createdBooking = bookingService.createBookingWithUserId(booking, userId);
            logger.info("✅ Booking created successfully with ID: {} for user ID: {}", createdBooking.getId(), userId);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("✅ Réservation créée avec succès et email de confirmation envoyé.\n" + createdBooking);

        } catch (IllegalArgumentException e) {
            logger.warn("⚠️ Validation error while creating booking: {}", e.getMessage());
            return ResponseEntity.badRequest().body("⚠️ Erreur de validation : " + e.getMessage());
        } catch (RuntimeException e) {
            logger.warn("⚠️ User not found while creating booking: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("❌ " + e.getMessage());
        } catch (Exception e) {
            logger.error("❌ Error creating booking: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la création de la réservation : " + e.getMessage());
        }
    }

    /**
     * Mettre à jour une réservation existante
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateBooking(@PathVariable Long id, @RequestBody Booking bookingDetails) {
        try {
            logger.info("🟡 Updating booking with ID: {}", id);

            if (id == null || id <= 0) {
                return ResponseEntity.badRequest()
                        .body("❌ ID de réservation invalide : " + id);
            }

            // Vérifier que l'ID dans le path correspond à l'ID dans le body si présent
            if (bookingDetails.getId() != null && !bookingDetails.getId().equals(id)) {
                return ResponseEntity.badRequest()
                        .body("❌ Incohérence entre l'ID dans l'URL et l'ID dans le corps de la requête.");
            }

            Booking updatedBooking = bookingService.updateBooking(id, bookingDetails);
            logger.info("✅ Booking updated successfully with ID: {}", id);

            return ResponseEntity.ok("✅ Réservation mise à jour avec succès.\n" + updatedBooking);

        } catch (IllegalArgumentException e) {
            logger.warn("⚠️ Validation error while updating booking: {}", e.getMessage());
            return ResponseEntity.badRequest().body("⚠️ Erreur de validation : " + e.getMessage());
        } catch (RuntimeException e) {
            logger.warn("⚠️ Booking not found for update with ID: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("❌ Réservation introuvable avec l'id : " + id);
        } catch (Exception e) {
            logger.error("❌ Error updating booking with ID {}: ", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la mise à jour de la réservation : " + e.getMessage());
        }
    }

    /**
     * Récupérer les réservations d'un utilisateur par email
     */
    @GetMapping("/user/{email}")
    public ResponseEntity<?> getUserBookings(@PathVariable String email) {
        try {
            logger.info("🟡 Retrieving bookings for user: {}", email);

            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("❌ L'email est obligatoire.");
            }

            if (!isValidEmail(email)) {
                return ResponseEntity.badRequest()
                        .body("❌ Format d'email invalide.");
            }

            List<Booking> bookings = bookingService.getUserBookings(email);
            logger.info("✅ Found {} bookings for user: {}", bookings.size(), email);

            if (bookings.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                        .body("Aucune réservation trouvée pour l'email : " + email);
            }

            return ResponseEntity.ok(bookings);

        } catch (Exception e) {
            logger.error("❌ Error retrieving bookings for user {}: ", email, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la récupération des réservations de l'utilisateur : " + e.getMessage());
        }
    }

    /**
     * Récupérer les réservations d'un utilisateur par ID
     */
    @GetMapping("/user/id/{userId}")
    public ResponseEntity<?> getUserBookingsById(@PathVariable Long userId) {
        try {
            logger.info("🟡 Retrieving bookings for user ID: {}", userId);

            if (userId == null || userId <= 0) {
                return ResponseEntity.badRequest()
                        .body("❌ L'ID utilisateur est invalide.");
            }

            List<Booking> bookings = bookingService.getBookingsByUserId(userId);
            logger.info("✅ Found {} bookings for user ID: {}", bookings.size(), userId);

            if (bookings.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                        .body("Aucune réservation trouvée pour l'utilisateur ID : " + userId);
            }

            return ResponseEntity.ok(bookings);

        } catch (Exception e) {
            logger.error("❌ Error retrieving bookings for user ID {}: ", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la récupération des réservations de l'utilisateur : " + e.getMessage());
        }
    }

    /**
     * Confirmer une réservation
     */
    @PutMapping("/{id}/confirm")
    public ResponseEntity<?> confirmBooking(@PathVariable Long id) {
        try {
            logger.info("🟡 Confirming booking with ID: {}", id);

            if (id == null || id <= 0) {
                return ResponseEntity.badRequest()
                        .body("❌ ID de réservation invalide : " + id);
            }

            Booking confirmedBooking = bookingService.confirmBooking(id);
            logger.info("✅ Booking confirmed successfully with ID: {}", id);

            return ResponseEntity.ok("✅ Réservation confirmée et email de confirmation envoyé.\n" + confirmedBooking);

        } catch (RuntimeException e) {
            logger.warn("⚠️ Booking not found for confirmation with ID: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("❌ Réservation introuvable avec l'id : " + id);
        } catch (Exception e) {
            logger.error("❌ Error confirming booking with ID {}: ", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la confirmation de la réservation : " + e.getMessage());
        }
    }

    /**
     * Annuler une réservation
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable Long id) {
        try {
            logger.info("🟡 Cancelling booking with ID: {}", id);

            if (id == null || id <= 0) {
                return ResponseEntity.badRequest()
                        .body("❌ ID de réservation invalide : " + id);
            }

            Booking canceledBooking = bookingService.cancelBooking(id);
            logger.info("✅ Booking cancelled successfully with ID: {}", id);

            return ResponseEntity.ok("✅ Réservation annulée et email envoyé.\n" + canceledBooking);

        } catch (RuntimeException e) {
            logger.warn("⚠️ Booking not found for cancellation with ID: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("❌ Réservation introuvable avec l'id : " + id);
        } catch (Exception e) {
            logger.error("❌ Error cancelling booking with ID {}: ", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de l'annulation de la réservation : " + e.getMessage());
        }
    }

    /**
     * Envoyer un email de confirmation manuellement
     */
    @PostMapping("/{id}/send-confirmation-email")
    public ResponseEntity<?> sendConfirmationEmail(@PathVariable Long id) {
        try {
            logger.info("🟡 Sending confirmation email for booking ID: {}", id);

            if (id == null || id <= 0) {
                return ResponseEntity.badRequest()
                        .body("❌ ID de réservation invalide : " + id);
            }

            bookingService.sendConfirmationEmail(id);
            logger.info("✅ Confirmation email sent successfully for booking ID: {}", id);

            return ResponseEntity.ok("✅ Email de confirmation envoyé avec succès pour la réservation ID: " + id);

        } catch (RuntimeException e) {
            logger.warn("⚠️ Booking not found for sending confirmation email with ID: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("❌ Réservation introuvable avec l'id : " + id);
        } catch (Exception e) {
            logger.error("❌ Error sending confirmation email for booking ID {}: ", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de l'envoi de l'email de confirmation : " + e.getMessage());
        }
    }

    /**
     * Renvoyer l'email de confirmation
     */
    @PostMapping("/{id}/resend-confirmation-email")
    public ResponseEntity<?> resendConfirmationEmail(@PathVariable Long id) {
        try {
            logger.info("🟡 Resending confirmation email for booking ID: {}", id);

            if (id == null || id <= 0) {
                return ResponseEntity.badRequest()
                        .body("❌ ID de réservation invalide : " + id);
            }

            bookingService.sendConfirmationEmail(id);
            logger.info("✅ Confirmation email resent successfully for booking ID: {}", id);

            return ResponseEntity.ok("✅ Email de confirmation renvoyé avec succès pour la réservation ID: " + id);

        } catch (RuntimeException e) {
            logger.warn("⚠️ Booking not found for resending confirmation email with ID: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("❌ Réservation introuvable avec l'id : " + id);
        } catch (Exception e) {
            logger.error("❌ Error resending confirmation email for booking ID {}: ", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors du renvoi de l'email de confirmation : " + e.getMessage());
        }
    }

    /**
     * Récupérer les réservations par statut
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<?> getBookingsByStatus(@PathVariable String status) {
        try {
            logger.info("🟡 Retrieving bookings with status: {}", status);

            if (status == null || status.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("❌ Le statut est obligatoire.");
            }

            List<Booking> bookings = bookingService.getBookingsByStatus(status);
            logger.info("✅ Found {} bookings with status: {}", bookings.size(), status);

            if (bookings.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                        .body("Aucune réservation trouvée avec le statut : " + status);
            }

            return ResponseEntity.ok(bookings);

        } catch (Exception e) {
            logger.error("❌ Error retrieving bookings with status {}: ", status, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la récupération des réservations par statut : " + e.getMessage());
        }
    }

    /**
     * Récupérer les réservations à venir
     */
    @GetMapping("/upcoming")
    public ResponseEntity<?> getUpcomingBookings() {
        try {
            logger.info("🟡 Retrieving upcoming bookings");
            List<Booking> bookings = bookingService.getUpcomingBookings();
            logger.info("✅ Found {} upcoming bookings", bookings.size());

            if (bookings.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                        .body("Aucune réservation à venir trouvée.");
            }

            return ResponseEntity.ok(bookings);

        } catch (Exception e) {
            logger.error("❌ Error retrieving upcoming bookings: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la récupération des réservations à venir : " + e.getMessage());
        }
    }

    /**
     * Récupérer les réservations passées
     */
    @GetMapping("/past")
    public ResponseEntity<?> getPastBookings() {
        try {
            logger.info("🟡 Retrieving past bookings");
            List<Booking> bookings = bookingService.getPastBookings();
            logger.info("✅ Found {} past bookings", bookings.size());

            if (bookings.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                        .body("Aucune réservation passée trouvée.");
            }

            return ResponseEntity.ok(bookings);

        } catch (Exception e) {
            logger.error("❌ Error retrieving past bookings: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la récupération des réservations passées : " + e.getMessage());
        }
    }

    /**
     * Supprimer une réservation
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBooking(@PathVariable Long id) {
        try {
            logger.info("🟡 Deleting booking with ID: {}", id);

            if (id == null || id <= 0) {
                return ResponseEntity.badRequest()
                        .body("❌ ID de réservation invalide : " + id);
            }

            bookingService.deleteBooking(id);
            logger.info("✅ Booking deleted successfully with ID: {}", id);

            return ResponseEntity.ok().body("{\"message\": \"✅ Réservation supprimée avec succès\"}");

        } catch (RuntimeException e) {
            logger.warn("⚠️ Booking not found for deletion with ID: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("❌ Réservation introuvable avec l'id : " + id);
        } catch (Exception e) {
            logger.error("❌ Error deleting booking with ID {}: ", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la suppression de la réservation : " + e.getMessage());
        }
    }

    /**
     * Créer des réservations de test
     */
    @PostMapping("/test-data/{userId}")
    public ResponseEntity<?> createTestBookings(@PathVariable Long userId) {
        try {
            logger.info("🟡 Creating test bookings for user ID: {}", userId);

            if (userId == null || userId <= 0) {
                return ResponseEntity.badRequest()
                        .body("❌ ID utilisateur invalide : " + userId);
            }

            bookingService.createTestBookings(userId);
            logger.info("✅ Test bookings created successfully for user ID: {}", userId);

            return ResponseEntity.ok("✅ Réservations de test créées avec succès pour l'utilisateur ID: " + userId);

        } catch (RuntimeException e) {
            logger.warn("⚠️ User not found for test data creation with ID: {}", userId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("❌ Utilisateur introuvable avec l'id : " + userId);
        } catch (Exception e) {
            logger.error("❌ Error creating test bookings for user ID {}: ", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la création des réservations de test : " + e.getMessage());
        }
    }

    /**
     * Endpoint pour vérifier la santé du service
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        logger.info("🟡 Health check endpoint called");
        return ResponseEntity.ok("✅ Booking service is healthy and running at: " + java.time.LocalDateTime.now());
    }

    /**
     * Méthode utilitaire pour valider le format d'email
     */
    private boolean isValidEmail(String email) {
        if (email == null) return false;
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }
}