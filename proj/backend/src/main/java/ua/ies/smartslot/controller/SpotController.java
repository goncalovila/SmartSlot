package ua.ies.smartslot.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import ua.ies.smartslot.enums.SpotState;
import ua.ies.smartslot.enums.SpotType;
import ua.ies.smartslot.security.CustomUserDetails;
import ua.ies.smartslot.service.SpotManagementService;

@AllArgsConstructor
@RestController
@RequestMapping("/gestor")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Lugares", description = "Endpoints para gerir o estado e configuração dos lugares de estacionamento")
public class SpotController {
    private final SpotManagementService spotManagementService;

    @PatchMapping("/spot/{id}/state")
    @Operation(summary = "Atualizar estado do lugar", description = "Altera o estado de um lugar de estacionamento (por exemplo, disponível, ocupado ou reservado).")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Estado do lugar atualizado com sucesso", content = @Content),
        @ApiResponse(responseCode = "401", description = "Sem autenticação", content = @Content),
        @ApiResponse(responseCode = "403", description = "Utilizador sem permissão", content = @Content),
        @ApiResponse(responseCode = "404", description = "Lugar não encontrado", content = @Content),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content)
    })
    public ResponseEntity<Void> updateSpotStateById(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable(name = "id") Long spotId,
            @RequestParam(name = "state")SpotState state) {

        Long managerId = principal.getId();

        spotManagementService.updateSpotStateById(spotId, state, managerId);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/spot/{id}/type")
    @Operation(summary = "Atualizar tipo de lugar", description = "Altera o tipo de um lugar de estacionamento, por exemplo de normal para elétrico.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Tipo do lugar atualizado com sucesso", content = @Content),
        @ApiResponse(responseCode = "401", description = "Sem autenticação", content = @Content),
        @ApiResponse(responseCode = "403", description = "Utilizador sem permissão", content = @Content),
        @ApiResponse(responseCode = "404", description = "Lugar não encontrado", content = @Content),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content)
    })    public ResponseEntity<Void> updateSpotTypeById(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable(name = "id") Long spotId,
            @RequestParam(name = "type") SpotType type) {

        Long managerId = principal.getId();

        spotManagementService.updateSpotTypeById(spotId, type, managerId);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/spot/{id}/bookable")
    @Operation(summary = "Alterar disponibilidade para reserva", description = "Ativa ou desativa a possibilidade de reservar um lugar de estacionamento.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Disponibilidade de reserva atualizada com sucesso", content = @Content),
        @ApiResponse(responseCode = "401", description = "Sem autenticação", content = @Content),
        @ApiResponse(responseCode = "403", description = "Utilizador sem permissão", content = @Content),
        @ApiResponse(responseCode = "404", description = "Lugar não encontrado", content = @Content),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content)
    })
    public ResponseEntity<Void> updateBookableById(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable(name = "id") Long spotId,
            @RequestParam(name = "bookable")  boolean bookable) {

        Long managerId = principal.getId();

        spotManagementService.updateBookableSpotById(spotId, bookable, managerId);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
