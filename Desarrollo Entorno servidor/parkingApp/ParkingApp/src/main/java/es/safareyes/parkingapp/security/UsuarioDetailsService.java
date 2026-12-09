package es.safareyes.parkingapp.security;

import es.safareyes.parkingapp.Modelos.Usuarios;
import es.safareyes.parkingapp.Repositorio.UsuarioRepositorio;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepositorio usuarioRepositorio;

    // Para Spring Security el "username" es lo que identifica al usuario: aquí, el email
    @Override
    public UserDetails loadUserByUsername(String email) {
        Usuarios usuario = usuarioRepositorio.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "No existe ninguna cuenta con el email " + email));
        return new UsuarioDetails(usuario);
    }
}
