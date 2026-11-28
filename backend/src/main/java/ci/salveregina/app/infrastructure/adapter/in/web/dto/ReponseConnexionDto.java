package ci.salveregina.app.infrastructure.adapter.in.web.dto;

public record ReponseConnexionDto(
        boolean succes,
        String token,
        String nom,
        String identifiant,
        String role,
        String message
) {}
