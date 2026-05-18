package ua.ies.smartslot.controller;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.security.core.Authentication;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import ua.ies.smartslot.dto.AuthConfirmationDTO;
import ua.ies.smartslot.dto.CreateUserDTO;
import ua.ies.smartslot.dto.CreateUserResponseDTO;
import ua.ies.smartslot.dto.LoginRequestDTO;
import ua.ies.smartslot.dto.LoginResponseDTO;
import ua.ies.smartslot.security.CustomUserDetails;
import ua.ies.smartslot.service.AuthService;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticação", description = "Endpoints de autenticação e gestão da sessão do utilizador")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService= authService;
    }

<<<<<<< HEAD
    @PostMapping("/regist")
=======
    @PostMapping("/register")
>>>>>>> origin/develop
    @Operation(
        summary = "Registar utilizador",
        description = "Cria um novo utilizador no sistema com os dados enviados no corpo do pedido."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Utilizador criado com sucesso",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = CreateUserResponseDTO.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados inválidos para criação do utilizador",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "409",
            description = "Email de utilizador já usado",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor",
            content = @Content
        )
    })
    public ResponseEntity<CreateUserResponseDTO> regist(@RequestBody @Valid CreateUserDTO userDTO){   
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(userDTO));
    }


    @PostMapping("/login")
    @Operation(
        summary = "Autenticar utilizador",
        description = "Autentica o utilizador com email e password e cria a sessão de autenticação."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Login efetuado com sucesso",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = LoginResponseDTO.class))
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Credenciais inválidas",
            content = @Content(mediaType = "text/plain")
        )
    })
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO request, HttpServletRequest httpRequest) {
        try {
            Authentication authentication = authService.login(request.getEmail(), request.getPassword());

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);

            HttpSession session = httpRequest.getSession(true);
            session.setAttribute(
                    HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    context
            );

            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

            LoginResponseDTO response = new LoginResponseDTO(
                    userDetails.getId(),
                    userDetails.getUsername(),
                    userDetails.getRole()
            );

            return ResponseEntity.ok(response);
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @GetMapping("/me")
    @Operation(
        summary = "Obter utilizador autenticado",
        description = "Devolve a informação do utilizador atualmente autenticado, incluindo username e roles.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Informação do utilizador autenticado devolvida com sucesso",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = AuthConfirmationDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Utilizador não autenticado",
            content = @Content(mediaType = "application/json")
        )
    })
    public ResponseEntity<AuthConfirmationDTO> me(Authentication authentication) {
        return ResponseEntity.ok(authService.buildAuthConfirmation(authentication));
    }
}
