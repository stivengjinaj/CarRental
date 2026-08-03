package org.example.paymentservice

import com.fasterxml.jackson.databind.ObjectMapper
import org.example.paymentservice.entities.Payment
import org.example.paymentservice.enums.PaymentStatus
import org.example.paymentservice.integration.PaymentRequest
import org.example.paymentservice.repositories.PaymentRepository
import org.junit.jupiter.api.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation::class)
class PaymentServiceIntegrationTests {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var objectMapper: ObjectMapper

    @Autowired
    lateinit var paymentRepository: PaymentRepository

    private var createdPaymentId: Long? = null
    private var paypalPaymentId: String? = null

    private val testReservationId = System.currentTimeMillis()

    @Test
    @Order(1)
    fun `createPaymentOrder_shouldCreatePendingPayment`() {
        val request = PaymentRequest(reservationId = testReservationId, amount = 100.0)

        val response = mockMvc.perform(
            post("/api/v1/order")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        ).andExpect(status().isOk)
            // Expecting CREATED in the response
            .andExpect(jsonPath("$.status").value("CREATED"))
            .andExpect(jsonPath("$.paypalPaymentId").exists())
            .andReturn()

        val json = objectMapper.readTree(response.response.contentAsString)
        paypalPaymentId = json["paypalPaymentId"].asText()

        val payment = paymentRepository.findByPaypalPaymentId(paypalPaymentId!!)
        assertNotNull(payment, "The payment should have been saved in the database")
        createdPaymentId = payment.id
        // Expecting the saved state to be PENDING
        assertEquals(PaymentStatus.PENDING, payment.status)
    }

    @Test
    @Order(2)
    fun `getPaymentOrder_shouldReturnCorrectPaymentDTO`() {
        assertNotNull(createdPaymentId)

        mockMvc.perform(get("/api/v1/payments/$createdPaymentId"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(createdPaymentId!!))
            .andExpect(jsonPath("$.status").value("PENDING"))
    }

    @Test
    @Order(4)
    fun `getAllPayments_shouldIncludeNewlyCreatedPayment`() {
        assertNotNull(createdPaymentId)

        mockMvc.perform(get("/api/v1/payments"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[?(@.id == $createdPaymentId)]").exists())
    }

    @Test
    @Order(5)
    fun `getNonExistentPayment_shouldReturn404`() {
        val nonExistentId = 999999L

        mockMvc.perform(get("/api/v1/payments/$nonExistentId"))
            .andExpect(status().isNotFound)
    }
}
