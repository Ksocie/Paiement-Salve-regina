package ci.salveregina.app.infrastructure.adapter.in.web;

import ci.salveregina.app.application.service.DecaissementService;
import ci.salveregina.app.application.service.ExportExcelService;
import ci.salveregina.app.domain.model.MotifVersement;
import ci.salveregina.app.domain.model.Pupitre;
import ci.salveregina.app.domain.model.StatutVersement;
import ci.salveregina.app.domain.model.Versement;
import ci.salveregina.app.domain.port.in.ConsulterVersementUseCase;
import ci.salveregina.app.domain.port.in.EnregistrerVersementUseCase;
import ci.salveregina.app.domain.port.in.SynchroniserPaiementUseCase;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.BilanTresorerieDto;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.CreerDecaissementDto;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.CreerVersementDto;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.DecaissementDto;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.StatistiquesDto;
import ci.salveregina.app.infrastructure.adapter.in.web.dto.VersementDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Contrôleur REST principal pour la gestion des versements, cotisations et dons de la Chorale Salve Regina.
 */
@Tag(name = "Versements & Cotisations", description = "Endpoints d'initiation, suivi et transparence financière")
@RestController
@RequestMapping("/api/versements")
public class VersementController {

    private final EnregistrerVersementUseCase enregistrerUseCase;
    private final ConsulterVersementUseCase consulterUseCase;
    private final SynchroniserPaiementUseCase synchroniserUseCase;
    private final TresorerieSecuriteService tresorerieSecuriteService;
    private final DecaissementService decaissementService;
    private final ExportExcelService exportExcelService;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public VersementController(
            EnregistrerVersementUseCase enregistrerUseCase,
            ConsulterVersementUseCase consulterUseCase,
            SynchroniserPaiementUseCase synchroniserUseCase,
            TresorerieSecuriteService tresorerieSecuriteService,
            DecaissementService decaissementService,
            ExportExcelService exportExcelService,
            org.springframework.jdbc.core.JdbcTemplate jdbcTemplate
    ) {
        this.enregistrerUseCase = enregistrerUseCase;
        this.consulterUseCase = consulterUseCase;
        this.synchroniserUseCase = synchroniserUseCase;
        this.tresorerieSecuriteService = tresorerieSecuriteService;
        this.decaissementService = decaissementService;
        this.exportExcelService = exportExcelService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Operation(summary = "Déconnexion de l'espace Trésorerie")
    @PostMapping("/tresorerie/deconnecter")
    public ResponseEntity<Map<String, Object>> deconnecter(
            @RequestHeader(value = "X-Tresorerie-Token", required = false) String token
    ) {
        tresorerieSecuriteService.deconnecter(token);
        return ResponseEntity.ok(Map.of("succes", true, "message", "Session clôturée avec succès"));
    }

    @Operation(summary = "Purger les transactions de test (Réservé au Bureau avec jeton ou code)")
    @PostMapping("/tresorerie/purger-tests")
    public ResponseEntity<Map<String, Object>> purgerVersementsTests(
            @RequestHeader(value = "X-Tresorerie-Token", required = false) String token,
            @RequestHeader(value = "X-Tresorerie-PIN", required = false) String pin
    ) {
        if (!estAccesAutorise(token, pin)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erreur", "Accès refusé", "message", "Authentification de trésorerie requise"));
        }
        int supprimes = jdbcTemplate.update("DELETE FROM versements WHERE telephone = '0700000000' OR nom_donateur ILIKE '%test%' OR date_creation < '2026-10-10 06:15:00'");
        return ResponseEntity.ok(Map.of("succes", true, "message", supprimes + " versements de test purgés avec succès."));
    }

    @Operation(summary = "Initier une offrande ou cotisation", description = "Crée un versement et génère l'URL de paiement instantané Mobile Money.")
    @PostMapping
    public ResponseEntity<VersementDto> creerVersement(@Valid @RequestBody CreerVersementDto dto) {
        Versement versement = enregistrerUseCase.enregistrerEtInitierPaiement(dto.versCommande());
        return ResponseEntity.status(HttpStatus.CREATED).body(VersementDto.depuisDomaine(versement));
    }

    @Operation(summary = "Consulter un versement par référence", description = "Retourne le détail d'un versement avec son état et son reçu.")
    @GetMapping("/{reference}")
    public ResponseEntity<VersementDto> obtenirParReference(@PathVariable String reference) {
        Versement versement = consulterUseCase.obtenirParReference(reference);
        return ResponseEntity.ok(VersementDto.depuisDomaine(versement));
    }

    @Operation(summary = "Lister les versements (Registre public des cotisations et dons)")
    @GetMapping
    public ResponseEntity<?> listerVersements(
            @RequestParam(required = false) Pupitre pupitre,
            @RequestParam(required = false) MotifVersement motif,
            @RequestParam(required = false) StatutVersement statut,
            @RequestParam(required = false) Integer annee,
            @RequestParam(required = false) String dateDebut,
            @RequestParam(required = false) String dateFin
    ) {
        java.time.Instant debutInstant = null;
        java.time.Instant finInstant = null;
        if (dateDebut != null && !dateDebut.isBlank()) {
            try {
                debutInstant = java.time.LocalDate.parse(dateDebut.trim())
                        .atStartOfDay(java.time.ZoneId.systemDefault()).toInstant();
            } catch (Exception ignored) {}
        }
        if (dateFin != null && !dateFin.isBlank()) {
            try {
                finInstant = java.time.LocalDate.parse(dateFin.trim())
                        .atTime(23, 59, 59, 999_999_999)
                        .atZone(java.time.ZoneId.systemDefault()).toInstant();
            } catch (Exception ignored) {}
        }

        if (debutInstant != null && finInstant != null && debutInstant.isAfter(finInstant)) {
            java.time.Instant temp = debutInstant;
            debutInstant = finInstant;
            finInstant = temp;
        }

        List<VersementDto> list = consulterUseCase.listerVersements(pupitre, motif, statut, annee, debutInstant, finInstant)
                .stream()
                .map(VersementDto::depuisDomaine)
                .toList();
        return ResponseEntity.ok(list);
    }

    @Operation(summary = "Obtenir les statistiques financières (Réservé au Bureau après validation OTP)")
    @GetMapping("/transparence")
    public ResponseEntity<?> obtenirStatistiques(
            @RequestHeader(value = "X-Tresorerie-Token", required = false) String token,
            @RequestHeader(value = "X-Tresorerie-PIN", required = false) String pin
    ) {
        if (!estAccesAutorise(token, pin)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erreur", "Accès refusé", "message", "Authentification requise"));
        }
        return ResponseEntity.ok(StatistiquesDto.depuisDomaine(consulterUseCase.obtenirStatistiques()));
    }

    private boolean estAccesAutorise(String token, String pin) {
        String cle = (token != null && !token.isBlank()) ? token : pin;
        return this.tresorerieSecuriteService.verifierAcces(cle);
    }

    @Operation(summary = "Vérifier le statut du paiement auprès de la passerelle")
    @PostMapping("/{reference}/verifier")
    public ResponseEntity<VersementDto> verifierStatut(@PathVariable String reference) {
        Versement versement = synchroniserUseCase.verifierEtMettreAJour(reference);
        return ResponseEntity.ok(VersementDto.depuisDomaine(versement));
    }

    @Operation(summary = "Obtenir le bilan complet de la trésorerie (Solde Général et Fonds de soutien côte à côte)")
    @GetMapping("/tresorerie/bilan")
    public ResponseEntity<?> obtenirBilan(
            @RequestHeader(value = "X-Tresorerie-Token", required = false) String token,
            @RequestHeader(value = "X-Tresorerie-PIN", required = false) String pin
    ) {
        if (!estAccesAutorise(token, pin)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erreur", "Accès refusé", "message", "Authentification requise"));
        }
        return ResponseEntity.ok(decaissementService.calculerBilan());
    }

    @Operation(summary = "Lister les décaissements (Sorties de caisse)")
    @GetMapping("/decaissements")
    public ResponseEntity<?> listerDecaissements(
            @RequestHeader(value = "X-Tresorerie-Token", required = false) String token,
            @RequestHeader(value = "X-Tresorerie-PIN", required = false) String pin,
            @RequestParam(required = false) String typeFonds
    ) {
        if (!estAccesAutorise(token, pin)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erreur", "Accès refusé", "message", "Authentification requise"));
        }
        return ResponseEntity.ok(decaissementService.listerDecaissements(typeFonds));
    }

    @Operation(summary = "Enregistrer un nouveau décaissement")
    @PostMapping("/decaissements")
    public ResponseEntity<?> enregistrerDecaissement(
            @RequestHeader(value = "X-Tresorerie-Token", required = false) String token,
            @RequestHeader(value = "X-Tresorerie-PIN", required = false) String pin,
            @Valid @RequestBody CreerDecaissementDto dto
    ) {
        if (!estAccesAutorise(token, pin)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erreur", "Accès refusé", "message", "Authentification requise"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(decaissementService.enregistrerDecaissement(dto));
    }

    @Operation(summary = "Exporter l'ensemble de la trésorerie au format Excel (.xlsx)")
    @GetMapping("/tresorerie/export-excel")
    public ResponseEntity<?> exporterExcelGlobal(
            @RequestHeader(value = "X-Tresorerie-Token", required = false) String token,
            @RequestHeader(value = "X-Tresorerie-PIN", required = false) String pin
    ) {
        if (!estAccesAutorise(token, pin)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erreur", "Accès refusé", "message", "Authentification requise"));
        }

        var bilan = decaissementService.calculerBilan();
        var versements = consulterUseCase.listerVersements(null, null, StatutVersement.VALIDE, null, null, null)
                .stream()
                .filter(v -> v.getMotif() != MotifVersement.FONDS_SOUTIEN
                        && (v.getCampagne() == null || !v.getCampagne().toLowerCase().contains("soutien")))
                .map(VersementDto::depuisDomaine)
                .toList();
        var decaissements = decaissementService.listerDecaissements("GENERAL");

        byte[] fichierExcel = exportExcelService.genererExportGlobal(bilan, versements, decaissements);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"Rapport_Tresorerie_SalveRegina.xlsx\"")
                .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .body(fichierExcel);
    }

    @Operation(summary = "Exporter le rapport du Fonds de Soutien au format Excel (.xlsx)")
    @GetMapping("/tresorerie/export-fonds-excel")
    public ResponseEntity<?> exporterExcelFondsSoutien(
            @RequestHeader(value = "X-Tresorerie-Token", required = false) String token,
            @RequestHeader(value = "X-Tresorerie-PIN", required = false) String pin
    ) {
        if (!estAccesAutorise(token, pin)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erreur", "Accès refusé", "message", "Authentification requise"));
        }

        var bilan = decaissementService.calculerBilan();
        var tousValides = consulterUseCase.listerVersements(null, null, StatutVersement.VALIDE, null, null, null);
        var contributions = tousValides.stream()
                .filter(v -> v.getMotif() == MotifVersement.FONDS_SOUTIEN
                        || (v.getCampagne() != null && v.getCampagne().toLowerCase().contains("soutien")))
                .map(VersementDto::depuisDomaine)
                .toList();
        var retraits = decaissementService.listerDecaissements("FONDS_SOUTIEN");

        byte[] fichierExcel = exportExcelService.genererExportFondsSoutien(bilan, contributions, retraits);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"Rapport_Fonds_Soutien_SalveRegina.xlsx\"")
                .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .body(fichierExcel);
    }

    @Operation(summary = "Supprimer un décaissement")
    @DeleteMapping("/decaissements/{id}")
    public ResponseEntity<?> supprimerDecaissement(
            @RequestHeader(value = "X-Tresorerie-Token", required = false) String token,
            @RequestHeader(value = "X-Tresorerie-PIN", required = false) String pin,
            @PathVariable Long id
    ) {
        if (!estAccesAutorise(token, pin)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erreur", "Accès refusé", "message", "Authentification requise"));
        }
        decaissementService.supprimerDecaissement(id);
        return ResponseEntity.ok(Map.of("succes", true, "message", "Décaissement supprimé avec succès"));
    }

    @Operation(summary = "Webhook de notification instantanée GeniusPay")
    @PostMapping("/webhook")
    public ResponseEntity<Map<String, Object>> webhookGeniusPay(
            @RequestHeader(value = "X-Webhook-Signature", required = false) String webhookSignature,
            @RequestHeader(value = "X-Webhook-Timestamp", required = false) String webhookTimestamp,
            @RequestHeader(value = "X-GeniusPay-Signature", required = false) String legacySignature,
            @RequestBody String rawPayload
    ) {
        String effectiveSignature = (webhookSignature != null && !webhookSignature.isBlank())
                ? webhookSignature
                : legacySignature;
        synchroniserUseCase.traiterWebhookGeniusPay(effectiveSignature, webhookTimestamp, rawPayload);
        return ResponseEntity.ok(Map.of("status", "success", "message", "Webhook traité avec succès"));
    }
}
