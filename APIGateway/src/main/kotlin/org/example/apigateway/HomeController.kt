package org.example.apigateway

import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.core.oidc.user.OidcUser
import org.springframework.security.web.csrf.CsrfToken
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class HomeController {

    @GetMapping("/")
    fun home(): String {
        return "Welcome to the API Gateway!"
    }

    @GetMapping("/serverLogin")
    fun login(httpServletResponse: HttpServletResponse) {
        httpServletResponse.sendRedirect("http://localhost:5173")
    }

    @GetMapping("/me")
    fun me(authentication: Authentication?, csrfToken: CsrfToken?): Any {
        if (authentication!=null) {
            val user = authentication.principal as OidcUser
            val claims = user.claims
            val realmRoles = (claims["realm_access"] as? Map<*, *>)?.get("roles") as? List<*> ?: emptyList<String>()
            val clientRoles = ((claims["resource_access"] as? Map<*, *>)?.get("car-rental-system-realm") as? Map<*, *>)?.get("roles") as? List<*> ?: emptyList<String>()
            val roles = realmRoles + clientRoles
            val role = roles.find { it == "STAFF" || it == "FLEET_MANAGER" || it == "MANAGER" } ?: roles.find { it == "CUSTOMER" }
            val idToken = user.idToken.tokenValue
            println(claims)
            println(realmRoles)
            println(clientRoles)
            return mapOf(
                "username" to user.preferredUsername,
                "role" to role,
                "token" to idToken,
                "csrf" to csrfToken?.token,
            )
        } else {
            return mapOf(
                "error" to "User not authenticated"
            )
        }
    }
}