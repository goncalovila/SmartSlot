package ua.ies.smartslot.controller;

import lombok.AllArgsConstructor;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.tags.Tag;
import ua.ies.smartslot.dto.SubscriptionResponseDTO;
import ua.ies.smartslot.enums.Role;
import ua.ies.smartslot.security.CustomUserDetails;
import ua.ies.smartslot.service.SubscriptionService;

@RestController
@AllArgsConstructor
@Tag(name = "Subscrições", description = "Endpoints para que os Clientes e Gestores possam gerir os seus planos mensais de estacionamento")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    
    @PostMapping("/client/subscribe/spot/{spotId}")
    @Operation(
        summary = "Criar nova subscrição",
        description = "Permite a um utilizador aderir a um plano mensal num parque, tendo acesso a um lugar exclusivo."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Subscrição criada com sucesso",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = SubscriptionResponseDTO.class))
        ),
        @ApiResponse(responseCode = "400", description = "Id do lugar inválido"),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "404", description = "Lugar não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno no processamento")
    })
    public ResponseEntity<SubscriptionResponseDTO> subscribe(@AuthenticationPrincipal CustomUserDetails principal,  @PathVariable Long spotId) {
        return ResponseEntity.ok(subscriptionService.subscribe(principal.getId(), spotId));
    }

    @GetMapping("/client/subscription")
    @Operation(
        summary = "Consultar as subscrições de um cliente",
        description = "Retorna uma lista com os detalhes das subscrições de um utilizador e o lugar associado."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Detalhes das subscrições retornados com sucesso",
            content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SubscriptionResponseDTO.class)))
        ),
        @ApiResponse(responseCode = "404", description = "Utilizador não encontrado")
    })
    public ResponseEntity<List<SubscriptionResponseDTO>> getClientSubscription(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(subscriptionService.getClientSubscription(principal.getId()));
    }

    @GetMapping("/gestor/park/subscription")
    @Operation(
        summary = "Consultar as subscrições de um parque",
        description = "Retorna uma lista com os detalhes das subscrições de um parque e o lugar associado."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Detalhes das subscrições retornados com sucesso",
            content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SubscriptionResponseDTO.class)))
        ),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "500", description = "Erro interno no processamento")
    })
    public ResponseEntity<List<SubscriptionResponseDTO>> getParkSubscription(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(subscriptionService.getParkSubscription(principal.getParkId()));
    }

    @DeleteMapping("/user/remove/subscription/{subId}")
    @Operation(
        summary = "Cancelar subscrição",
        description = "Termina a subscrição mensal do utilizador. O lugar associado voltará a ficar disponível para o público geral."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Subscrição cancelada com sucesso"),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "404", description = "Nenhuma subscrição encontrada"),
        @ApiResponse(responseCode = "500", description = "Erro interno no processamento")
    })
    public ResponseEntity<Void> deleteSubscription(@AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long subId) {
        if(principal.getRole() == Role.CLIENT){
            subscriptionService.deleteClientSubscription(principal.getId(), subId);
        }else{
            subscriptionService.deleteClientSubscription(principal.getParkId(), subId);
        }
        return ResponseEntity.noContent().build();
    }
}