package com.example.voyagez.Repository;


import com.example.voyagez.Entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByStripePaymentId(String stripePaymentId);
    // إذا عندك bookingId
    /**
     * Trouve un paiement par son ID de session Stripe
     */
    Optional<Payment> findByStripeSessionId(String stripeSessionId);

    /**
     * Trouve un paiement par son ID de paiement Stripe
     */


    /**
     * Trouve un paiement par l'ID de commande
     */

    /**
     * Vérifie si un paiement existe pour une session Stripe
     */
    boolean existsByStripeSessionId(String stripeSessionId);

    /**
     * Vérifie si un paiement existe pour un ID de paiement Stripe
     */
    boolean existsByStripePaymentId(String stripePaymentId);
}