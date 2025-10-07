package com.example.voyagez.Service;

import com.example.voyagez.Entity.Booking;
import com.example.voyagez.Entity.User;
import com.example.voyagez.Repository.BookingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@Transactional
public class BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private EmailService emailService;

    // ==================== MÉTHODES ADMIN ====================

    /**
     * Dashboard admin - Statistiques générales
     */
    public Map<String, Object> getAdminDashboardStats() {
        try {
            logger.info("📊 Generating admin dashboard statistics");

            Long totalBookings = bookingRepository.count();
            Long pendingBookings = bookingRepository.countByStatus("PENDING");
            Long confirmedBookings = bookingRepository.countByStatus("CONFIRMED");
            Long cancelledBookings = bookingRepository.countByStatus("CANCELLED");
            Long completedBookings = bookingRepository.countByStatus("COMPLETED");

            Double totalRevenue = bookingRepository.getTotalRevenue();
            if (totalRevenue == null) totalRevenue = 0.0;

            List<Booking> todayBookings = bookingRepository.findByStartDate(LocalDate.now());
            List<Booking> upcomingBookings = bookingRepository.findByStartDateAfter(LocalDate.now());

            Map<String, Object> stats = new HashMap<>();
            stats.put("totalBookings", totalBookings);
            stats.put("pendingBookings", pendingBookings);
            stats.put("confirmedBookings", confirmedBookings);
            stats.put("cancelledBookings", cancelledBookings);
            stats.put("completedBookings", completedBookings);
            stats.put("totalRevenue", totalRevenue);
            stats.put("todayBookingsCount", todayBookings.size());
            stats.put("upcomingBookingsCount", upcomingBookings.size());
            stats.put("recentBookings", getRecentBookings(5));

            logger.info("✅ Admin dashboard statistics generated successfully");
            return stats;

        } catch (Exception e) {
            logger.error("❌ Error generating admin dashboard statistics: ", e);
            throw new RuntimeException("Erreur lors de la génération des statistiques du dashboard", e);
        }
    }

    /**
     * Récupérer toutes les réservations avec pagination (Admin)
     */
    public Map<String, Object> getAllBookingsAdmin(int page, int size, String status, String search, String sortBy, String sortDirection) {
        try {
            logger.info("🔍 Admin - Retrieving all bookings with pagination");

            Sort.Direction direction = sortDirection.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
            Sort sort = Sort.by(direction, sortBy != null ? sortBy : "bookingDate");
            Pageable pageable = PageRequest.of(page, size, sort);

            Page<Booking> bookingsPage;

            if (status != null && !status.isEmpty()) {
                bookingsPage = bookingRepository.findByStatus(status, pageable);
            } else if (search != null && !search.isEmpty()) {
                bookingsPage = bookingRepository.searchBookings(search, pageable);
            } else {
                bookingsPage = bookingRepository.findAll(pageable);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("bookings", bookingsPage.getContent());
            response.put("currentPage", bookingsPage.getNumber());
            response.put("totalItems", bookingsPage.getTotalElements());
            response.put("totalPages", bookingsPage.getTotalPages());

            logger.info("✅ Admin - Successfully retrieved {} bookings", bookingsPage.getNumberOfElements());
            return response;

        } catch (Exception e) {
            logger.error("❌ Admin - Error retrieving bookings with pagination: ", e);
            throw new RuntimeException("Erreur lors de la récupération des réservations", e);
        }
    }

    /**
     * Récupérer une réservation spécifique (Admin)
     */
    public Booking getBookingByIdForAdmin(Long id) {
        logger.info("🔍 Admin - Retrieving booking with ID: {}", id);

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID de réservation invalide");
        }

        return bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée avec l'ID: " + id));
    }

    /**
     * Mettre à jour une réservation en tant qu'admin
     */
    public Booking adminUpdateBooking(Long id, Booking bookingDetails) {
        logger.info("🟡 Admin - Updating booking with ID: {}", id);

        Booking booking = getBookingByIdForAdmin(id);

        // Mise à jour complète avec validation admin
        if (bookingDetails.getDestinationId() != null) {
            booking.setDestinationId(bookingDetails.getDestinationId());
        }
        if (bookingDetails.getDestinationTitle() != null) {
            booking.setDestinationTitle(bookingDetails.getDestinationTitle());
        }
        if (bookingDetails.getTravelers() != null) {
            booking.setTravelers(bookingDetails.getTravelers());
        }
        if (bookingDetails.getRooms() != null) {
            booking.setRooms(bookingDetails.getRooms());
        }
        if (bookingDetails.getGuests() != null) {
            booking.setGuests(bookingDetails.getGuests());
        }
        if (bookingDetails.getStartDate() != null) {
            booking.setStartDate(bookingDetails.getStartDate());
        }
        if (bookingDetails.getEndDate() != null) {
            booking.setEndDate(bookingDetails.getEndDate());
        }
        if (bookingDetails.getTotalPrice() != null) {
            booking.setTotalPrice(bookingDetails.getTotalPrice());
        }
        if (bookingDetails.getStatus() != null) {
            booking.setStatus(bookingDetails.getStatus());
        }
        if (bookingDetails.getSpecialRequests() != null) {
            booking.setSpecialRequests(bookingDetails.getSpecialRequests());
        }
        if (bookingDetails.getCustomerName() != null) {
            booking.setCustomerName(bookingDetails.getCustomerName());
        }
        if (bookingDetails.getCustomerEmail() != null) {
            booking.setCustomerEmail(bookingDetails.getCustomerEmail());
        }
        if (bookingDetails.getCustomerPhone() != null) {
            booking.setCustomerPhone(bookingDetails.getCustomerPhone());
        }
        if (bookingDetails.getCustomerAddress() != null) {
            booking.setCustomerAddress(bookingDetails.getCustomerAddress());
        }
        if (bookingDetails.getCustomerCity() != null) {
            booking.setCustomerCity(bookingDetails.getCustomerCity());
        }
        if (bookingDetails.getCustomerCountry() != null) {
            booking.setCustomerCountry(bookingDetails.getCustomerCountry());
        }
        if (bookingDetails.getUserId() != null) {
            booking.setUserId(bookingDetails.getUserId());
        }

        Booking updatedBooking = bookingRepository.save(booking);
        logger.info("✅ Admin - Booking updated successfully with ID: {}", id);

        return updatedBooking;
    }

    /**
     * Confirmer une réservation (admin)
     */
    public Booking adminConfirmBooking(Long id) {
        logger.info("🟡 Admin - Confirming booking with ID: {}", id);

        Booking booking = getBookingByIdForAdmin(id);
        booking.setStatus("CONFIRMED");

        Booking confirmedBooking = bookingRepository.save(booking);
        logger.info("✅ Admin - Booking confirmed successfully with ID: {}", id);

        // Envoyer email de confirmation
        try {
            sendConfirmationEmail(id);
            logger.info("✅ Confirmation email sent for booking ID: {}", id);
        } catch (Exception e) {
            logger.error("❌ Failed to send confirmation email for booking ID {}: {}", id, e.getMessage());
        }

        return confirmedBooking;
    }

    /**
     * Annuler une réservation (admin)
     */
    public Booking adminCancelBooking(Long id, String adminNotes) {
        logger.info("🟡 Admin - Cancelling booking with ID: {}", id);

        Booking booking = getBookingByIdForAdmin(id);
        booking.setStatus("CANCELLED");

        if (adminNotes != null && !adminNotes.trim().isEmpty()) {
            String currentNotes = booking.getSpecialRequests() != null ? booking.getSpecialRequests() + "\n" : "";
            booking.setSpecialRequests(currentNotes + "[ADMIN] " + adminNotes);
        }

        Booking cancelledBooking = bookingRepository.save(booking);
        logger.info("✅ Admin - Booking cancelled successfully with ID: {}", id);

        // Envoyer email d'annulation
        try {
            sendCancellationEmail(id);
            logger.info("✅ Cancellation email sent for booking ID: {}", id);
        } catch (Exception e) {
            logger.error("❌ Failed to send cancellation email for booking ID {}: {}", id, e.getMessage());
        }

        return cancelledBooking;
    }

    /**
     * Supprimer définitivement une réservation (admin)
     */
    public void adminDeleteBooking(Long id) {
        logger.info("🟡 Admin - Deleting booking with ID: {}", id);

        Booking booking = getBookingByIdForAdmin(id);
        bookingRepository.delete(booking);

        logger.info("✅ Admin - Booking deleted successfully with ID: {}", id);
    }

    /**
     * Recherche avancée des réservations (admin)
     */
    public Map<String, Object> searchBookingsAdmin(String customerEmail, String customerName,
                                                   String destination, String status,
                                                   LocalDate startDate, LocalDate endDate,
                                                   int page, int size) {
        try {
            logger.info("🔍 Admin - Searching bookings with filters");

            Pageable pageable = PageRequest.of(page, size);
            Page<Booking> bookingsPage;

            // Implémentation de la recherche avec tous les filtres
            if (customerEmail != null && !customerEmail.isEmpty()) {
                bookingsPage = bookingRepository.findByCustomerEmailContainingIgnoreCase(customerEmail, pageable);
            } else if (customerName != null && !customerName.isEmpty()) {
                bookingsPage = bookingRepository.findByCustomerNameContainingIgnoreCase(customerName, pageable);
            } else if (destination != null && !destination.isEmpty()) {
                bookingsPage = bookingRepository.findByDestinationTitleContainingIgnoreCase(destination, pageable);
            } else if (status != null && !status.isEmpty()) {
                bookingsPage = bookingRepository.findByStatus(status, pageable);
            } else if (startDate != null && endDate != null) {
                bookingsPage = bookingRepository.findByStartDateBetween(startDate, endDate, pageable);
            } else {
                bookingsPage = bookingRepository.findAll(pageable);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("bookings", bookingsPage.getContent());
            response.put("currentPage", bookingsPage.getNumber());
            response.put("totalItems", bookingsPage.getTotalElements());
            response.put("totalPages", bookingsPage.getTotalPages());

            logger.info("✅ Admin - Search completed with {} results", bookingsPage.getNumberOfElements());
            return response;

        } catch (Exception e) {
            logger.error("❌ Admin - Error searching bookings: ", e);
            throw new RuntimeException("Erreur lors de la recherche des réservations", e);
        }
    }

    /**
     * Récupérer les réservations d'aujourd'hui
     */
    public List<Booking> getTodayBookings() {
        logger.info("🔍 Retrieving today's bookings");
        return bookingRepository.findByStartDate(LocalDate.now());
    }

    /**
     * Récupérer les réservations à venir (7 prochains jours)
     */
    public List<Booking> getUpcomingBookingsAdmin() {
        logger.info("🔍 Admin - Retrieving upcoming bookings (next 7 days)");
        LocalDate nextWeek = LocalDate.now().plusDays(7);
        return bookingRepository.findByStartDateBetween(LocalDate.now(), nextWeek);
    }

    /**
     * Exporter les réservations
     */
    public String exportBookings(String format, LocalDate startDate, LocalDate endDate) {
        try {
            logger.info("📤 Admin - Exporting bookings in format: {}", format);

            List<Booking> bookings;
            if (startDate != null && endDate != null) {
                bookings = bookingRepository.findByBookingDateBetween(startDate, endDate);
            } else {
                bookings = bookingRepository.findAll();
            }

            // Implémentation basique de l'export CSV
            if ("csv".equalsIgnoreCase(format)) {
                return exportToCsv(bookings);
            } else if ("excel".equalsIgnoreCase(format)) {
                return exportToExcel(bookings);
            } else {
                // Format par défaut: CSV
                return exportToCsv(bookings);
            }

        } catch (Exception e) {
            logger.error("❌ Admin - Error exporting bookings: ", e);
            throw new RuntimeException("Erreur lors de l'export des réservations", e);
        }
    }

    /**
     * Envoyer une notification manuelle (admin)
     */
    public void sendAdminNotification(Long id, String message, String notificationType) {
        logger.info("📧 Admin - Sending {} notification for booking ID: {}", notificationType, id);

        Booking booking = getBookingByIdForAdmin(id);

        String subject = "Notification Voyagez - " + notificationType.toUpperCase();
        String emailContent = buildAdminNotificationContent(booking, message, notificationType);

        emailService.sendBookingConfirmation(booking.getCustomerEmail(), subject, emailContent);
        logger.info("✅ Admin - Notification sent successfully to: {}", booking.getCustomerEmail());
    }

    // ==================== MÉTHODES STANDARD ====================

    /**
     * Récupérer toutes les réservations
     */
    public List<Booking> getAllBookings() {
        logger.info("🔍 Retrieving all bookings from database");
        return bookingRepository.findAll();
    }

    /**
     * Récupérer les réservations d'un utilisateur par ID
     */
    public List<Booking> getBookingsByUserId(Long userId) {
        logger.info("🔍 Retrieving bookings for user ID: {}", userId);
        return bookingRepository.findByUserId(userId);
    }

    /**
     * Récupérer les réservations d'un utilisateur par email
     */
    public List<Booking> getUserBookings(String email) {
        logger.info("🔍 Retrieving bookings for user email: {}", email);
        return bookingRepository.findByCustomerEmail(email);
    }

    /**
     * Récupérer une réservation par ID
     */
    public Optional<Booking> getBookingById(Long id) {
        logger.info("🔍 Retrieving booking with ID: {}", id);
        return bookingRepository.findById(id);
    }

    /**
     * Créer une nouvelle réservation
     */
    public Booking createBooking(Booking booking) {
        logger.info("🟡 Creating new booking for: {}", booking.getCustomerEmail());

        // Validation des dates
        if (booking.getStartDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La date de début ne peut pas être dans le passé");
        }
        if (booking.getEndDate().isBefore(booking.getStartDate())) {
            throw new IllegalArgumentException("La date de fin doit être après la date de début");
        }

        // Validation du prix
        if (booking.getTotalPrice() != null && booking.getTotalPrice() <= 0) {
            throw new IllegalArgumentException("Le prix total doit être supérieur à 0");
        }

        // Validation des champs obligatoires
        if (booking.getCustomerName() == null || booking.getCustomerName().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du client est obligatoire");
        }
        if (booking.getCustomerEmail() == null || booking.getCustomerEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("L'email du client est obligatoire");
        }
        if (booking.getDestinationTitle() == null || booking.getDestinationTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Le titre de la destination est obligatoire");
        }

        // Définir la date de réservation si non renseignée
        if (booking.getBookingDate() == null) {
            booking.setBookingDate(LocalDate.now());
        }

        // Définir des valeurs par défaut si non renseignées
        if (booking.getTravelers() == null) {
            booking.setTravelers(1);
        }
        if (booking.getRooms() == null) {
            booking.setRooms(1);
        }
        if (booking.getGuests() == null) {
            booking.setGuests(1);
        }
        if (booking.getStatus() == null) {
            booking.setStatus("CONFIRMED");
        }

        Booking savedBooking = bookingRepository.save(booking);
        logger.info("✅ Booking created successfully with ID: {}", savedBooking.getId());

        // Envoyer l'email de confirmation
        try {
            sendConfirmationEmail(savedBooking.getId());
            logger.info("✅ Confirmation email sent for booking ID: {}", savedBooking.getId());
        } catch (Exception e) {
            logger.error("❌ Failed to send confirmation email for booking ID {}: {}", savedBooking.getId(), e.getMessage());
            // Ne pas lever l'exception pour ne pas interrompre le processus de réservation
        }

        return savedBooking;
    }

    /**
     * Créer une réservation avec user ID
     */
    public Booking createBookingWithUserId(Booking booking, Long userId) {
        logger.info("🟡 Creating booking with user ID: {}", userId);

        // Vérifier que l'utilisateur existe
        User user = userService.getUserById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + userId));

        // Définir l'ID utilisateur dans la réservation
        booking.setUserId(userId);

        // Si les informations client ne sont pas renseignées, utiliser celles de l'utilisateur
        if (booking.getCustomerName() == null || booking.getCustomerName().trim().isEmpty()) {
            booking.setCustomerName(user.getFirstName() + " " + user.getLastName());
        }
        if (booking.getCustomerEmail() == null || booking.getCustomerEmail().trim().isEmpty()) {
            booking.setCustomerEmail(user.getEmail());
        }

        return createBooking(booking);
    }

    /**
     * Mettre à jour une réservation
     */
    public Booking updateBooking(Long id, Booking bookingDetails) {
        logger.info("🟡 Updating booking with ID: {}", id);

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée avec l'ID: " + id));

        // Mettre à jour les champs
        if (bookingDetails.getDestinationId() != null) {
            booking.setDestinationId(bookingDetails.getDestinationId());
        }
        if (bookingDetails.getDestinationTitle() != null) {
            booking.setDestinationTitle(bookingDetails.getDestinationTitle());
        }
        if (bookingDetails.getTravelers() != null) {
            booking.setTravelers(bookingDetails.getTravelers());
        }
        if (bookingDetails.getRooms() != null) {
            booking.setRooms(bookingDetails.getRooms());
        }
        if (bookingDetails.getGuests() != null) {
            booking.setGuests(bookingDetails.getGuests());
        }
        if (bookingDetails.getStartDate() != null) {
            booking.setStartDate(bookingDetails.getStartDate());
        }
        if (bookingDetails.getEndDate() != null) {
            booking.setEndDate(bookingDetails.getEndDate());
        }
        if (bookingDetails.getTotalPrice() != null) {
            booking.setTotalPrice(bookingDetails.getTotalPrice());
        }
        if (bookingDetails.getStatus() != null) {
            booking.setStatus(bookingDetails.getStatus());
        }
        if (bookingDetails.getSpecialRequests() != null) {
            booking.setSpecialRequests(bookingDetails.getSpecialRequests());
        }
        if (bookingDetails.getCustomerName() != null) {
            booking.setCustomerName(bookingDetails.getCustomerName());
        }
        if (bookingDetails.getCustomerEmail() != null) {
            booking.setCustomerEmail(bookingDetails.getCustomerEmail());
        }
        if (bookingDetails.getCustomerPhone() != null) {
            booking.setCustomerPhone(bookingDetails.getCustomerPhone());
        }
        if (bookingDetails.getCustomerAddress() != null) {
            booking.setCustomerAddress(bookingDetails.getCustomerAddress());
        }
        if (bookingDetails.getCustomerCity() != null) {
            booking.setCustomerCity(bookingDetails.getCustomerCity());
        }
        if (bookingDetails.getCustomerCountry() != null) {
            booking.setCustomerCountry(bookingDetails.getCustomerCountry());
        }
        if (bookingDetails.getUserId() != null) {
            booking.setUserId(bookingDetails.getUserId());
        }

        // Validation des dates après mise à jour
        if (booking.getStartDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La date de début ne peut pas être dans le passé");
        }
        if (booking.getEndDate().isBefore(booking.getStartDate())) {
            throw new IllegalArgumentException("La date de fin doit être après la date de début");
        }

        Booking updatedBooking = bookingRepository.save(booking);
        logger.info("✅ Booking updated successfully with ID: {}", id);

        return updatedBooking;
    }

    /**
     * Annuler une réservation
     */
    public Booking cancelBooking(Long id) {
        logger.info("🟡 Cancelling booking with ID: {}", id);

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée avec l'ID: " + id));

        // Vérifier si la réservation peut être annulée
        if ("CANCELLED".equals(booking.getStatus())) {
            throw new RuntimeException("La réservation est déjà annulée");
        }
        if ("COMPLETED".equals(booking.getStatus())) {
            throw new RuntimeException("Impossible d'annuler une réservation terminée");
        }

        // Annuler la réservation
        booking.setStatus("CANCELLED");
        Booking cancelledBooking = bookingRepository.save(booking);
        logger.info("✅ Booking cancelled successfully with ID: {}", id);

        // Envoyer email d'annulation
        try {
            sendCancellationEmail(id);
            logger.info("✅ Cancellation email sent for booking ID: {}", id);
        } catch (Exception e) {
            logger.error("❌ Failed to send cancellation email for booking ID {}: {}", id, e.getMessage());
        }

        return cancelledBooking;
    }

    /**
     * Confirmer une réservation
     */
    public Booking confirmBooking(Long id) {
        logger.info("🟡 Confirming booking with ID: {}", id);

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée avec l'ID: " + id));

        booking.setStatus("CONFIRMED");
        Booking confirmedBooking = bookingRepository.save(booking);
        logger.info("✅ Booking confirmed successfully with ID: {}", id);

        // Envoyer email de confirmation
        try {
            sendConfirmationEmail(id);
            logger.info("✅ Confirmation email sent for booking ID: {}", id);
        } catch (Exception e) {
            logger.error("❌ Failed to send confirmation email for booking ID {}: {}", id, e.getMessage());
        }

        return confirmedBooking;
    }

    /**
     * Changer le statut d'une réservation
     */
    public Booking updateBookingStatus(Long id, String status) {
        logger.info("🟡 Updating booking status to {} for ID: {}", status, id);

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée avec l'ID: " + id));

        // Validation du statut
        List<String> validStatuses = List.of("PENDING", "CONFIRMED", "CANCELLED", "COMPLETED");
        if (!validStatuses.contains(status)) {
            throw new IllegalArgumentException("Statut invalide: " + status);
        }

        booking.setStatus(status);
        return bookingRepository.save(booking);
    }

    /**
     * Récupérer les réservations par statut
     */
    public List<Booking> getBookingsByStatus(String status) {
        logger.info("🔍 Retrieving bookings with status: {}", status);
        return bookingRepository.findByStatus(status);
    }

    /**
     * Compter les réservations d'un utilisateur
     */
    public Long countUserBookings(Long userId) {
        logger.info("🔍 Counting bookings for user ID: {}", userId);
        return bookingRepository.countByUserId(userId);
    }

    /**
     * Envoyer un email de confirmation
     */
    public void sendConfirmationEmail(Long id) {
        logger.info("📧 Sending confirmation email for booking ID: {}", id);

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée avec l'ID: " + id));

        String subject = "✅ Confirmation de votre réservation - Voyagez";
        String text = buildConfirmationEmailContent(booking);

        emailService.sendBookingConfirmation(booking.getCustomerEmail(), subject, text);
        logger.info("✅ Confirmation email sent successfully to: {}", booking.getCustomerEmail());
    }

    /**
     * Envoyer un email d'annulation
     */
    public void sendCancellationEmail(Long id) {
        logger.info("📧 Sending cancellation email for booking ID: {}", id);

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée avec l'ID: " + id));

        String subject = "❌ Annulation de votre réservation - Voyagez";
        String text = buildCancellationEmailContent(booking);

        emailService.sendBookingConfirmation(booking.getCustomerEmail(), subject, text);
        logger.info("✅ Cancellation email sent successfully to: {}", booking.getCustomerEmail());
    }

    /**
     * Vérifier si l'utilisateur a déjà réservé cette destination
     */
    public boolean hasUserBookedDestination(Long userId, Long destinationId) {
        return bookingRepository.existsByUserIdAndDestinationId(userId, destinationId);
    }

    /**
     * Récupérer les réservations à venir
     */
    public List<Booking> getUpcomingBookings() {
        logger.info("🔍 Retrieving upcoming bookings");
        return bookingRepository.findByStartDateAfter(LocalDate.now());
    }

    /**
     * Récupérer les réservations passées
     */
    public List<Booking> getPastBookings() {
        logger.info("🔍 Retrieving past bookings");
        return bookingRepository.findByEndDateBefore(LocalDate.now());
    }

    /**
     * Récupérer les réservations en cours
     */
    public List<Booking> getCurrentBookings() {
        LocalDate today = LocalDate.now();
        logger.info("🔍 Retrieving current bookings for date: {}", today);
        return bookingRepository.findByStartDateBeforeAndEndDateAfter(today, today);
    }

    /**
     * Supprimer une réservation
     */
    public void deleteBooking(Long id) {
        logger.info("🟡 Deleting booking with ID: {}", id);

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée avec l'ID: " + id));

        bookingRepository.delete(booking);
        logger.info("✅ Booking deleted successfully with ID: {}", id);
    }

    /**
     * Créer des réservations de test
     */
    public void createTestBookings(Long userId) {
        logger.info("🟡 Creating test bookings for user ID: {}", userId);

        User user = userService.getUserById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + userId));

        // Réservation 1 - À venir
        Booking booking1 = new Booking();
        booking1.setDestinationId(1L);
        booking1.setDestinationTitle("Hôtel de Luxe Bali");
        booking1.setTravelers(2);
        booking1.setRooms(1);
        booking1.setGuests(2);
        booking1.setStartDate(LocalDate.now().plusDays(10));
        booking1.setEndDate(LocalDate.now().plusDays(15));
        booking1.setTotalPrice(750.0);
        booking1.setStatus("CONFIRMED");
        booking1.setCustomerName(user.getFirstName() + " " + user.getLastName());
        booking1.setCustomerEmail(user.getEmail());
        booking1.setCustomerPhone("+33 1 23 45 67 89");
        booking1.setSpecialRequests("Chambre avec vue mer si possible");
        booking1.setUserId(userId);
        booking1.setBookingDate(LocalDate.now().minusDays(2));

        // Réservation 2 - En attente
        Booking booking2 = new Booking();
        booking2.setDestinationId(4L);
        booking2.setDestinationTitle("Santorini Sunset Resort");
        booking2.setTravelers(2);
        booking2.setRooms(1);
        booking2.setGuests(2);
        booking2.setStartDate(LocalDate.now().plusDays(30));
        booking2.setEndDate(LocalDate.now().plusDays(37));
        booking2.setTotalPrice(1540.0);
        booking2.setStatus("PENDING");
        booking2.setCustomerName(user.getFirstName() + " " + user.getLastName());
        booking2.setCustomerEmail(user.getEmail());
        booking2.setUserId(userId);
        booking2.setBookingDate(LocalDate.now().minusDays(1));

        // Réservation 3 - Terminée
        Booking booking3 = new Booking();
        booking3.setDestinationId(2L);
        booking3.setDestinationTitle("Bali Beach Resort");
        booking3.setTravelers(4);
        booking3.setRooms(2);
        booking3.setGuests(4);
        booking3.setStartDate(LocalDate.now().minusDays(20));
        booking3.setEndDate(LocalDate.now().minusDays(10));
        booking3.setTotalPrice(2160.0);
        booking3.setStatus("COMPLETED");
        booking3.setCustomerName(user.getFirstName() + " " + user.getLastName());
        booking3.setCustomerEmail(user.getEmail());
        booking3.setSpecialRequests("Voyage en famille, besoin de lits supplémentaires");
        booking3.setUserId(userId);
        booking3.setBookingDate(LocalDate.now().minusDays(25));

        // Sauvegarder les réservations
        bookingRepository.save(booking1);
        bookingRepository.save(booking2);
        bookingRepository.save(booking3);

        logger.info("✅ Test bookings created successfully for user ID: {}", userId);
    }

    // ==================== MÉTHODES PRIVÉES ====================

    /**
     * Construire le contenu de l'email de confirmation
     */
    private String buildConfirmationEmailContent(Booking booking) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        return String.format(
                "Bonjour %s,\n\n" +
                        "Votre réservation a été confirmée avec succès !\n\n" +
                        "📋 Détails de votre réservation :\n" +
                        "────────────────────────────\n" +
                        "📍 Destination : %s\n" +
                        "📅 Date de début : %s\n" +
                        "📅 Date de fin : %s\n" +
                        "👥 Nombre de voyageurs : %d\n" +
                        "🛏️ Nombre de chambres : %d\n" +
                        "💰 Prix total : %.2f €\n" +
                        "📋 Statut : %s\n" +
                        "🔢 Numéro de réservation : %d\n\n" +
                        "%s\n\n" +
                        "Merci pour votre confiance !\n" +
                        "L'équipe Voyagez 🌍\n\n" +
                        "Pour toute question, contactez-nous à : support@voyagez.com",
                booking.getCustomerName(),
                booking.getDestinationTitle(),
                booking.getStartDate().format(formatter),
                booking.getEndDate().format(formatter),
                booking.getTravelers(),
                booking.getRooms(),
                booking.getTotalPrice() != null ? booking.getTotalPrice() : 0.0,
                booking.getStatus(),
                booking.getId(),
                booking.getSpecialRequests() != null ?
                        "Demandes spéciales : " + booking.getSpecialRequests() + "\n" : ""
        );
    }

    /**
     * Construire le contenu de l'email d'annulation
     */
    private String buildCancellationEmailContent(Booking booking) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        return String.format(
                "Bonjour %s,\n\n" +
                        "Votre réservation a été annulée.\n\n" +
                        "📋 Détails de la réservation annulée :\n" +
                        "────────────────────────────\n" +
                        "📍 Destination : %s\n" +
                        "📅 Date de début : %s\n" +
                        "📅 Date de fin : %s\n" +
                        "👥 Nombre de voyageurs : %d\n" +
                        "💰 Prix total : %.2f €\n" +
                        "🔢 Numéro de réservation : %d\n\n" +
                        "Si vous avez des questions concernant cette annulation, n'hésitez pas à nous contacter.\n\n" +
                        "Cordialement,\n" +
                        "L'équipe Voyagez 🌍\n\n" +
                        "Contact : support@voyagez.com",
                booking.getCustomerName(),
                booking.getDestinationTitle(),
                booking.getStartDate().format(formatter),
                booking.getEndDate().format(formatter),
                booking.getTravelers(),
                booking.getTotalPrice() != null ? booking.getTotalPrice() : 0.0,
                booking.getId()
        );
    }

    /**
     * Récupérer les réservations récentes
     */
    private List<Booking> getRecentBookings(int count) {
        Pageable pageable = PageRequest.of(0, count, Sort.by(Sort.Direction.DESC, "bookingDate"));
        return bookingRepository.findAll(pageable).getContent();
    }

    /**
     * Exporter en CSV
     */
    private String exportToCsv(List<Booking> bookings) {
        StringBuilder csv = new StringBuilder();
        csv.append("ID,Client,Email,Destination,Date Début,Date Fin,Voyageurs,Prix,Statut\n");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        for (Booking booking : bookings) {
            csv.append(String.format("%d,%s,%s,%s,%s,%s,%d,%.2f,%s\n",
                    booking.getId(),
                    escapeCsv(booking.getCustomerName()),
                    escapeCsv(booking.getCustomerEmail()),
                    escapeCsv(booking.getDestinationTitle()),
                    booking.getStartDate().format(formatter),
                    booking.getEndDate().format(formatter),
                    booking.getTravelers(),
                    booking.getTotalPrice() != null ? booking.getTotalPrice() : 0.0,
                    booking.getStatus()
            ));
        }

        return csv.toString();
    }

    /**
     * Exporter en Excel (simplifié)
     */
    private String exportToExcel(List<Booking> bookings) {
        // Implémentation simplifiée - dans une vraie application, utiliser Apache POI
        return exportToCsv(bookings); // Fallback to CSV for now
    }

    /**
     * Échapper les caractères CSV
     */
    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    /**
     * Construire le contenu de la notification admin
     */
    private String buildAdminNotificationContent(Booking booking, String message, String notificationType) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        return String.format(
                "Bonjour %s,\n\n" +
                        "%s\n\n" +
                        "📋 Détails de votre réservation :\n" +
                        "────────────────────────────\n" +
                        "📍 Destination : %s\n" +
                        "📅 Date de début : %s\n" +
                        "📅 Date de fin : %s\n" +
                        "👥 Nombre de voyageurs : %d\n" +
                        "💰 Prix total : %.2f €\n" +
                        "📋 Statut : %s\n" +
                        "🔢 Numéro de réservation : %d\n\n" +
                        "Cordialement,\n" +
                        "L'équipe Voyagez 🌍\n\n" +
                        "Contact : support@voyagez.com",
                booking.getCustomerName(),
                message,
                booking.getDestinationTitle(),
                booking.getStartDate().format(formatter),
                booking.getEndDate().format(formatter),
                booking.getTravelers(),
                booking.getTotalPrice() != null ? booking.getTotalPrice() : 0.0,
                booking.getStatus(),
                booking.getId()
        );
    }

    // Dans BookingService.java, ajoutez :

    public Map<String, Object> getAllCustomersAdmin(int page, int size, String name, String email, String status) {
        try {
            // Implémentation pour récupérer les clients depuis la base de données
            // Pour l'instant, voici un exemple basique :

            Pageable pageable = PageRequest.of(page, size);

            // Si vous avez une entité Customer, utilisez-la
            // Sinon, créez une requête pour regrouper par client
            List<Booking> allBookings = bookingRepository.findAll();

            Map<String, Object> customerMap = new HashMap<>();

            for (Booking booking : allBookings) {
                String customerKey = booking.getCustomerEmail() + "-" + booking.getCustomerName();

                if (!customerMap.containsKey(customerKey)) {
                    Map<String, Object> customer = new HashMap<>();
                    customer.put("id", booking.getUserId() != null ? booking.getUserId() : booking.getId());
                    customer.put("name", booking.getCustomerName());
                    customer.put("email", booking.getCustomerEmail());
                    customer.put("phone", booking.getCustomerPhone());
                    customer.put("totalBookings", 0);
                    customer.put("totalSpent", 0.0);
                    customer.put("firstBookingDate", booking.getBookingDate());
                    customer.put("lastBookingDate", booking.getBookingDate());
                    customer.put("status", "ACTIVE");
                    customer.put("city", booking.getCustomerCity());
                    customer.put("country", booking.getCustomerCountry());

                    customerMap.put(customerKey, customer);
                }

                Map<String, Object> customer = (Map<String, Object>) customerMap.get(customerKey);
                customer.put("totalBookings", (Integer) customer.get("totalBookings") + 1);
                customer.put("totalSpent", (Double) customer.get("totalSpent") + booking.getTotalPrice());

                // Mettre à jour la dernière date de réservation si nécessaire
                LocalDate currentLastDate = (LocalDate) customer.get("lastBookingDate");
                if (booking.getBookingDate().isAfter(currentLastDate)) {
                    customer.put("lastBookingDate", booking.getBookingDate());
                }
            }

            ArrayList<Object> customers = new ArrayList<>(customerMap.values());

            // Appliquer la pagination
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), customers.size());

            Map<String, Object> response = new HashMap<>();
            response.put("content", customers.subList(start, end));
            response.put("totalElements", customers.size());
            response.put("totalPages", (int) Math.ceil((double) customers.size() / size));
            response.put("size", size);
            response.put("number", page);
            response.put("first", page == 0);
            response.put("last", end >= customers.size());
            response.put("empty", customers.isEmpty());

            return response;

        } catch (Exception e) {
            logger.error("Error retrieving customers: ", e);
            throw new RuntimeException("Erreur lors de la récupération des clients", e);
        }
    }

    public Map<String, Object> getCustomerStats() {
        Map<String, Object> stats = new HashMap<>();
        // Implémentez les statistiques clients
        return stats;
    }
}