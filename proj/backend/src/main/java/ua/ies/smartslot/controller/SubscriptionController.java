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
<<<<<<< HEAD
=======
import ua.ies.smartslot.dto.SpotResponseDTO;
>>>>>>> origin/develop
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
<<<<<<< HEAD
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
=======
        @ApiResponse(responseCode = "403", description = "Utilizador sem permissão"),
>>>>>>> origin/develop
        @ApiResponse(responseCode = "404", description = "Lugar não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno no processamento")
    })
    public ResponseEntity<SubscriptionResponseDTO> subscribe(@AuthenticationPrincipal CustomUserDetails principal,  @PathVariable Long spotId) {
        return ResponseEntity.ok(subscriptionService.subscribe(principal.getId(), spotId));
    }

<<<<<<< HEAD
=======
    @PostMapping("/client/subscribe/park/{parkId}")
    @Operation(
        summary = "Criar subscrição num parque",
        description = "Permite a um cliente aderir a um plano mensal de um parque, atribuindo automaticamente um lugar disponível para subscrição."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Subscrição criada com sucesso",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = SubscriptionResponseDTO.class))
        ),
        @ApiResponse(responseCode = "400", description = "Parque sem subscrições ativas ou sem lugares disponíveis"),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem permissão"),
        @ApiResponse(responseCode = "404", description = "Parque não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno no processamento")
    })
    public ResponseEntity<SubscriptionResponseDTO> subscribeToPark(@AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long parkId) {
        return ResponseEntity.ok(subscriptionService.subscribeToPark(principal.getId(), parkId));
    }

    @GetMapping("/client/parks/{parkId}/subscription-spots")
    @Operation(
        summary = "Listar lugares disponíveis para subscrição",
        description = "Retorna os lugares reserváveis, ativos e livres de um parque que podem ser escolhidos pelo cliente numa nova subscrição."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Lugares disponíveis retornados com sucesso",
            content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SpotResponseDTO.class)))
        ),
        @ApiResponse(responseCode = "400", description = "O parque não disponibiliza subscrição mensal"),
        @ApiResponse(responseCode = "404", description = "Parque não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno no processamento")
    })
    public ResponseEntity<List<SpotResponseDTO>> getAvailableSubscriptionSpots(@PathVariable Long parkId) {
        return ResponseEntity.ok(subscriptionService.getAvailableSpotsForSubscription(parkId));
    }

>>>>>>> origin/develop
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
<<<<<<< HEAD
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
=======
        @ApiResponse(responseCode = "403", description = "Utilizador sem permissão"),
>>>>>>> origin/develop
        @ApiResponse(responseCode = "500", description = "Erro interno no processamento")
    })
    public ResponseEntity<List<SubscriptionResponseDTO>> getParkSubscription(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(subscriptionService.getParkSubscription(principal.getParkId()));
    }

<<<<<<< HEAD
=======
    @DeleteMapping("/gestor/park/subscriptions")
    @Operation(
        summary = "Cancelar subscrições do parque",
        description = "Desativa as subscrições mensais do parque do gestor, remove as subscrições existentes e deixa os lugares do parque sem reserva mensal."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Subscrições do parque canceladas com sucesso"),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem permissão"),
        @ApiResponse(responseCode = "404", description = "Parque não encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno no processamento")
    })
    public ResponseEntity<Void> cancelParkSubscriptions(@AuthenticationPrincipal CustomUserDetails principal) {
        subscriptionService.cancelParkSubscriptions(principal.getParkId());
        return ResponseEntity.noContent().build();
    }

>>>>>>> origin/develop
    @DeleteMapping("/user/remove/subscription/{subId}")
    @Operation(
        summary = "Cancelar subscrição",
        description = "Termina a subscrição mensal do utilizador. O lugar associado voltará a ficar disponível para o público geral."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Subscrição cancelada com sucesso"),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
<<<<<<< HEAD
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
=======
        @ApiResponse(responseCode = "403", description = "Utilizador sem permissão"),
>>>>>>> origin/develop
        @ApiResponse(responseCode = "404", description = "Nenhuma subscrição encontrada"),
        @ApiResponse(responseCode = "500", description = "Erro interno no processamento")
    })
    public ResponseEntity<Void> deleteSubscription(@AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long subId) {
        if(principal.getRole() == Role.CLIENT){
            subscriptionService.deleteClientSubscription(principal.getId(), subId);
        }else{
<<<<<<< HEAD
            subscriptionService.deleteClientSubscription(principal.getParkId(), subId);
        }
        return ResponseEntity.noContent().build();
    }
}
=======
            subscriptionService.deleteManagerSubscription(principal.getParkId(), subId);
        }
        return ResponseEntity.noContent().build();
    }
}
>>>>>>> origin/develop
