package ua.ies.smartslot.controller;

import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import ua.ies.smartslot.dto.UserResponseDTO;
import ua.ies.smartslot.dto.UpdateUserDTO;
import ua.ies.smartslot.dto.UpdateUserPasswordDTO;
import ua.ies.smartslot.service.UserService;
import ua.ies.smartslot.dto.CreateVehicleDTO;
import ua.ies.smartslot.dto.VehicleResponseDTO;
import ua.ies.smartslot.security.CustomUserDetails;
import ua.ies.smartslot.service.VehicleService;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController
@AllArgsConstructor
@Tag(name = "User", description = "Endpoints de gestão de utilizadores e veículos do cliente")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;
    private final VehicleService vehicleService;

    @GetMapping("/user/profile")
    @Operation(summary = "Obter perfil do utilizador", description = "Devolve os dados de perfil de um utilizador através do seu ID.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Perfil do utilizador obtido com sucesso", content = @Content( mediaType = "application/json", schema = @Schema(implementation = UserResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content)
    })
    public ResponseEntity<UserResponseDTO> getUserProfile(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(userService.getUserProfile(principal.getId())); 
    }

    @PatchMapping("/user")
    @Operation(summary = "Atualizar perfil do utilizador", description = "Atualiza os dados do perfil de um utilizador através do seu ID.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Perfil do utilizador atualizado com sucesso", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "409", description = "Email já utilizado"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content)
    })
    public ResponseEntity<UserResponseDTO> updateUserProfile(@AuthenticationPrincipal CustomUserDetails principal, @RequestBody UpdateUserDTO userDTO){
        return ResponseEntity.ok(userService.updateUserProfile(principal.getId(), userDTO)); 
    }
    
    @DeleteMapping("/user")
    @Operation(summary = "Eliminar utilizador", description = "Remove um utilizador do sistema através do seu ID.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Utilizador eliminado com sucesso", content = @Content),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content)
    })
    public ResponseEntity<Void> deleteUser(@AuthenticationPrincipal CustomUserDetails principal){
        userService.deleteUser(principal.getId());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/user/change-password")
    @Operation(summary = "Alterar password do utilizador", description = "Atualiza a password do utilizador, validando a password antiga antes de guardar a nova.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Password atualizada com sucesso", content = @Content),
        @ApiResponse(responseCode = "400", description = "Dados inválidos ou password antiga incorreta", content = @Content),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content)
    })
    public ResponseEntity<Void> updateClientPassword(@AuthenticationPrincipal CustomUserDetails principal, @RequestBody UpdateUserPasswordDTO userDTO){
        userService.updateClientPassword(principal.getId(), userDTO);
        return ResponseEntity.noContent().build(); 
    }

    @PostMapping("/client/add-vehicle")
    @Operation(summary = "Adicionar veículo ao cliente", description = "Associa um novo veículo a um utilizador através do ID do cliente.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Veículo adicionado com sucesso", content = @Content(mediaType = "application/json", schema = @Schema(implementation = VehicleResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Pedido inválido", content = @Content),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content)
    })
    public ResponseEntity<VehicleResponseDTO> addVehicle(@AuthenticationPrincipal CustomUserDetails principal, @RequestBody CreateVehicleDTO vehicleDTO) {
        return ResponseEntity.ok(vehicleService.addVehicle(principal.getId(), vehicleDTO));
    }
    
    @DeleteMapping("/client/vehicle/{vehicleId}/remove")
    @Operation(summary = "Remover veículo", description = "Remove um veículo do sistema através do ID do veículo.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Veículo removido com sucesso", content = @Content),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "404", description = "Veículo não encontrado", content = @Content),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content(mediaType = "text/plain"))
    })
    public ResponseEntity<Void> deleteVehicle(@AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long vehicleId){
        vehicleService.deleteVehicle(principal.getId(), vehicleId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/client/vehicles")
    @Operation(summary = "Listar veículos do cliente", description = "Devolve a lista de veículos associados a um utilizador.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de veículos obtida com sucesso", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = VehicleResponseDTO.class)))),
        @ApiResponse(responseCode = "401", description = "Sem autenticação"),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content)
    })
    public ResponseEntity<List<VehicleResponseDTO>> getVehicles(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(vehicleService.getClientVehicles(principal.getId()));
    }
}
