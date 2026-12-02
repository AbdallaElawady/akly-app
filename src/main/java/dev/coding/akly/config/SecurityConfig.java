package dev.coding.akly.config;

import dev.coding.akly.security.CustomAccessDeniedHandler;
import dev.coding.akly.security.CustomAuthenticationEntryPoint;
import dev.coding.akly.security.filters.JwtAuthenticationFilter;
import dev.coding.akly.users.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserDetailsService userDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider(userDetailsService);
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        return authenticationProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) {
        return httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(
                        request ->
                                request
                                    // Auth
                                    .requestMatchers(HttpMethod.POST, "/api/v1/auth/login")
                                        .permitAll()

                                    // Customers
                                    .requestMatchers(HttpMethod.POST, "/api/v1/customers")
                                        .permitAll()
                                    .requestMatchers(HttpMethod.DELETE, "/api/v1/customers/{customerId}")
                                        .hasAnyRole(UserRole.CUSTOMER.name(), UserRole.ADMIN.name())
                                    .requestMatchers(HttpMethod.POST, "/api/v1/users/{userId}/profile-picture")
                                        .authenticated()

                                    // Managers
                                    .requestMatchers(HttpMethod.POST, "/api/v1/managers")
                                        .hasRole(UserRole.ADMIN.name())

                                    // Cashiers
                                    .requestMatchers(HttpMethod.POST, "/api/v1/restaurants/{restaurantId}/cashiers")
                                        .hasRole(UserRole.MANAGER.name())

                                    // Couriers
                                    .requestMatchers(HttpMethod.POST, "/api/v1/restaurants/{restaurantId}/couriers")
                                        .hasRole(UserRole.MANAGER.name())

                                    // Restaurants
                                    .requestMatchers(HttpMethod.POST, "/api/v1/restaurants")
                                        .hasRole(UserRole.MANAGER.name())
                                    .requestMatchers(HttpMethod.DELETE, "/api/v1/restaurants/{restaurantId}")
                                        .hasAnyRole(UserRole.MANAGER.name(), UserRole.ADMIN.name())
                                    .requestMatchers(HttpMethod.GET, "/api/v1/restaurants")
                                        .permitAll()
                                    .requestMatchers(HttpMethod.GET, "/api/v1/restaurants/{restaurantId}")
                                        .permitAll()

                                    // Products
                                    .requestMatchers(HttpMethod.POST, "/api/v1/restaurants/{restaurantId}/products")
                                        .hasRole(UserRole.MANAGER.name())
                                    .requestMatchers(HttpMethod.GET, "/api/v1/restaurants/{restaurantId}/products")
                                        .permitAll()
                                    .requestMatchers(HttpMethod.GET, "/api/v1/restaurants/{restaurantId}/products/{productId}")
                                        .permitAll()
                                    .requestMatchers(HttpMethod.PATCH, "/api/v1/restaurants/{restaurantId}/products/{productId}/status")
                                        .hasRole(UserRole.MANAGER.name())
                                    .requestMatchers(HttpMethod.DELETE, "/api/v1/restaurants/{restaurantId}/products/{productId}")
                                        .hasAnyRole(UserRole.MANAGER.name(), UserRole.ADMIN.name())

                                    // Carts
                                    .requestMatchers(HttpMethod.POST, "/api/v1/carts/cartitems")
                                        .hasRole(UserRole.CUSTOMER.name())
                                    .requestMatchers(HttpMethod.GET, "/api/v1/carts")
                                        .hasRole(UserRole.CUSTOMER.name())
                                    .requestMatchers(HttpMethod.DELETE, "/api/v1/carts")
                                        .hasRole(UserRole.CUSTOMER.name())

                                    // Orders
                                    .requestMatchers(HttpMethod.POST, "/api/v1/restaurants/{restaurantId}/orders")
                                        .hasRole(UserRole.CUSTOMER.name())
                                    .requestMatchers(HttpMethod.GET, "/api/v1/restaurants/{restaurantId}/orders")
                                        .hasAnyRole(UserRole.CASHIER.name(), UserRole.MANAGER.name())
                                    .requestMatchers(HttpMethod.GET, "/api/v1/orders")
                                        .hasAnyRole(UserRole.CUSTOMER.name())
                                    .requestMatchers(HttpMethod.PATCH, "/api/v1/restaurants/{restaurantId}/orders/{orderId}/accept")
                                        .hasRole(UserRole.CASHIER.name())
                                    .requestMatchers(HttpMethod.PATCH, "/api/v1/restaurants/{restaurantId}/orders/{orderId}/dispatch")
                                        .hasRole(UserRole.CASHIER.name())
                                    .requestMatchers(HttpMethod.PATCH, "/api/v1/orders/{orderId}/deliver")
                                        .hasRole(UserRole.COURIER.name())
                                    .requestMatchers(HttpMethod.PATCH, "/api/v1/restaurants/{restaurantId}/orders/{orderId}/cancel")
                                        .hasAnyRole(UserRole.CUSTOMER.name(), UserRole.CASHIER.name())

                                    .requestMatchers(HttpMethod.GET, "/error")
                                        .permitAll()


                                    .anyRequest().authenticated()
                )
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(new CustomAuthenticationEntryPoint())
                        .accessDeniedHandler(new CustomAccessDeniedHandler())
                )
                .build();
    }
}
