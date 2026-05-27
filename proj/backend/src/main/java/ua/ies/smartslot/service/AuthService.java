package ua.ies.smartslot.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;

import ua.ies.smartslot.model.User;
import ua.ies.smartslot.repository.UserRepository;
import ua.ies.smartslot.security.CustomUserDetails;
import ua.ies.smartslot.security.JwtService;
import ua.ies.smartslot.dto.AuthConfirmationDTO;
import ua.ies.smartslot.dto.CreateUserDTO;
import ua.ies.smartslot.dto.CreateUserResponseDTO;
import ua.ies.smartslot.dto.LoginResponseDTO;
import ua.ies.smartslot.dto.ParkNameDTO;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;


@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final UserRepository userRepository;
    private final JwtService jwtService;


    public AuthService(UserService userService, UserRepository userRepository, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userService = userService;
        this.userRepository= userRepository;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public CreateUserResponseDTO register(CreateUserDTO request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pedido inválido");
        }
        
        if(userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Já existe um utilizador com esse email");
        }
        
        User user= userService.saveUser(request);

        return new CreateUserResponseDTO(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    public Authentication login(String email, String password) {
        UsernamePasswordAuthenticationToken authRequest =
                UsernamePasswordAuthenticationToken.unauthenticated(email, password);

        return authenticationManager.authenticate(authRequest);
    }

    public LoginResponseDTO buildLoginResponse(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
        }

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof CustomUserDetails userDetails)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilizador não autenticado");
        }

        String token = jwtService.generateToken(userDetails);

        return new LoginResponseDTO(
                userDetails.getId(),
                userDetails.getUsername(),
                userDetails.getRole(),
                token
        );
    }
    
    public AuthConfirmationDTO buildAuthConfirmation(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Utilizador não autenticado"
            );
        }

        Object principal = authentication.getPrincipal();
        if (!(principal instanceof CustomUserDetails)) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Utilizador não autenticado"
            );
        }

        CustomUserDetails user = (CustomUserDetails) principal;

        String email = user.getEmail();

        String name = user.getName();

        List<String> authorities = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        ParkNameDTO park = null;

        if (authorities.contains("ROLE_MANAGER")) {
            User manager = userRepository.findByEmail(email)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Manager não encontrado"
                    ));

            park = new ParkNameDTO(
                    manager.getPark().getId(),
                    manager.getPark().getName(),
                    manager.getPark().getVisibility()
            );
        }

        return new AuthConfirmationDTO(
                name,
                email,
                authorities,
                park
        );
    }
}