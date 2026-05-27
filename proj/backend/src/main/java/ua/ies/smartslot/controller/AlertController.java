package ua.ies.smartslot.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import ua.ies.smartslot.dto.AlertDTO;
import ua.ies.smartslot.model.Alert;
import ua.ies.smartslot.security.CustomUserDetails;
import ua.ies.smartslot.service.AbuseDetectionService;
import java.util.List;

@RestController
@RequestMapping("/gestor")
@RequiredArgsConstructor
@Tag(name = "Alertas", description = "Endpoints para gestão e monitorização de estacionamento abusivo")
public class AlertController {

    private final AbuseDetectionService abuseDetectionService;

    @GetMapping("/parks/alerts")
    @Operation(
        summary = "Listar alertas de um parque",
        description = "Devolve uma lista de todos os alertas de infração detetados (estacionamento abusivo)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Lista de alertas obtida com sucesso",
            content = @Content(
                mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = AlertDTO.class))
            )
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Sem autenticação"
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Utilizador sem premissão"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor",
            content = @Content
        )
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<AlertDTO>> getParkAlerts(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(abuseDetectionService.getParkAlerts(principal.getParkId()));
    }

    @PatchMapping("/alerts/{alertId}/resolve")
    @Operation(
        summary = "Marcar um alerta como resolvido",
        description = "Permite ao gestor indicar que atuou sobre uma infração, alterando o estado do alerta para resolvido."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Alerta resolvido com sucesso",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Pedido inválido"
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Sem autenticação"
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Utilizador sem premissão"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Alerta não encontrado",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor",
            content = @Content
        )
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<AlertDTO> resolveAlert(@AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long alertId) {;
        return ResponseEntity.ok(abuseDetectionService.resolveAlert(principal.getParkId(), alertId));
    }


    @GetMapping("/parks/alerts/active")
    @Operation(
        summary = "Visualizar todos os alertas ativos",
        description = "Devolve uma lista de todos os alertas por resolver num parque de estacionamento."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Lista de alertas ativos obtida com sucesso",
            content = @Content(
                mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = Alert.class))
            )
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Sem autenticação"
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Utilizador sem premissão"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor",
            content = @Content
        )
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<AlertDTO>> getParkActiveAlerts(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(abuseDetectionService.getParkActiveAlerts(principal.getParkId()));
    }
}