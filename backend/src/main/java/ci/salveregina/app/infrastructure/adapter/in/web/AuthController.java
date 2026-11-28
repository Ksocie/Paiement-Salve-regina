package ci.salveregina.app.infrastructure.adapter.in.web;

import ci.salveregina.app.infrastructure.adapter.in.web.dto.ConnexionDto;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.ReponseConnexionDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "Authentification", description = "Gestion de la connexion sécurisée pour la Trésorerie et l'Administration")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final TresorerieSecuriteService securiteService;

    public AuthController(TresorerieSecuriteService securiteService) {
        this.securiteService = securiteService;
    }

    @Operation(summary = "Connexion à l'espace Trésorerie / Administration")
    @PostMapping("/connexion")
    public ResponseEntity<ReponseConnexionDto> connexion(@Valid @RequestBody ConnexionDto dto) {
        ReponseConnexionDto reponse = securiteService.authentifier(dto.identifiant(), dto.motDePasse());
        if (!reponse.succes()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(reponse);
        }
        return ResponseEntity.ok(reponse);
    }

    @Operation(summary = "Vérifier la session courante")
    @GetMapping("/session")
    public ResponseEntity<?> verifierSession(
            @RequestHeader(value = "X-Tresorerie-Token", required = false) String token
    ) {
        if (token == null || token.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("connecte", false));
        }
        var optSession = securiteService.obtenirSession(token);
        if (optSession.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("connecte", false));
        }
        var s = optSession.get();
        return ResponseEntity.ok(Map.of(
                "connecte", true,
                "identifiant", s.identifiant(),
                "nom", s.nom(),
                "role", s.role()
        ));
    }

    @Operation(summary = "Déconnexion de la session")
    @PostMapping("/deconnexion")
    public ResponseEntity<?> deconnexion(
            @RequestHeader(value = "X-Tresorerie-Token", required = false) String token
    ) {
        securiteService.deconnecter(token);
        return ResponseEntity.ok(Map.of("succes", true, "message", "Déconnexion effectuée avec succès."));
    }
}
