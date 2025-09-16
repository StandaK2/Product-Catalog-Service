package com.albert.catalog.common.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpStatus
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.provisioning.InMemoryUserDetailsManager
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.HttpStatusEntryPoint
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true)
class SecurityConfig(
    @Value("\${albert.catalog.security.basic-auth.username}")
    private val basicAuthUsername: String,
    @Value("\${albert.catalog.security.basic-auth.password}")
    private val basicAuthPassword: String,
) {
    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @Bean
    fun userDetailsService(): UserDetailsService {
        val user: UserDetails = User.builder()
            .username(basicAuthUsername)
            .password(passwordEncoder().encode(basicAuthPassword))
            .roles("USER")
            .build()
        return InMemoryUserDetailsManager(user)
    }

    @Bean
    fun corsFilter(): CorsConfigurationSource {
        val config =
            CorsConfiguration().apply {
                allowCredentials = true
                addAllowedOriginPattern("*") // For development - be more restrictive in production
                addAllowedHeader("*")
                addAllowedMethod("*")
            }

        return UrlBasedCorsConfigurationSource().apply {
            registerCorsConfiguration("/**", config)
        }
    }

    @Bean
    fun webSecurityCustomizer() =
        WebSecurityCustomizer {
            it.ignoring().requestMatchers("/resources/**", "/static/**")
        }

    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain =
        http
            .csrf { it.disable() }
            .cors { it.configurationSource(corsFilter()) }
            .authorizeHttpRequests {
                it
                    .requestMatchers(API_DOCS_PATH).permitAll()
                    .requestMatchers("$ACTUATOR_PATH/health").permitAll()
                    .requestMatchers("/api/**").authenticated() // Require authentication for API endpoints
                    .anyRequest().authenticated()
            }
            .httpBasic { }
            .exceptionHandling { it.authenticationEntryPoint(HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)) }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .build()
}

private const val API_DOCS_PATH = "/api-docs/**"
private const val ACTUATOR_PATH = "/actuator"
