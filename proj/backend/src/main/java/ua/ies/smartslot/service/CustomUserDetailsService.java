package ua.ies.smartslot.service;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import ua.ies.smartslot.enums.Role;
import ua.ies.smartslot.model.User;
import ua.ies.smartslot.repository.UserRepository;
import ua.ies.smartslot.security.CustomUserDetails;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService{

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utilizador não encontrado"));

        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
        );

        if(user.getRole() == Role.CLIENT || user.getRole() == Role.ADMIN){
            return new CustomUserDetails(
                    user.getId(),
<<<<<<< HEAD
=======
                    user.getName(),
>>>>>>> origin/develop
                    user.getEmail(),
                    user.getPasswordHash(),
                    null,
                    user.getRole(),
                    authorities
            );
        }else{
            return new CustomUserDetails(
                    user.getId(),
<<<<<<< HEAD
=======
                    user.getName(),
>>>>>>> origin/develop
                    user.getEmail(),
                    user.getPasswordHash(),
                    user.getPark().getId(),
                    user.getRole(),
                    authorities
            );
        }
    }
}
