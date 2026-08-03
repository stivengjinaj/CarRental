package org.example.paymentservice.repositories

import org.example.paymentservice.entities.Payment
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface PaymentRepository: JpaRepository<Payment, Long> {
    fun findByPaypalPaymentId(paypalPaymentId: String): Payment?
    fun findByReservationId(reservationId: Long): List<Payment>
}