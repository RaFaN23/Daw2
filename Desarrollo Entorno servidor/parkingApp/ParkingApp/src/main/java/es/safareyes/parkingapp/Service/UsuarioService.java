package es.safareyes.parkingapp.Service;

import es.safareyes.parkingapp.Modelos.Rol;
import es.safareyes.parkingapp.Modelos.Usuarios;
import es.safareyes.parkingapp.Repositorio.UsuarioRepositorio;
import es.safareyes.parkingapp.dtos.RegistroRequest;
import es.safareyes.parkingapp.dtos.UsuarioRespuesta;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepositorio usuarioRepositorio;
    private final PasswordEncoder passwordEncoder;

    // Registro público: siempre crea una cuenta ABONADO, el rol de menos permisos.
    // Los ADMIN y OPERADOR se siembran en la base de datos, nunca se registran.
    @Transactional
    public UsuarioRespuesta registrar(RegistroRequest peticion) {

        String email = peticion.email().trim().toLowerCase();

        if (usuarioRepositorio.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ya hay una cuenta con el email " + email);
        }

        Usuarios usuario = new Usuarios();
        usuario.setNombre(peticion.nombre().trim());
        usuario.setEmail(email);
        usuario.setContrasenya(passwordEncoder.encode(peticion.password()));
        usuario.setRol(Rol.ABONADO);
        usuario.setActivo(true);
        usuario.setFechaAlta(LocalDateTime.now());

        Usuarios guardado = usuarioRepositorio.save(usuario);

        return new UsuarioRespuesta(
                guardado.getId(),
                guardado.getNombre(),
                guardado.getEmail(),
                guardado.getRol().name());
    }
}
