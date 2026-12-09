package es.safareyes.parkingapp.security;

import es.safareyes.parkingapp.Modelos.Usuarios;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

// Adaptador: traduce tu entidad Usuarios a lo que entiende Spring Security
public record UsuarioDetails(Usuarios usuario) implements UserDetails {

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()));
    }

    @Override public String getPassword() { return usuario.getContrasenya(); }
    @Override public String getUsername() { return usuario.getEmail(); }
    @Override public boolean isEnabled() { return Boolean.TRUE.equals(usuario.getActivo()); }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
}
