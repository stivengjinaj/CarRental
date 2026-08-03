package org.example.apigateway

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository
import org.springframework.security.web.SecurityFilterChain

@EnableWebSecurity
@Configuration
class SecurityConfig(val crr: ClientRegistrationRepository) {

    fun oidcLogoutSuccessHandler() = OidcClientInitiatedLogoutSuccessHandler(crr).also {
        it.setPostLogoutRedirectUri("{baseUrl}/ui/")
    }

    @Bean
    fun securityFilterChain(httpSecurity: HttpSecurity): SecurityFilterChain {
        httpSecurity
            .authorizeHttpRequests {
                //it.requestMatchers("/api/v1/users/**").authenticated()
                it.requestMatchers("/me").authenticated()
                it.requestMatchers("/serverLogin").authenticated()
                it.requestMatchers("/api/v1/users/**").authenticated()
                it.requestMatchers("/api/v1/models/**").authenticated()
                it.requestMatchers(HttpMethod.GET, "/api/v1/vehicles/**").permitAll()
                it.requestMatchers("/api/v1/vehicles/**").authenticated()
                it.requestMatchers("/api/v1/reservations/**").authenticated()
                it.anyRequest().permitAll()
            }
            .oauth2Login {
                it.successHandler { _, response, _ -> response.sendRedirect("/ui/")}
                it.failureUrl("/ui?error=login")
            }
            .cors { cors -> cors.configurationSource(corsConfigurationSource()) }
            .csrf {
                //it.disable()
                //it.ignoringRequestMatchers("/logout")
            }
            .logout {
                it.logoutSuccessHandler(oidcLogoutSuccessHandler())
                it.invalidateHttpSession(true)
                it.clearAuthentication(true)
                it.deleteCookies("JSESSIONID")
            }

        return httpSecurity.build()
    }
}

@Bean
fun corsConfigurationSource(): org.springframework.web.cors.CorsConfigurationSource {
    val configuration = org.springframework.web.cors.CorsConfiguration()
    configuration.allowedOrigins = listOf("http://localhost:5173", "http://localhost:8081") // Aggiungi entrambe le origini
    configuration.allowedMethods = listOf("GET", "POST", "PUT", "DELETE", "OPTIONS")
    configuration.allowedHeaders = listOf("*")
    configuration.allowCredentials = true
    val source = org.springframework.web.cors.UrlBasedCorsConfigurationSource()
    source.registerCorsConfiguration("/**", configuration)
    return source
}