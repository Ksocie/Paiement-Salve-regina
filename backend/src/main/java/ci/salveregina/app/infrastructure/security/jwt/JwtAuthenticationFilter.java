package ci.salveregina.app.infrastructure.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        String token = extraireToken(request);

        if (token != null && jwtService.validerToken(token)) {
            String identifiant = jwtService.extraireIdentifiant(token);
            String role = jwtService.extraireRole(token);

            if (identifiant != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                String roleAvecPrefixe = (role != null && !role.isBlank()) ? role.trim() : "ROLE_TRESORERIE";
                if (!roleAvecPrefixe.startsWith("ROLE_")) {
                    roleAvecPrefixe = "ROLE_" + roleAvecPrefixe;
                }

                List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                        new SimpleGrantedAuthority(roleAvecPrefixe)
                );

                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        identifiant,
                        null,
                        authorities
                );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extrait le jeton soit de l'en-tête standard 'Authorization: Bearer <token>',
     * soit de l'en-tête personnalisé 'X-Tresorerie-Token: <token>'.
     */
    private String extraireToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7).trim();
        }

        String xToken = request.getHeader("X-Tresorerie-Token");
        if (xToken != null && !xToken.isBlank()) {
            if (xToken.startsWith("Bearer ")) {
                return xToken.substring(7).trim();
            }
            return xToken.trim();
        }

        return null;
    }
}
