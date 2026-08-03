package org.example.paymentservice

import com.paypal.sdk.Environment
import com.paypal.sdk.PaypalServerSdkClient
import com.paypal.sdk.authentication.ClientCredentialsAuthModel
import org.slf4j.event.Level
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class PaypalConfiguration {
    @Value("\${paypal.client.id}")
    private lateinit var clientId: String

    @Value("\${paypal.client.secret}")
    private lateinit var clientSecret: String

    @Value("\${paypal.environment}")
    private lateinit var environment: String

    @Value("\${paypal.timeout:30000}")
    private lateinit var timeout: String


    @Bean
    fun payPalClient(): PaypalServerSdkClient {
        return PaypalServerSdkClient.Builder()
            .loggingConfig { builder ->
                builder
                    .level(Level.DEBUG)
                    .requestConfig { logConfigBuilder ->
                        logConfigBuilder.body(true)
                    }
                    .responseConfig { logConfigBuilder -> logConfigBuilder.headers(true) }
            }.httpClientConfig { configBuilder ->
                configBuilder.timeout(5000)
            }.clientCredentialsAuth(ClientCredentialsAuthModel.Builder(clientId, clientSecret).build())
            .environment(getEnvironment())
            .build()
    }

    private fun validateConfiguration() {
        require(clientId.isNotBlank()) { "PayPal client ID must not be blank" }
        require(clientSecret.isNotBlank()) { "PayPal client secret must not be blank" }
        require(environment.isNotBlank()) { "PayPal environment must not be blank" }
    }

    private fun getEnvironment(): Environment {
        return try {
            Environment.valueOf(environment.uppercase())
        } catch (e: IllegalArgumentException) {
            throw IllegalStateException("Invalid PayPal environment: $environment. Valid values are: ${Environment.entries.joinToString()}")
        }
    }

}