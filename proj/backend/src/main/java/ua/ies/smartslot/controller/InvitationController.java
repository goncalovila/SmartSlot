package ua.ies.smartslot.controller;

import java.util.List;

import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ua.ies.smartslot.dto.AcceptInviteDTO;
import ua.ies.smartslot.dto.CreateInviteDTO;
import ua.ies.smartslot.dto.SendInviteDTO;
<<<<<<< HEAD
import ua.ies.smartslot.dto.UpdateInviteStatusDTO;
=======
>>>>>>> origin/develop
import ua.ies.smartslot.dto.ValidateTokenDTO;
import ua.ies.smartslot.model.Invite;
import ua.ies.smartslot.service.AccessControlService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController
@Tag(name = "Invitation", description = "Endpoints de convites de novos gestores para a plataforma")
public class InvitationController {
    private final AccessControlService accessControlService;   

    public InvitationController(AccessControlService accessControlService){
        this.accessControlService= accessControlService;
    }
 
    
    @PostMapping("/admin/invite")
    @Operation(
        summary = "Criar e enviar convite",
        description = "Cria um convite para um gestor, que fica pendente até ser aceite. Gera um token único e temporário, associado ao convite e envia automaticamente um email para o endereço introduzido pelo gestor, com um link de ativação de conta"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Convite criado e enviado com sucesso",
            content = @Content(
                mediaType = "text/plain",
                examples = @ExampleObject(
                    value = "Convite criado e enviado com sucesso"
                )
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
        ),
    })
    public ResponseEntity<String> postInvite(@Valid @RequestBody CreateInviteDTO createInviteDTO) {
        accessControlService.saveInvite(createInviteDTO);
        return ResponseEntity.status(201).body("Convite criado e enviado com sucesso");
    }
    
    @GetMapping("/admin/invite")
    @Operation(
        summary = "Obter lista de convites",
        description = "Devolve todos os convites existentes no sistema"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Lista de convites obtida com sucesso",
            content = @Content(
                mediaType = "application/json",
                array = @io.swagger.v3.oas.annotations.media.ArraySchema(
                    schema = @Schema(implementation = Invite.class)
                )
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
    public ResponseEntity<List<SendInviteDTO>> getInvites(){
        return ResponseEntity.ok(accessControlService.getInvites());
    }

<<<<<<< HEAD
    @PatchMapping("/admin/invite/{id}/status")
    @Operation(
        summary = "Atualizar estado de um convite",
        description = "Atualiza o estado de um convite através do ID. Possíveis estados: PENDING, ACCEPTED, EXPIRED"
=======
    @PatchMapping("/admin/invite/{id}/cancel")
    @Operation(
        summary = "Cancelar um convite",
        description = "Cancelar um convite manualmente, atualizando o estado para CANCELLED"
>>>>>>> origin/develop
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
<<<<<<< HEAD
            description = "Estado do convite atualizado com sucesso"
=======
            description = "Convite cancelado com sucesso"
>>>>>>> origin/develop
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Pedido inválido",
            content = @Content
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
            description = "Convite não encontrado",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor",
            content = @Content
        )
    })
<<<<<<< HEAD
    public ResponseEntity<Void> patchInvite(@PathVariable Long id, @Valid @RequestBody UpdateInviteStatusDTO updateInviteStatusDTO){      
        accessControlService.updateStatus(id, updateInviteStatusDTO);
=======
    public ResponseEntity<Void> cancelInvite(@PathVariable Long id){      
        accessControlService.cancelInvite(id);
>>>>>>> origin/develop
        return ResponseEntity.noContent().build();
    }


    @GetMapping("/invite/token/{token}/validate")
    @Operation(
        summary = "Validar convite",
        description = "Verifica se um convite é valido para ser usado, ou seja, se existe, está pendente e ainda não expirou"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Token processado com sucesso",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ValidateTokenDTO.class),
                examples = {
                    @ExampleObject(
                        name = "Token válido",
                        value = """
                        {
                        "valid": true
                        }
                        """
                    ),
                    @ExampleObject(
                        name = "Token inválido",
                        value = """
                        {
                        "valid": false
                        }
                        """
                    )
                }
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Pedido inválido",
            content = @Content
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
            description = "Convite não encontrado",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor",
            content = @Content
        )
    })
    public ResponseEntity<ValidateTokenDTO> getTokenValidation(@PathVariable String token){
        return ResponseEntity.ok(accessControlService.validateToken(token));
    }

    @PostMapping("/invite/token/{token}/accept")
    @Operation(
        summary = "Aceitar convite, criar perfil de gestor e parque de estacionamento",
        description = "Altera o estado do convite para ACCEPTED e cria o perfil de gestor e o parque de estacionamento com os dados recebidos"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Convite aceite com sucesso e recursos associados criados",
            content = @Content(
                mediaType = "text/plain",
                examples = @ExampleObject(
                    value = "Convite aceite: Perfil de Gestor e parques criados"
                )
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Pedido inválido",
            content = @Content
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
            description = "Convite não encontrado",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor",
            content = @Content
        )
    })
    public ResponseEntity<String> acceptInvite(@PathVariable String token, @Valid @RequestBody AcceptInviteDTO acceptInviteDTO){
        accessControlService.acceptInvite(acceptInviteDTO, token);
        return ResponseEntity.status(201).body("Convite aceite: Perfil de Gestor e parques criados");
    }
}
