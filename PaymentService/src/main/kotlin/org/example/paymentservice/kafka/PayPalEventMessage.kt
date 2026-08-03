package org.example.paymentservice.kafka

import com.fasterxml.jackson.annotation.JsonProperty
import java.time.Instant

data class PayPalEventMessage(
    @JsonProperty("paypal_token")
    val paypalToken: String,

    @JsonProperty("payer_id")
    val payerId: String,

    @JsonProperty("created_at")
    val createdAt: Instant = Instant.now()
)
