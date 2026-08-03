package org.example.paymentservice.entities

import org.example.paymentservice.dtos.PaymentDTO
import jakarta.persistence.*
import org.example.paymentservice.enums.PaymentStatus
import java.time.LocalDateTime

@Entity
@Table(name = "payments")
class Payment(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false)
    var reservationId: Long,

    @Column(nullable = false, unique = true)
    var paypalPaymentId: String,

    @Column(nullable = false)
    var amount: Double,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: PaymentStatus = PaymentStatus.PENDING,

    @Column(nullable = false)
    var currency: String = "EUR",

    @Column(nullable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),
) {
    fun toDto(): PaymentDTO {
        return PaymentDTO(
            id = id,
            paypalPaymentId = paypalPaymentId,
            amount = amount,
            status = status,
            currency = currency,
            createdAt = createdAt,
            reservationId = reservationId
        )
    }
}