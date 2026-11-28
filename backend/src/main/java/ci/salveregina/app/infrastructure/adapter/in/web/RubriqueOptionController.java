package ci.salveregina.app.infrastructure.adapter.in.web;

import ci.salveregina.app.application.service.RubriqueOptionService;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.CreerRubriqueOptionDto;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.RubriqueOptionDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Rubriques & Options", description = "Gestion des actions sociales, actions caritatives et événements de la chorale")
@RestController
@RequestMapping("/api/rubriques-options")
public class RubriqueOptionController {

    private final RubriqueOptionService rubriqueOptionService;
    private final TresorerieSecuriteService securiteService;

    public RubriqueOptionController(RubriqueOptionService rubriqueOptionService, TresorerieSecuriteService securiteService) {
        this.rubriqueOptionService = rubriqueOptionService;
        this.securiteService = securiteService;
    }

    private boolean estAutorise(String token, String pin) {
        String cle = (token != null && !token.isBlank()) ? token : pin;
        return securiteService.verifierAcces(cle);
    }

    @Operation(summary = "Lister les options de rubriques", description = "Retourne la liste des options actives ou toutes (actions sociales, caritatives, événements)")
    @GetMapping
    public ResponseEntity<List<RubriqueOptionDto>> lister(@RequestParam(defaultValue = "false") boolean tous) {
        if (tous) {
            return ResponseEntity.ok(rubriqueOptionService.listerToutes());
        }
        return ResponseEntity.ok(rubriqueOptionService.listerActives());
    }

    @Operation(summary = "Créer une nouvelle option de rubrique", description = "Ajoute une nouvelle action sociale, action caritative ou événement")
    @PostMapping
    public ResponseEntity<?> creer(
            @RequestHeader(value = "X-Tresorerie-Token", required = false) String token,
            @RequestHeader(value = "X-Tresorerie-PIN", required = false) String pin,
            @Valid @RequestBody CreerRubriqueOptionDto dto
    ) {
        if (!estAutorise(token, pin)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("erreur", "Accès refusé"));
        }
        RubriqueOptionDto cree = rubriqueOptionService.creerOption(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(cree);
    }

    @Operation(summary = "Modifier une option de rubrique (titre, commentaire/description)")
    @PutMapping("/{id}")
    public ResponseEntity<?> modifier(
            @RequestHeader(value = "X-Tresorerie-Token", required = false) String token,
            @RequestHeader(value = "X-Tresorerie-PIN", required = false) String pin,
            @PathVariable Long id,
            @RequestBody CreerRubriqueOptionDto dto
    ) {
        if (!estAutorise(token, pin)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("erreur", "Accès refusé"));
        }
        return ResponseEntity.ok(rubriqueOptionService.modifierOption(id, dto));
    }

    @Operation(summary = "Supprimer une option de rubrique", description = "Supprime définitivement une option")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(
            @RequestHeader(value = "X-Tresorerie-Token", required = false) String token,
            @RequestHeader(value = "X-Tresorerie-PIN", required = false) String pin,
            @PathVariable Long id
    ) {
        if (!estAutorise(token, pin)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("erreur", "Accès refusé"));
        }
        rubriqueOptionService.supprimerOption(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Activer ou désactiver une option de rubrique")
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<?> toggle(
            @RequestHeader(value = "X-Tresorerie-Token", required = false) String token,
            @RequestHeader(value = "X-Tresorerie-PIN", required = false) String pin,
            @PathVariable Long id
    ) {
        if (!estAutorise(token, pin)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("erreur", "Accès refusé"));
        }
        return ResponseEntity.ok(rubriqueOptionService.toggleActif(id));
    }
}
