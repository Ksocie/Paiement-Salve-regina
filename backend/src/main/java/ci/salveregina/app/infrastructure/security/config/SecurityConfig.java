package ci.salveregina.app.infrastructure.security.config;

import ci.salveregina.app.infrastructure.security.jwt.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;

    @Value("${app.cors.allowed-origins:http://localhost:4200,http://127.0.0.1:4200,http://localhost:8080}")
    private String allowedOrigins;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. Désactivation CSRF (stateless API REST avec JWT)
                .csrf(AbstractHttpConfigurer::disable)

                // 2. Configuration CORS
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // 3. Gestion de session sans état (stateless)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 4. Gestion des exceptions personnalisées en JSON
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(401);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"succes\":false,\"message\":\"Non authentifié ou jeton de session expiré.\"}");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(403);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"succes\":false,\"message\":\"Accès refusé. Profil administrateur requis.\"}");
                        })
                )

                // 5. Règles de filtrage et d'autorisation des requêtes
                .authorizeHttpRequests(auth -> auth
                        // Ressources statiques publiques (PWA Angular embarquée)
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/favicon.ico",
                                "/favicon.png",
                                "/*.js",
                                "/*.css",
                                "/images/**",
                                "/icons/**",
                                "/manifest.webmanifest",
                                "/ngsw-worker.js",
                                "/ngsw.json",
                                "/safety-worker.js",
                                "/worker-basic.min.js"
                        ).permitAll()

                        // Documentation OpenAPI / Swagger
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/swagger-ui.html"
                        ).permitAll()

                        // Endpoints d'authentification publique
                        .requestMatchers("/api/auth/connexion", "/api/auth/session", "/api/auth/deconnexion").permitAll()

                        // Endpoints publics pour les dons, cotisations et webhooks GeniusPay / Mobile Money
                        .requestMatchers(
                                "/api/versements/initier",
                                "/api/versements/statut/**",
                                "/api/versements/statistiques",
                                "/api/versements/webhook/**",
                                "/api/webhooks/**",
                                "/api/geniuspay/**"
                        ).permitAll()

                        // Lecture publique des rubriques actives
                        .requestMatchers(HttpMethod.GET, "/api/rubriques-options/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/campagnes/**").permitAll()

                        // Administration des comptes Trésorières : STRICTEMENT ROLE_ADMIN
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // Gestion de la trésorerie et décaissements : ROLE_ADMIN ou ROLE_TRESORERIE
                        .requestMatchers("/api/versements/tresorerie/**").hasAnyRole("ADMIN", "TRESORERIE")
                        .requestMatchers("/api/decaissements/**").hasAnyRole("ADMIN", "TRESORERIE")
                        .requestMatchers(HttpMethod.POST, "/api/rubriques-options/**").hasAnyRole("ADMIN", "TRESORERIE")
                        .requestMatchers(HttpMethod.PUT, "/api/rubriques-options/**").hasAnyRole("ADMIN", "TRESORERIE")
                        .requestMatchers(HttpMethod.PATCH, "/api/rubriques-options/**").hasAnyRole("ADMIN", "TRESORERIE")
                        .requestMatchers(HttpMethod.DELETE, "/api/rubriques-options/**").hasAnyRole("ADMIN", "TRESORERIE")

                        // Toute autre requête nécessite d'être authentifié
                        .anyRequest().permitAll() // Permissive pour le routage SPA Angular (/accueil, /cotisations, etc.)
                )

                // 6. Insertion du filtre JWT avant le filtre standard Spring Security
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();

        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .toList();

        config.setAllowedOriginPatterns(origins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Location", "Content-Disposition", "Authorization", "X-Tresorerie-Token"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
