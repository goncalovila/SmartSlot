package ua.ies.smartslot.security;

import lombok.Getter;
import ua.ies.smartslot.enums.Role;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

public class CustomUserDetails implements UserDetails {

    @Getter
    private final Long id;
<<<<<<< HEAD
=======
    private final String name;
>>>>>>> origin/develop
    private final String email;
    private final String passwordHash;
    private final Role role;
    private final Long parkId;
    private final Collection<? extends GrantedAuthority> authorities;

<<<<<<< HEAD
    public CustomUserDetails(Long id, String email, String passwordHash, Long parkId, Role role,
                             Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
=======
    public CustomUserDetails(Long id, String name, String email, String passwordHash, Long parkId, Role role,
                             Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.name = name;
>>>>>>> origin/develop
        this.email = email;
        this.passwordHash = passwordHash;
        this.authorities = authorities;
        this.parkId= parkId;
        this.role= role;
    }

<<<<<<< HEAD
=======
    public String getEmail() { return email; }
    public String getName() { return name; }
>>>>>>> origin/develop
    @Override public String getUsername() { return email; }
    @Override public String getPassword() { return passwordHash; }
    public Long getParkId() { return parkId; }
    public Role getRole() { return role; }
    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}