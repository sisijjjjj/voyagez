package com.example.voyagez.Controller;

import com.example.voyagez.Entity.Booking;
import com.example.voyagez.Service.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/bookings")
@CrossOrigin(
        origins = "http://localhost:4200",
        allowedHeaders = "*",
        methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS},
        allowCredentials = "true",
        maxAge = 3600
)
public class AdminBookingController {

    private static final Logger logger = LoggerFactory.getLogger(AdminBookingController.class);

    @Autowired
    private BookingService bookingService;

    /**
     * Dashboard admin - Statistiques générales
     */
    @GetMapping("/dashboard")
    public ResponseEntity<?> getAdminDashboard() {
        try {
            logger.info("🟡 Admin - Retrieving dashboard statistics");

            Map<String, Object> dashboardStats = bookingService.getAdminDashboardStats();
            logger.info("✅ Admin - Dashboard statistics retrieved successfully");

            return ResponseEntity.ok(dashboardStats);

        } catch (Exception e) {
            logger.error("❌ Admin - Error retrieving dashboard statistics: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la récupération des statistiques du dashboard : " + e.getMessage());
        }
    }

    /**
     * Récupérer toutes les réservations avec pagination
     */
    @GetMapping
    public ResponseEntity<?> getAllBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        try {
            logger.info("🟡 Admin - Retrieving all bookings - page: {}, size: {}, status: {}", page, size, status);

            Map<String, Object> response = bookingService.getAllBookingsAdmin(
                    page, size, status, search, sortBy, sortDirection);
            logger.info("✅ Admin - Successfully retrieved bookings");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("❌ Admin - Error retrieving all bookings: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la récupération des réservations : " + e.getMessage());
        }
    }

    /**
     * Récupérer une réservation spécifique
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getBooking(@PathVariable Long id) {
        try {
            logger.info("🟡 Admin - Retrieving booking with ID: {}", id);

            if (id == null || id <= 0) {
                return ResponseEntity.badRequest()
                        .body("❌ ID de réservation invalide");
            }

            Booking booking = bookingService.getBookingByIdForAdmin(id);
            logger.info("✅ Admin - Booking found with ID: {}", id);

            return ResponseEntity.ok(booking);

        } catch (RuntimeException e) {
            logger.warn("⚠️ Admin - Booking not found with ID: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("❌ Réservation non trouvée avec l'id : " + id);
        } catch (Exception e) {
            logger.error("❌ Admin - Error retrieving booking with ID {}: ", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la récupération de la réservation : " + e.getMessage());
        }
    }

    /**
     * Mettre à jour une réservation en tant qu'admin
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateBooking(@PathVariable Long id, @RequestBody Booking bookingDetails) {
        try {
            logger.info("🟡 Admin - Updating booking with ID: {}", id);

            if (id == null || id <= 0) {
                return ResponseEntity.badRequest()
                        .body("❌ ID de réservation invalide");
            }

            Booking updatedBooking = bookingService.adminUpdateBooking(id, bookingDetails);
            logger.info("✅ Admin - Booking updated successfully with ID: {}", id);

            return ResponseEntity.ok("✅ Réservation mise à jour avec succès.\n" + updatedBooking);

        } catch (RuntimeException e) {
            logger.warn("⚠️ Admin - Booking not found for update with ID: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("❌ Réservation introuvable avec l'id : " + id);
        } catch (Exception e) {
            logger.error("❌ Admin - Error updating booking with ID {}: ", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la mise à jour de la réservation : " + e.getMessage());
        }
    }

    /**
     * Confirmer une réservation (admin)
     */
    @PutMapping("/{id}/confirm")
    public ResponseEntity<?> confirmBooking(@PathVariable Long id) {
        try {
            logger.info("🟡 Admin - Confirming booking with ID: {}", id);

            if (id == null || id <= 0) {
                return ResponseEntity.badRequest()
                        .body("❌ ID de réservation invalide");
            }

            Booking confirmedBooking = bookingService.adminConfirmBooking(id);
            logger.info("✅ Admin - Booking confirmed successfully with ID: {}", id);

            return ResponseEntity.ok("✅ Réservation confirmée avec succès.\n" + confirmedBooking);

        } catch (RuntimeException e) {
            logger.warn("⚠️ Admin - Booking not found for confirmation with ID: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("❌ Réservation introuvable avec l'id : " + id);
        } catch (Exception e) {
            logger.error("❌ Admin - Error confirming booking with ID {}: ", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la confirmation de la réservation : " + e.getMessage());
        }
    }

    /**
     * Annuler une réservation (admin)
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable Long id,
                                           @RequestParam(required = false) String adminNotes) {
        try {
            logger.info("🟡 Admin - Cancelling booking with ID: {}", id);

            if (id == null || id <= 0) {
                return ResponseEntity.badRequest()
                        .body("❌ ID de réservation invalide");
            }

            Booking canceledBooking = bookingService.adminCancelBooking(id, adminNotes);
            logger.info("✅ Admin - Booking cancelled successfully with ID: {}", id);

            return ResponseEntity.ok("✅ Réservation annulée avec succès.\n" + canceledBooking);

        } catch (RuntimeException e) {
            logger.warn("⚠️ Admin - Booking not found for cancellation with ID: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("❌ Réservation introuvable avec l'id : " + id);
        } catch (Exception e) {
            logger.error("❌ Admin - Error cancelling booking with ID {}: ", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de l'annulation de la réservation : " + e.getMessage());
        }
    }

    /**
     * Supprimer définitivement une réservation
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBooking(@PathVariable Long id) {
        try {
            logger.info("🟡 Admin - Deleting booking with ID: {}", id);

            if (id == null || id <= 0) {
                return ResponseEntity.badRequest()
                        .body("❌ ID de réservation invalide");
            }

            bookingService.adminDeleteBooking(id);
            logger.info("✅ Admin - Booking deleted successfully with ID: {}", id);

            return ResponseEntity.ok().body("{\"message\": \"✅ Réservation supprimée définitivement\"}");

        } catch (RuntimeException e) {
            logger.warn("⚠️ Admin - Booking not found for deletion with ID: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("❌ Réservation introuvable avec l'id : " + id);
        } catch (Exception e) {
            logger.error("❌ Admin - Error deleting booking with ID {}: ", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la suppression de la réservation : " + e.getMessage());
        }
    }

    /**
     * Recherche avancée des réservations
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchBookings(
            @RequestParam(required = false) String customerEmail,
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            logger.info("🟡 Admin - Searching bookings with filters");

            Map<String, Object> results = bookingService.searchBookingsAdmin(
                    customerEmail, customerName, destination, status, startDate, endDate, page, size);
            logger.info("✅ Admin - Search completed successfully");

            return ResponseEntity.ok(results);

        } catch (Exception e) {
            logger.error("❌ Admin - Error searching bookings: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la recherche des réservations : " + e.getMessage());
        }
    }

    /**
     * Récupérer les réservations aujourd'hui
     */
    @GetMapping("/today")
    public ResponseEntity<?> getTodayBookings() {
        try {
            logger.info("🟡 Admin - Retrieving today's bookings");

            List<Booking> todayBookings = bookingService.getTodayBookings();
            logger.info("✅ Admin - Found {} bookings for today", todayBookings.size());

            return ResponseEntity.ok(todayBookings);

        } catch (Exception e) {
            logger.error("❌ Admin - Error retrieving today's bookings: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la récupération des réservations du jour : " + e.getMessage());
        }
    }

    /**
     * Récupérer les réservations à venir (7 prochains jours)
     */
    @GetMapping("/upcoming")
    public ResponseEntity<?> getUpcomingBookings() {
        try {
            logger.info("🟡 Admin - Retrieving upcoming bookings");

            List<Booking> upcomingBookings = bookingService.getUpcomingBookingsAdmin();
            logger.info("✅ Admin - Found {} upcoming bookings", upcomingBookings.size());

            return ResponseEntity.ok(upcomingBookings);

        } catch (Exception e) {
            logger.error("❌ Admin - Error retrieving upcoming bookings: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la récupération des réservations à venir : " + e.getMessage());
        }
    }

    /**
     * Exporter les réservations
     */
    @GetMapping("/export")
    public ResponseEntity<?> exportBookings(
            @RequestParam(required = false) String format,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        try {
            logger.info("🟡 Admin - Exporting bookings - format: {}", format);

            // Ici vous pouvez implémenter l'export en CSV, Excel, etc.
            String exportData = bookingService.exportBookings(format, startDate, endDate);
            logger.info("✅ Admin - Bookings exported successfully");

            return ResponseEntity.ok(exportData);

        } catch (Exception e) {
            logger.error("❌ Admin - Error exporting bookings: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de l'export des réservations : " + e.getMessage());
        }
    }

    /**
     * Envoyer une notification manuelle
     */
    @PostMapping("/{id}/notify")
    public ResponseEntity<?> sendManualNotification(
            @PathVariable Long id,
            @RequestParam String message,
            @RequestParam String notificationType) {
        try {
            logger.info("🟡 Admin - Sending manual notification for booking ID: {}", id);

            if (id == null || id <= 0) {
                return ResponseEntity.badRequest()
                        .body("❌ ID de réservation invalide");
            }

            bookingService.sendAdminNotification(id, message, notificationType);
            logger.info("✅ Admin - Manual notification sent successfully for booking ID: {}", id);

            return ResponseEntity.ok("✅ Notification envoyée avec succès");

        } catch (RuntimeException e) {
            logger.warn("⚠️ Admin - Booking not found for notification with ID: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("❌ Réservation introuvable avec l'id : " + id);
        } catch (Exception e) {
            logger.error("❌ Admin - Error sending notification for booking ID {}: ", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de l'envoi de la notification : " + e.getMessage());
        }
    }
    // Ajoutez ces méthodes dans AdminBookingController.java

    /**
     * Récupérer tous les clients avec pagination
     */
    @GetMapping("/customers")
    public ResponseEntity<?> getAllCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String status) {
        try {
            logger.info("🟡 Admin - Retrieving all customers - page: {}, size: {}, name: {}", page, size, name);

            Map<String, Object> response = bookingService.getAllCustomersAdmin(page, size, name, email, status);
            logger.info("✅ Admin - Successfully retrieved customers");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("❌ Admin - Error retrieving all customers: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la récupération des clients : " + e.getMessage());
        }
    }

    /**
     * Récupérer les statistiques clients
     */
    @GetMapping("/customers/stats")
    public ResponseEntity<?> getCustomerStats() {
        try {
            logger.info("🟡 Admin - Retrieving customer statistics");

            Map<String, Object> customerStats = bookingService.getCustomerStats();
            logger.info("✅ Admin - Customer statistics retrieved successfully");

            return ResponseEntity.ok(customerStats);

        } catch (Exception e) {
            logger.error("❌ Admin - Error retrieving customer statistics: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erreur lors de la récupération des statistiques clients : " + e.getMessage());
        }
    }
}