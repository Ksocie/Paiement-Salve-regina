package ci.salveregina.app.infrastructure.adapter.in.web;

import ci.salveregina.app.infrastructure.adapter.in.web.dto.CompteDto;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.CreerCompteDto;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.ReinitialiserMotDePasseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Administration des Comptes", description = "Gestion des comptes des trésorières (réservé à l'administrateur)")
@RestController
@RequestMapping("/api/admin/comptes")
@PreAuthorize("hasRole('ADMIN')")
public class AdminComptesController {

    private final TresorerieSecuriteService securiteService;

    public AdminComptesController(TresorerieSecuriteService securiteService) {
        this.securiteService = securiteService;
    }

    private String extraireToken(String authHeader, String xToken) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7).trim();
        }
        if (xToken != null && !xToken.isBlank()) {
            return xToken.startsWith("Bearer ") ? xToken.substring(7).trim() : xToken.trim();
        }
        return null;
    }

    private boolean verifierEstAdmin(String token) {
        return securiteService.estAdmin(token);
    }

    @Operation(summary = "Lister tous les comptes trésorières")
    @GetMapping
    public ResponseEntity<?> listerComptes(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Tresorerie-Token", required = false) String token
    ) {
        String cleanToken = extraireToken(authHeader, token);
        if (!verifierEstAdmin(cleanToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("erreur", "Accès refusé", "message", "Seul l'administrateur peut consulter la liste des comptes."));
        }
        List<CompteDto> comptes = securiteService.listerComptes();
        return ResponseEntity.ok(comptes);
    }

    @Operation(summary = "Créer un nouveau compte trésorière")
    @PostMapping
    public ResponseEntity<?> creerCompte(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Tresorerie-Token", required = false) String token,
            @Valid @RequestBody CreerCompteDto dto
    ) {
        String cleanToken = extraireToken(authHeader, token);
        if (!verifierEstAdmin(cleanToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("erreur", "Accès refusé", "message", "Seul l'administrateur peut créer des comptes trésorières."));
        }
        try {
            CompteDto compte = securiteService.creerCompte(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(compte);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @Operation(summary = "Activer ou suspendre un compte trésorière")
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<?> toggleStatut(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Tresorerie-Token", required = false) String token,
            @PathVariable Long id
    ) {
        String cleanToken = extraireToken(authHeader, token);
        if (!verifierEstAdmin(cleanToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("erreur", "Accès refusé", "message", "Action réservée à l'administrateur."));
        }
        try {
            CompteDto compte = securiteService.toggleStatut(id);
            return ResponseEntity.ok(compte);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @Operation(summary = "Réinitialiser le mot de passe d'une trésorière")
    @PostMapping("/{id}/reinitialiser-mdp")
    public ResponseEntity<?> reinitialiserMotDePasse(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Tresorerie-Token", required = false) String token,
            @PathVariable Long id,
            @Valid @RequestBody ReinitialiserMotDePasseDto dto
    ) {
        String cleanToken = extraireToken(authHeader, token);
        if (!verifierEstAdmin(cleanToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("erreur", "Accès refusé", "message", "Action réservée à l'administrateur."));
        }
        try {
            securiteService.reinitialiserMotDePasse(id, dto.nouveauMotDePasse());
            return ResponseEntity.ok(Map.of("succes", true, "message", "Mot de passe réinitialisé avec succès."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @Operation(summary = "Supprimer un compte trésorière")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimerCompte(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Tresorerie-Token", required = false) String token,
            @PathVariable Long id
    ) {
        String cleanToken = extraireToken(authHeader, token);
        if (!verifierEstAdmin(cleanToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("erreur", "Accès refusé", "message", "Action réservée à l'administrateur."));
        }
        try {
            securiteService.supprimerCompte(id, cleanToken);
            return ResponseEntity.ok(Map.of("succes", true, "message", "Compte supprimé avec succès."));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }
}
