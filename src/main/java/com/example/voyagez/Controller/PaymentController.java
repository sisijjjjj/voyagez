package com.example.voyagez.Controller;

import com.example.voyagez.Entity.Booking;
import com.example.voyagez.Service.BookingService;
import com.example.voyagez.Service.PaymentService;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "http://localhost:4200")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private BookingService bookingService;

    /**
     * Créer une session Stripe Checkout pour une réservation
     */
    @PostMapping("/booking/{id}")
    public String payBooking(@PathVariable Long id) {
        try {
            Optional<Booking> booking = bookingService.getBookingById(id);

            if (booking.isEmpty()) {
                return "❌ Réservation introuvable avec l'id : " + id;
            }

            // Montant en centimes (exemple : totalPrice * 100)
            long amount = Math.round(booking.get().getTotalPrice() * 100);

            // URLs de redirection après paiement
            String successUrl = "http://localhost:4200/success";
            String cancelUrl = "http://localhost:4200/cancel";

            Session session = paymentService.createCheckoutSession(
                    "Paiement réservation : " + booking.get().getDestinationTitle(),
                    amount,
                    successUrl,
                    cancelUrl
            );

            // Retourne directement l’URL Stripe Checkout
            return session.getUrl();

        } catch (StripeException e) {
            return "❌ Erreur Stripe : " + e.getMessage();
        } catch (Exception e) {
            return "❌ Erreur interne : " + e.getMessage();
        }
    }
}
